// Runs one AI job (generate or simplify). Called from the background function.
import crypto from "node:crypto";
import { cleanDraft, gemini, generatePrompt, parseJson, plainDraft, simplifyPrompt } from "./draft.mjs";

const uid = () => crypto.randomBytes(5).toString("hex");
const now = () => Math.floor(Date.now() / 1000);

export async function runJob(id, { store, llm = gemini, env = process.env }) {
  const job = await store.get("jobs/" + id);
  if (!job || job.status !== "working") return; // already taken, or unknown
  job.status = "running";
  await store.set("jobs/" + id, job);
  try {
    if (job.type === "generate") await generate(job, { store, llm, env });
    else await simplify(job, { llm, env });
    job.status = "done";
  } catch (e) {
    job.status = "error";
    job.error = String(e.message || e).slice(0, 300);
  }
  delete job.text; // keep the job record small
  await store.set("jobs/" + id, job);
}

async function generate(job, { store, llm, env }) {
  const src = (job.text || "").trim();
  let image = null;
  if (job.hasImage) {
    const buf = await store.getBlob("inputs/" + job.id);
    if (buf) image = { mime: job.mime, base64: Buffer.from(buf).toString("base64") };
  }
  const prompt = generatePrompt(job.lang, src, !src && !!image);
  let draft = null, ai = false, note = "", err = "";
  try {
    const raw = await llm(prompt, src ? null : image, env);
    draft = cleanDraft(parseJson(raw), job.lang);
    ai = true;
  } catch (e) {
    err = String(e.message || e);
  }
  if (!draft) {
    if (!src) throw new Error("Could not read the photo: " + err);
    draft = plainDraft(src, job.lang);
    note = `AI draft not available (${err}). Text split into parts; write the quiz yourself.`;
  }
  const lesson = {
    id: uid(), class_id: job.class_id, lang: job.lang, status: "draft", created: now(), ai, note, ...draft,
  };
  await store.set("lessons/" + lesson.id, lesson);
  job.lesson_id = lesson.id;
  if (job.hasImage) await store.del("inputs/" + job.id);
}

async function simplify(job, { llm, env }) {
  let out;
  try {
    out = cleanDraft(parseJson(await llm(simplifyPrompt(job.lang, job.input), null, env)), job.lang);
  } catch {
    // fallback: keep only the first sentence of each section
    out = JSON.parse(JSON.stringify(job.input));
    for (const s of out.sections) s.body = (s.body.trim().split(/(?<=[.!?])\s+/)[0]) || "";
  }
  job.result = out;
}
