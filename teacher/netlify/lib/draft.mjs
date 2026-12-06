// Lesson draft helpers: prompt, JSON cleaning, plain fallback, and the call to a local Ollama model.
export const LAST = { en: "Key takeaway", sq: "Ideja kryesore" };
export const LANG = { en: "English", sq: "Albanian" };

const RULES =
  "Write for blind students in grades 6 to 9, to be read aloud. Use ONLY facts from the source; add nothing. " +
  'Exactly 5 sections. The last section is titled "{last}". Short sentences. ' +
  "Write numbers, dates and maths as words (no digits, no symbols). " +
  "Then exactly 3 multiple-choice questions with 4 options each and the index (0 to 3) of the correct option. " +
  "Questions must be answerable from the lesson.";
const SHAPE =
  'Return JSON only: {"title": str, "sections": [{"heading": str, "body": str}], ' +
  '"quiz": [{"question": str, "options": [str, str, str, str], "correct": int}]}';

export function generatePrompt(lang, src, hasImageOnly) {
  return (
    RULES.replace("{last}", LAST[lang]) +
    `\nLanguage of the lesson and quiz: ${LANG[lang]}.\n${SHAPE}\n` +
    (hasImageOnly ? "The source is the attached photo.\n" : `SOURCE:\n${src}\n`)
  );
}

export function simplifyPrompt(lang, draft) {
  return (
    `Rewrite every section body in shorter, simpler ${LANG[lang]} sentences for a younger student. ` +
    "Keep the same facts, the same 5 headings and the same quiz.\n" +
    SHAPE + "\nINPUT:\n" + JSON.stringify(draft)
  );
}

export function parseJson(text) {
  const t = String(text).trim().replace(/^```(?:json)?/i, "").replace(/```$/, "").trim();
  return JSON.parse(t);
}

export function cleanDraft(d, lang) {
  const secs = (d.sections || []).slice(0, 5).map((s) => ({
    heading: String(s.heading ?? "").trim(),
    body: String(s.body ?? "").trim(),
  }));
  while (secs.length < 5) secs.push({ heading: "", body: "" });
  secs[4].heading = LAST[lang] || LAST.en;
  const quiz = [];
  for (const q of (d.quiz || []).slice(0, 3)) {
    const opts = (q.options || []).slice(0, 4).map((o) => String(o).trim());
    if (opts.length < 2) continue;
    while (opts.length < 4) opts.push("");
    const c = Number.isInteger(q.correct) && q.correct >= 0 && q.correct < 4 ? q.correct : 0;
    quiz.push({ question: String(q.question ?? "").trim(), options: opts, correct: c });
  }
  return { title: String(d.title || secs[0].heading || "Lesson").trim(), sections: secs, quiz };
}

// No AI available: split the text into 5 parts; the teacher writes the quiz.
export function plainDraft(text, lang) {
  const sents = text.trim().split(/(?<=[.!?])\s+/).map((s) => s.trim()).filter(Boolean);
  const n = Math.max(1, Math.ceil(sents.length / 5));
  const secs = [];
  for (let i = 0; i < 5; i++) {
    secs.push({ heading: `${lang === "sq" ? "Pjesa" : "Part"} ${i + 1}`, body: sents.slice(i * n, i * n + n).join(" ") });
  }
  secs[4].heading = LAST[lang] || LAST.en;
  const quiz = [0, 1, 2].map(() => ({ question: "", options: ["", "", "", ""], correct: 0 }));
  return { title: (sents[0] || "Lesson").slice(0, 60), sections: secs, quiz };
}

// Calls a model on your own PC through Ollama. image = {mime, base64} or null. Returns the model's text.
// OLLAMA_URL (default http://localhost:11434) and OLLAMA_MODEL (default qwen2.5vl:3b) can be set; nothing else is needed.
// The answer is streamed, so a slow computer does not run into the request timeout while the model thinks.
export async function ollama(prompt, image, env = process.env) {
  const base = String(env.OLLAMA_URL || "http://localhost:11434").replace(/\/+$/, "");
  const model = env.OLLAMA_MODEL || "qwen2.5vl:3b";
  const message = { role: "user", content: prompt };
  if (image) message.images = [image.base64];
  let r;
  try {
    r = await fetch(`${base}/api/chat`, {
      method: "POST",
      headers: { "content-type": "application/json" },
      signal: AbortSignal.timeout(14 * 60 * 1000),
      body: JSON.stringify({ model, stream: true, format: "json", options: { temperature: 0.3 }, messages: [message] }),
    });
  } catch (e) {
    throw new Error(`Ollama is not reachable at ${base} (${e.cause?.code || e.message}). Is it running?`);
  }
  if (!r.ok) throw new Error(`ollama ${r.status}: ${(await r.text()).slice(0, 200)}`);
  let out = "", buf = "";
  const dec = new TextDecoder();
  const take = (line) => {
    if (!line.trim()) return;
    const j = JSON.parse(line);
    if (j.error) throw new Error("ollama: " + String(j.error).slice(0, 200));
    out += j.message?.content || "";
  };
  for await (const chunk of r.body) {
    buf += dec.decode(chunk, { stream: true });
    let i;
    while ((i = buf.indexOf("\n")) >= 0) { take(buf.slice(0, i)); buf = buf.slice(i + 1); }
  }
  take(buf);
  if (!out.trim()) throw new Error("ollama returned no text");
  return out;
}
