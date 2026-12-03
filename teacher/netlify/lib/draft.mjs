// Lesson draft helpers: prompt, JSON cleaning, plain fallback, Gemini call.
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

// Gemini REST call. image = {mime, base64} or null. Returns the model's text.
export async function gemini(prompt, image, env = process.env) {
  const key = env.GEMINI_API_KEY;
  if (!key) throw new Error("no AI configured (set GEMINI_API_KEY in Netlify)");
  const model = env.GEMINI_MODEL || "gemini-flash-latest";
  const parts = [{ text: prompt }];
  if (image) parts.push({ inline_data: { mime_type: image.mime, data: image.base64 } });
  const r = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`, {
    method: "POST",
    headers: { "x-goog-api-key": key, "content-type": "application/json" },
    body: JSON.stringify({
      contents: [{ parts }],
      generationConfig: { responseMimeType: "application/json", temperature: 0.3 },
    }),
  });
  if (!r.ok) throw new Error(`gemini ${r.status}: ${(await r.text()).slice(0, 200)}`);
  const j = await r.json();
  const out = j?.candidates?.[0]?.content?.parts?.[0]?.text;
  if (!out) throw new Error("gemini returned no text");
  return out;
}
