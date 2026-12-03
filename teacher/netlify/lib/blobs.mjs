// Netlify Blobs adapter (used only in the deployed functions).
import { getStore } from "@netlify/blobs";

export function blobsStore() {
  const s = getStore({ name: "resonant", consistency: "strong" });
  return {
    get: (k) => s.get(k, { type: "json" }),
    set: (k, v) => s.setJSON(k, v),
    del: (k) => s.delete(k),
    list: async (p) => (await s.list({ prefix: p })).blobs.map((b) => b.key),
    getBlob: (k) => s.get(k, { type: "arrayBuffer" }),
    setBlob: (k, buf) => s.set(k, buf),
  };
}
