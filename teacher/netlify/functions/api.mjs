// All /api/* requests. Slow AI work is handed to ai-background.
import { blobsStore } from "../lib/blobs.mjs";
import { makeHandler } from "../lib/core.mjs";

const store = blobsStore();

export default async (req) => {
  const handle = makeHandler({
    store,
    teacherKey: process.env.TEACHER_KEY,
    trigger: async (id) => {
      const r = await fetch(new URL("/.netlify/functions/ai-background", req.url), {
        method: "POST",
        headers: { "content-type": "application/json" },
        body: JSON.stringify({ id }),
      });
      if (!r.ok && r.status !== 202) throw new Error("Could not start the AI job (" + r.status + ")");
    },
  });
  return handle(req);
};

export const config = { path: "/api/*" };
