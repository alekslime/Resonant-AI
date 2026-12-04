// Resonant teacher API. Storage and the job trigger are injected, so it is testable.
// store: get(key) set(key,obj) del(key) list(prefix)->keys getBlob(key) setBlob(key,buf)
import crypto from "node:crypto";

export class HttpError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}
const uid = () => crypto.randomBytes(5).toString("hex");
const now = () => Math.floor(Date.now() / 1000);
const json = (o, s = 200) =>
  new Response(JSON.stringify(o), { status: s, headers: { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" } });
const hash = (x) => crypto.createHash("sha256").update(String(x)).digest();
const same = (a, b) => crypto.timingSafeEqual(hash(a), hash(b));
const MAX_TEXT = 200000, MAX_IMG = 4.5 * 1024 * 1024;

export function makeHandler({ store, trigger, teacherKey }) {
  const getAll = async (prefix) => {
    const keys = await store.list(prefix);
    return (await Promise.all(keys.map((k) => store.get(k)))).filter(Boolean);
  };

  async function newCode() {
    for (;;) {
      const c = Array.from(crypto.randomBytes(6), (b) => b % 10).join(""); // six digits: easy by voice or gesture
      if (!(await store.get("codes/" + c))) return c;
    }
  }

  async function lessonStats(l, studs) {
    const opened = [], quiz = [], missed = [];
    await Promise.all(studs.map(async (s) => {
      const [o, r] = await Promise.all([store.get(`opened/${l.id}/${s.id}`), store.get(`results/${l.id}/${s.id}`)]);
      const name = s.name || s.number;
      if (o) opened.push({ name, at: o.at });
      if (r) { quiz.push({ name, score: r.score, of: r.total }); if (Array.isArray(r.missed)) missed.push(r.missed); }
    }));
    return { id: l.id, title: l.title, status: l.status, created: l.created, approved_at: l.approved_at || null, total: studs.length, opened, quiz, most_missed: mostMissed(l, missed) };
  }

  // The question most students got wrong. Only results that carry the missed list count, so an
  // older app that sends just a score is left out. A tie goes to the earlier question.
  function mostMissed(l, lists) {
    if (!lists.length) return null;
    const counts = new Map();
    for (const list of lists) for (const i of list) counts.set(i, (counts.get(i) || 0) + 1);
    let best = null;
    for (const [i, n] of counts) if (l.quiz[i] && (!best || n > best.count || (n === best.count && i < best.index))) best = { index: i, count: n };
    return best && { index: best.index, question: l.quiz[best.index].question, count: best.count, of: lists.length };
  }

  async function mustLesson(id) {
    const l = await store.get("lessons/" + id);
    if (!l) throw new HttpError(404, "No such lesson");
    return l;
  }
  async function mustStudent(id) {
    const s = await store.get("students/" + id);
    if (!s) throw new HttpError(404, "Unknown student");
    return s;
  }
  async function startJob(job) {
    await store.set("jobs/" + job.id, job);
    await trigger(job.id);
    return { job_id: job.id };
  }
  const body = async (req) => { try { return await req.json(); } catch { throw new HttpError(400, "Bad request body"); } };

  // [method, regex, teacherOnly, handler(match, req, url)]
  const routes = [
    ["GET", /^\/classes$/, true, async () => {
      const [cs, ss, ls] = await Promise.all([getAll("classes/"), getAll("students/"), getAll("lessons/")]);
      return cs.sort((a, b) => a.created - b.created).map((c) => ({
        ...c,
        students: ss.filter((s) => s.class_id === c.id).length,
        lessons: ls.filter((l) => l.class_id === c.id && l.status === "approved").length,
      }));
    }],
    ["POST", /^\/classes$/, true, async (m, req) => {
      const b = await body(req);
      const name = String(b.name || "").trim();
      if (!name) throw new HttpError(400, "Class name is empty");
      const c = { id: uid(), name: name.slice(0, 80), code: await newCode(), created: now() };
      await store.set("classes/" + c.id, c);
      await store.set("codes/" + c.code, { class_id: c.id });
      return c;
    }],
    ["GET", /^\/classes\/(\w+)$/, true, async (m) => {
      const c = await store.get("classes/" + m[1]);
      if (!c) throw new HttpError(404, "No such class");
      const studs = (await getAll("students/")).filter((s) => s.class_id === c.id).sort((a, b) => a.joined - b.joined);
      const les = (await getAll("lessons/")).filter((l) => l.class_id === c.id).sort((a, b) => b.created - a.created);
      return { class: c, students: studs, lessons: await Promise.all(les.map((l) => lessonStats(l, studs))) };
    }],
    ["POST", /^\/classes\/(\w+)\/students$/, true, async (m, req) => {
      const b = await body(req);
      const name = String(b.name || "").trim().slice(0, 80), number = String(b.number || "").trim().slice(0, 30);
      if (!name && !number) throw new HttpError(400, "Enter a name or an ID");
      if (!(await store.get("classes/" + m[1]))) throw new HttpError(404, "No such class");
      const s = { id: uid(), class_id: m[1], name, number, how: "teacher", joined: now() };
      await store.set("students/" + s.id, s);
      return s;
    }],
    ["POST", /^\/generate$/, true, async (m, req) => {
      let form;
      try { form = await req.formData(); } catch { throw new HttpError(400, "Send the form as multipart"); }
      const class_id = String(form.get("class_id") || "");
      const lang = form.get("lang") === "en" ? "en" : "sq";
      let text = String(form.get("text") || "").slice(0, MAX_TEXT);
      if (!(await store.get("classes/" + class_id))) throw new HttpError(404, "No such class");
      const file = form.get("file");
      const id = uid();
      let hasImage = false, mime = "";
      if (file && typeof file === "object" && file.size > 0) {
        const type = file.type || "";
        if (type.startsWith("image/")) {
          if (file.size > MAX_IMG) throw new HttpError(413, "Photo is too large; use a smaller one");
          await store.setBlob("inputs/" + id, await file.arrayBuffer());
          hasImage = true; mime = type;
        } else if (type.startsWith("text/") || /\.(txt|md)$/i.test(file.name || "")) {
          text = (text + "\n" + (await file.text())).trim().slice(0, MAX_TEXT);
        } else {
          throw new HttpError(400, "Upload a photo (jpg/png) or a .txt/.md file, or paste the text");
        }
      }
      if (!text.trim() && !hasImage) throw new HttpError(400, "Add a photo or some text first");
      return startJob({ id, type: "generate", status: "working", class_id, lang, text, hasImage, mime, created: now() });
    }],
    ["GET", /^\/jobs\/(\w+)$/, true, async (m) => {
      const j = await store.get("jobs/" + m[1]);
      if (!j) throw new HttpError(404, "No such job");
      const out = { status: j.status, error: j.error || null, result: j.result || null, lesson: null };
      if (j.status === "done" && j.lesson_id) out.lesson = await store.get("lessons/" + j.lesson_id);
      return out;
    }],
    ["GET", /^\/lessons\/(\w+)$/, true, async (m) => mustLesson(m[1])],
    ["PUT", /^\/lessons\/(\w+)$/, true, async (m, req) => {
      const l = await mustLesson(m[1]);
      if (l.status !== "draft") throw new HttpError(409, "Already approved; it can no longer be edited");
      const b = await body(req);
      if (!Array.isArray(b.sections) || !Array.isArray(b.quiz)) throw new HttpError(400, "Missing sections or quiz");
      l.title = String(b.title || "").slice(0, 200);
      l.sections = b.sections.slice(0, 12).map((s) => ({ heading: String(s.heading || ""), body: String(s.body || "") }));
      l.quiz = b.quiz.slice(0, 10).map((q) => ({
        question: String(q.question || ""),
        options: (q.options || []).slice(0, 6).map(String),
        correct: Number.isInteger(q.correct) ? q.correct : 0,
      }));
      await store.set("lessons/" + l.id, l);
      return l;
    }],
    ["POST", /^\/lessons\/(\w+)\/simplify$/, true, async (m, req) => {
      const l = await mustLesson(m[1]);
      const b = await body(req);
      const input = { title: String(b.title || l.title), sections: b.sections || l.sections, quiz: b.quiz || l.quiz };
      return startJob({ id: uid(), type: "simplify", status: "working", lang: l.lang, input, created: now() });
    }],
    ["POST", /^\/lessons\/(\w+)\/approve$/, true, async (m) => {
      const l = await mustLesson(m[1]);
      const problems = [];
      if (!l.sections.some((s) => s.body.trim())) problems.push("lesson text is empty");
      l.quiz.forEach((q, i) => {
        if (!q.question.trim() || q.options.filter((o) => o.trim()).length < 2) problems.push(`question ${i + 1} is incomplete`);
      });
      if (problems.length) throw new HttpError(400, "Fix before approving: " + problems.join(", "));
      l.status = "approved"; l.approved_at = now();
      await store.set("lessons/" + l.id, l);
      return l;
    }],
    ["DELETE", /^\/lessons\/(\w+)$/, true, async (m) => {
      const l = await mustLesson(m[1]);
      if (l.status !== "draft") throw new HttpError(409, "Only a draft can be deleted");
      await store.del("lessons/" + m[1]);
      return { ok: true };
    }],

    // ----- student side: the class code is the secret -----
    ["POST", /^\/join$/, false, async (m, req) => {
      const b = await body(req);
      const name = String(b.name || "").trim().slice(0, 80), number = String(b.number || "").trim().slice(0, 30);
      if (!name && !number) throw new HttpError(400, "Say your name or your student number");
      const ref = await store.get("codes/" + String(b.code || "").trim());
      if (!ref) throw new HttpError(404, "That code is not right");
      const c = await store.get("classes/" + ref.class_id);
      const mine = (await getAll("students/")).filter((s) => s.class_id === c.id);
      let s = (number && mine.find((x) => x.number === number)) || (name && mine.find((x) => x.name.toLowerCase() === name.toLowerCase())) || null;
      if (!s) {
        s = { id: uid(), class_id: c.id, name, number, how: "code", joined: now() };
        await store.set("students/" + s.id, s);
      }
      return { student_id: s.id, class_name: c.name };
    }],
    ["GET", /^\/student\/(\w+)\/lessons$/, false, async (m, req, url) => {
      const s = await mustStudent(m[1]);
      const after = Number(url.searchParams.get("after")) || 0;
      const out = [];
      for (const l of await getAll("lessons/")) {
        if (l.class_id !== s.class_id || l.status !== "approved" || l.approved_at <= after) continue;
        const o = await store.get(`opened/${l.id}/${s.id}`);
        out.push({ id: l.id, title: l.title, lang: l.lang, approved_at: l.approved_at, sections: l.sections, quiz: l.quiz, opened: !!o });
      }
      return { now: now(), lessons: out.sort((a, b) => a.approved_at - b.approved_at) };
    }],
    ["POST", /^\/student\/(\w+)\/lessons\/(\w+)\/opened$/, false, async (m) => {
      const s = await mustStudent(m[1]), l = await mustLesson(m[2]);
      if (l.class_id !== s.class_id || l.status !== "approved") throw new HttpError(403, "Not your lesson");
      if (!(await store.get(`opened/${l.id}/${s.id}`))) await store.set(`opened/${l.id}/${s.id}`, { at: now() });
      return { ok: true };
    }],
    ["POST", /^\/student\/(\w+)\/lessons\/(\w+)\/quiz$/, false, async (m, req) => {
      const s = await mustStudent(m[1]), l = await mustLesson(m[2]);
      if (l.class_id !== s.class_id || l.status !== "approved") throw new HttpError(403, "Not your lesson");
      const b = await body(req);
      const result = { score: Number(b.score) || 0, total: Number(b.total) || 0, at: now() };
      if (Array.isArray(b.missed)) {
        // 0-based question numbers, kept only when they point at a real question; no repeats.
        result.missed = [...new Set(b.missed.filter((i) => Number.isInteger(i) && i >= 0 && i < l.quiz.length))];
      }
      await store.set(`results/${l.id}/${s.id}`, result);
      return { ok: true };
    }],
  ];

  return async function handle(req) {
    const url = new URL(req.url);
    const path = url.pathname.replace(/^\/api/, "") || "/";
    try {
      for (const [method, re, teacherOnly, fn] of routes) {
        const m = re.exec(path);
        if (!m || method !== req.method) continue;
        if (teacherOnly && !same(req.headers.get("x-teacher-key") || "", teacherKey || "\u0000none")) throw new HttpError(401, "Wrong teacher key");
        return json(await fn(m, req, url));
      }
      throw new HttpError(404, "Not found");
    } catch (e) {
      if (e instanceof HttpError) return json({ detail: e.message }, e.status);
      console.error(e);
      return json({ detail: "Server error" }, 500);
    }
  };
}
