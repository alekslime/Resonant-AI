import test from "node:test";
import assert from "node:assert/strict";
import { makeHandler } from "../netlify/lib/core.mjs";
import { runJob } from "../netlify/lib/jobs.mjs";
import { ollama } from "../netlify/lib/draft.mjs";

function memStore() {
  const m = new Map(), b = new Map();
  return {
    get: async (k) => (m.has(k) ? JSON.parse(m.get(k)) : null),
    set: async (k, v) => void m.set(k, JSON.stringify(v)),
    del: async (k) => void (m.delete(k), b.delete(k)),
    list: async (p) => [...m.keys()].filter((k) => k.startsWith(p)),
    getBlob: async (k) => b.get(k) ?? null,
    setBlob: async (k, v) => void b.set(k, v),
  };
}
const FAKE = {
  title: "Photosynthesis",
  sections: [0, 1, 2, 3, 4].map((i) => ({ heading: `S${i}`, body: `Body ${i}.` })),
  quiz: [0, 1, 2].map((i) => ({ question: `Q${i}?`, options: ["a", "b", "c", "d"], correct: i })),
};

function setup(llm) {
  const store = memStore();
  const handle = makeHandler({
    store, teacherKey: "k",
    trigger: async (id) => { await runJob(id, { store, llm, env: {} }); }, // run the job inline
  });
  const call = async (method, path, { key = "k", json, form } = {}) => {
    const headers = key ? { "x-teacher-key": key } : {};
    let body;
    if (json !== undefined) { body = JSON.stringify(json); headers["content-type"] = "application/json"; }
    if (form) body = form;
    const r = await handle(new Request("https://x.test/api" + path, { method, headers, body }));
    return { status: r.status, body: await r.json() };
  };
  return { call, store };
}
const ok = (llm) => async () => JSON.stringify(FAKE);
const fd = (o) => { const f = new FormData(); for (const [k, v] of Object.entries(o)) f.append(k, v); return f; };

test("teacher routes need the key", async () => {
  const { call } = setup(ok());
  assert.equal((await call("GET", "/classes", { key: null })).status, 401);
  assert.equal((await call("GET", "/classes", { key: "no" })).status, 401);
  assert.equal((await call("GET", "/classes")).status, 200);
});

test("full flow: class, students, generate, edit, approve, student sees it, counters", async () => {
  const { call } = setup(ok());
  const cl = (await call("POST", "/classes", { json: { name: "7A" } })).body;
  assert.match(cl.code, /^\d{6}$/);
  await call("POST", `/classes/${cl.id}/students`, { json: { name: "Arben", number: "43" } });
  assert.equal((await call("POST", `/classes/${cl.id}/students`, { json: {} })).status, 400);

  assert.equal((await call("POST", "/join", { key: null, json: { code: "000000", name: "x" } })).status, 404);
  const j1 = (await call("POST", "/join", { key: null, json: { code: cl.code, name: "Elira" } })).body;
  const j2 = (await call("POST", "/join", { key: null, json: { code: cl.code, number: "43" } })).body;
  assert.notEqual(j1.student_id, j2.student_id);
  assert.equal((await call("GET", `/classes/${cl.id}`)).body.students.length, 2); // Arben claimed, not duplicated

  const g = await call("POST", "/generate", { form: fd({ class_id: cl.id, lang: "en", text: "Plants make food." }) });
  assert.equal(g.status, 200);
  const job = (await call("GET", `/jobs/${g.body.job_id}`)).body;
  assert.equal(job.status, "done");
  const les = job.lesson;
  assert.ok(les.ai && les.sections[4].heading === "Key takeaway" && les.quiz.length === 3);

  assert.equal((await call("GET", `/student/${j1.student_id}/lessons`, { key: null })).body.lessons.length, 0); // drafts hidden
  const edit = { title: les.title, sections: les.sections, quiz: les.quiz };
  edit.sections[0].body = "Edited by teacher.";
  assert.equal((await call("PUT", `/lessons/${les.id}`, { json: edit })).status, 200);

  const sj = (await call("POST", `/lessons/${les.id}/simplify`, { json: edit })).body;
  const simp = (await call("GET", `/jobs/${sj.job_id}`)).body;
  assert.equal(simp.status, "done");
  assert.equal(simp.result.sections.length, 5);

  assert.equal((await call("POST", `/lessons/${les.id}/approve`)).status, 200);
  assert.equal((await call("PUT", `/lessons/${les.id}`, { json: edit })).status, 409);

  const sid = j1.student_id;
  const got = (await call("GET", `/student/${sid}/lessons?after=0`, { key: null })).body;
  assert.equal(got.lessons.length, 1);
  assert.equal(got.lessons[0].sections[0].body, "Edited by teacher.");
  assert.equal((await call("GET", `/student/${sid}/lessons?after=${got.now + 5}`, { key: null })).body.lessons.length, 0);

  await call("POST", `/student/${sid}/lessons/${les.id}/opened`, { key: null });
  await call("POST", `/student/${sid}/lessons/${les.id}/quiz`, { key: null, json: { score: 2, total: 3 } });
  const st = (await call("GET", `/classes/${cl.id}`)).body.lessons.find((l) => l.id === les.id);
  assert.equal(st.total, 2); assert.equal(st.opened.length, 1); assert.deepEqual(st.quiz[0], { name: "Elira", score: 2, of: 3 });

  const cl2 = (await call("POST", "/classes", { json: { name: "7B" } })).body;
  const o = (await call("POST", "/join", { key: null, json: { code: cl2.code, name: "Sara" } })).body;
  assert.equal((await call("POST", `/student/${o.student_id}/lessons/${les.id}/opened`, { key: null })).status, 403);
});

test("no AI: plain draft the teacher fills in; approve refuses an empty quiz", async () => {
  const { call } = setup(async () => { throw new Error("no AI configured"); });
  const cl = (await call("POST", "/classes", { json: { name: "X" } })).body;
  const g = (await call("POST", "/generate", { form: fd({ class_id: cl.id, lang: "sq", text: "Nje. Dy. Tre. Kater. Pese. Gjashte." }) })).body;
  const les = (await call("GET", `/jobs/${g.job_id}`)).body.lesson;
  assert.ok(!les.ai && les.note.includes("no AI configured") && les.sections[4].heading === "Ideja kryesore");
  assert.equal((await call("POST", `/lessons/${les.id}/approve`)).status, 400);
});

test("photo goes through blobs; photo-only with a dead AI fails clearly; bad inputs", async () => {
  const seen = {};
  const { call, store } = setup(async (p, image) => { seen.image = image; return JSON.stringify(FAKE); });
  const cl = (await call("POST", "/classes", { json: { name: "X" } })).body;
  const f = fd({ class_id: cl.id, lang: "sq", text: "" });
  f.append("file", new File([new Uint8Array([1, 2, 3])], "p.jpg", { type: "image/jpeg" }));
  const g = (await call("POST", "/generate", { form: f })).body;
  assert.equal((await call("GET", `/jobs/${g.job_id}`)).body.status, "done");
  assert.equal(seen.image.mime, "image/jpeg");
  assert.equal(await store.getBlob("inputs/" + g.job_id), null); // input photo cleaned up

  const dead = setup(async () => { throw new Error("quota"); });
  const c2 = (await dead.call("POST", "/classes", { json: { name: "Y" } })).body;
  const f2 = fd({ class_id: c2.id, lang: "sq", text: "" });
  f2.append("file", new File([new Uint8Array([1])], "p.png", { type: "image/png" }));
  const g2 = (await dead.call("POST", "/generate", { form: f2 })).body;
  const j2 = (await dead.call("GET", `/jobs/${g2.job_id}`)).body;
  assert.equal(j2.status, "error"); assert.match(j2.error, /quota/);

  assert.equal((await call("POST", "/generate", { form: fd({ class_id: cl.id }) })).status, 400);
  assert.equal((await call("POST", "/generate", { form: fd({ class_id: "nope", text: "a" }) })).status, 404);
  const pdf = fd({ class_id: cl.id, text: "" }); pdf.append("file", new File(["x"], "a.pdf", { type: "application/pdf" }));
  assert.equal((await call("POST", "/generate", { form: pdf })).status, 400);
  const garbage = setup(async () => "not json");
  const c3 = (await garbage.call("POST", "/classes", { json: { name: "Z" } })).body;
  const g3 = (await garbage.call("POST", "/generate", { form: fd({ class_id: c3.id, text: "One. Two." }) })).body;
  assert.equal((await garbage.call("GET", `/jobs/${g3.job_id}`)).body.lesson.ai, false);
});

test("most missed question: counted from the missed lists, bad numbers ignored, old results left out", async () => {
  const { call } = setup(ok());
  const cl = (await call("POST", "/classes", { json: { name: "7A" } })).body;
  const ids = [];
  for (const name of ["A", "B", "C", "D"]) ids.push((await call("POST", "/join", { key: null, json: { code: cl.code, name } })).body.student_id);
  const g = (await call("POST", "/generate", { form: fd({ class_id: cl.id, lang: "en", text: "Plants make food." }) })).body;
  const les = (await call("GET", `/jobs/${g.job_id}`)).body.lesson;
  await call("POST", `/lessons/${les.id}/approve`);
  const stats = async () => (await call("GET", `/classes/${cl.id}`)).body.lessons.find((l) => l.id === les.id);
  const send = (i, json) => call("POST", `/student/${ids[i]}/lessons/${les.id}/quiz`, { key: null, json });

  assert.equal((await stats()).most_missed, null); // nobody has finished

  await send(0, { score: 3, total: 3 });                     // old app: score only
  assert.equal((await stats()).most_missed, null);

  await send(1, { score: 1, total: 3, missed: [2, 1] });
  await send(2, { score: 2, total: 3, missed: [2, 2, 9, -1, "x"] }); // repeats and nonsense dropped
  await send(3, { score: 2, total: 3, missed: [1] });
  const mm = (await stats()).most_missed;
  assert.deepEqual(mm, { index: 1, question: "Q1?", count: 2, of: 3 }); // 1 and 2 tie on two; the earlier wins

  await send(3, { score: 3, total: 3, missed: [] });          // a retake replaces the first try
  assert.deepEqual((await stats()).most_missed, { index: 2, question: "Q2?", count: 2, of: 3 });

  await send(1, { score: 3, total: 3, missed: [] });
  await send(2, { score: 3, total: 3, missed: [] });
  assert.equal((await stats()).most_missed, null);           // everyone got everything right
});

test("a draft can be deleted; an approved lesson cannot", async () => {
  const { call } = setup(ok());
  const cl = (await call("POST", "/classes", { json: { name: "7A" } })).body;
  const mk = async () => {
    const g = (await call("POST", "/generate", { form: fd({ class_id: cl.id, lang: "en", text: "Plants make food." }) })).body;
    return (await call("GET", `/jobs/${g.job_id}`)).body.lesson;
  };
  const d = await mk(), a = await mk();
  await call("POST", `/lessons/${a.id}/approve`);
  assert.equal((await call("DELETE", `/lessons/${d.id}`)).status, 200);
  assert.equal((await call("GET", `/lessons/${d.id}`)).status, 404);
  assert.equal((await call("DELETE", `/lessons/${a.id}`)).status, 409);
  assert.equal((await call("GET", `/lessons/${a.id}`)).status, 200);
  assert.equal((await call("DELETE", `/lessons/nope`)).status, 404);
});

function ndjson(...objs) {
  const enc = new TextEncoder();
  return new ReadableStream({ start(c) { for (const o of objs) c.enqueue(enc.encode(JSON.stringify(o) + "\n")); c.close(); } });
}

test("local model: asks Ollama for JSON with the picture, joins the streamed reply", async () => {
  const seen = [];
  const real = globalThis.fetch;
  globalThis.fetch = async (url, init) => {
    seen.push({ url, init });
    return new Response(ndjson({ message: { content: "{\"a\":" } }, { message: { content: "1}" } }, { done: true }), { status: 200 });
  };
  try {
    const env = { OLLAMA_URL: "http://pc.test:11434/", OLLAMA_MODEL: "m" };
    assert.equal(await ollama("hello", { mime: "image/png", base64: "QUJD" }, env), "{\"a\":1}");
    assert.equal(seen[0].url, "http://pc.test:11434/api/chat");
    const body = JSON.parse(seen[0].init.body);
    assert.deepEqual([body.model, body.format, body.stream], ["m", "json", true]);
    assert.deepEqual(body.messages[0].images, ["QUJD"]);
    await ollama("text only", null, {});
    const b2 = JSON.parse(seen[1].init.body);
    assert.equal(seen[1].url, "http://localhost:11434/api/chat"); // defaults
    assert.equal(b2.model, "qwen2.5vl:3b");
    assert.equal(b2.messages[0].images, undefined);
  } finally { globalThis.fetch = real; }
});

test("local model: a missing model, a stream error and an unreachable PC give plain errors", async () => {
  const real = globalThis.fetch;
  try {
    globalThis.fetch = async () => new Response("{\"error\":\"model 'x' not found\"}", { status: 404 });
    await assert.rejects(() => ollama("x", null, {}), /ollama 404.*not found/);
    globalThis.fetch = async () => new Response(ndjson({ error: "out of memory" }), { status: 200 });
    await assert.rejects(() => ollama("x", null, {}), /out of memory/);
    globalThis.fetch = async () => new Response(ndjson({ done: true }), { status: 200 });
    await assert.rejects(() => ollama("x", null, {}), /no text/);
    globalThis.fetch = async () => { throw Object.assign(new TypeError("fetch failed"), { cause: { code: "ECONNREFUSED" } }); };
    await assert.rejects(() => ollama("x", null, {}), /not reachable.*ECONNREFUSED/);
  } finally { globalThis.fetch = real; }
});
