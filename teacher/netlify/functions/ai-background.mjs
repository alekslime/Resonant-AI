// Runs one AI job for up to 15 minutes. Only gets a job id; the data is in Blobs.
import { blobsStore } from "../lib/blobs.mjs";
import { runJob } from "../lib/jobs.mjs";

export default async (req) => {
  const { id } = await req.json();
  if (typeof id === "string" && /^\w+$/.test(id)) await runJob(id, { store: blobsStore() });
};

export const config = { background: true };
