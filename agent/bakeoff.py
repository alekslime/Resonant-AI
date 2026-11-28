"""
Resonant Day 1 bake-off (fully free, no card): Albanian STT + TTS.

STT : Gemini (free API key)  |  Groq Whisper (free key)  |  Cartesia Ink Whisper (optional)
TTS : sq-AL-AnilaNeural and sq-AL-IlirNeural via edge-tts (no key at all)

Keys go in agent/.env (any you leave out are skipped):
    GEMINI_API_KEY=...      # aistudio.google.com -> Get API key
    GROQ_API_KEY=...        # console.groq.com -> API keys
    CARTESIA_API_KEY=...    # optional
    GEMINI_MODEL=gemini-flash-latest      # optional override
    GROQ_STT_MODEL=whisper-large-v3       # optional override (try whisper-large-v3-turbo)

Install:
    pip install requests sounddevice numpy edge-tts

Steps:
    python bakeoff.py check            # verifies keys and that sq-AL voices exist
    python bakeoff.py record           # you read the 15 sentences aloud (saved to bakeoff/audio/)
    python bakeoff.py run              # STT + TTS on everything, writes bakeoff/report.html + report.md
    python bakeoff.py record --only 3  # re-record one sentence (also: --redo for all)
    python bakeoff.py normalize        # boost the volume of existing quiet recordings

Drop-in WAVs also work: 16 kHz mono files named bakeoff/audio/01.wav ... 15.wav.
Free-tier note: Gemini's free tier may use your audio to improve Google products.
Use only your own test voice here, never real student recordings.
Open bakeoff/report.html and have a native speaker rate the voices; "Export ratings" saves a CSV.
"""
import argparse
import asyncio
import base64
import html
import json
import os
import re
import statistics
import sys
import time
import unicodedata
import wave
from pathlib import Path

import requests

try:
    from dotenv import load_dotenv
    load_dotenv()
except ImportError:
    pass

# ---- edit these if a sentence sounds unnatural to a native speaker ---------------------------
SENTENCES = [
    "Përshëndetje, si je sot?",
    "Mund të më shpjegosh çfarë është fotosinteza?",
    "Bimët marrin dritën e diellit, ujin dhe dioksidin e karbonit për të prodhuar ushqim.",
    "Ku zhvillohet fotosinteza në qelizën e bimës?",
    "Klorofili është pigmenti i gjelbër që thith dritën.",
    "Më ngadalë, të lutem.",
    "Përsërite atë që the më parë.",
    "Pse janë gjethet e bimëve me ngjyrë të gjelbër?",
    "Ma shpjego më thjesht, nuk e kuptova mirë.",
    "Çfarë çlirojnë bimët gjatë fotosintezës, oksigjen apo dioksid karboni?",
    "Faleminderit shumë, tani jam gati për pyetjet.",
    "Sa orë ka një ditë dhe sa muaj ka një vit?",
    "Kryeqyteti i Shqipërisë është Tirana, dhe ndodhet në mes të vendit.",
    "Po, mendoj se e kuptova.",
    "Jo, nuk jam i sigurt për përgjigjen.",
]
VOICES = ["sq-AL-AnilaNeural", "sq-AL-IlirNeural"]  # edge-tts voices
LANG = "sq-AL"
# -----------------------------------------------------------------------------------------------

ROOT = Path(__file__).parent / "bakeoff"
AUDIO = ROOT / "audio"
TTS_DIR = ROOT / "tts"
SAMPLE_RATE = 16000

GEMINI_KEY = os.getenv("GEMINI_API_KEY", "")
GROQ_KEY = os.getenv("GROQ_API_KEY", "")
CARTESIA_KEY = os.getenv("CARTESIA_API_KEY", "")
GEMINI_MODEL = os.getenv("GEMINI_MODEL", "gemini-flash-latest")
GROQ_MODEL = os.getenv("GROQ_STT_MODEL", "whisper-large-v3")


# ---------------------------------------------------------------- helpers
def need_any():
    if not (GEMINI_KEY or GROQ_KEY or CARTESIA_KEY):
        sys.exit("Put at least one of GEMINI_API_KEY / GROQ_API_KEY / CARTESIA_API_KEY in agent/.env.")


def normalize_wav(path, target=0.9):
    """Peak-normalise a 16-bit mono wav in place. Returns (old_peak, new_peak) as 0..1."""
    import numpy as np
    with wave.open(str(path), "rb") as w:
        params = w.getparams()
        a = np.frombuffer(w.readframes(w.getnframes()), dtype="int16").astype("float32")
    peak = float(np.abs(a).max()) / 32768 if a.size else 0.0
    if peak > 0.002:
        a = np.clip(a * (target / peak), -32768, 32767)
    with wave.open(str(path), "wb") as w:
        w.setparams(params)
        w.writeframes(a.astype("int16").tobytes())
    return peak, (target if peak > 0.002 else peak)


def wav_path(i):
    return AUDIO / f"{i + 1:02d}.wav"


def wav_seconds(path):
    with wave.open(str(path), "rb") as w:
        return w.getnframes() / w.getframerate()


def normalize(text, fold=False):
    text = unicodedata.normalize("NFC", text.lower())
    if fold:
        text = unicodedata.normalize("NFD", text)
        text = "".join(c for c in text if unicodedata.category(c) != "Mn")
    text = re.sub(r"[^\w\s]", " ", text)
    return text.split()


def wer(ref, hyp, fold=False):
    r, h = normalize(ref, fold), normalize(hyp, fold)
    if not r:
        return 0.0 if not h else 1.0
    prev = list(range(len(h) + 1))
    for i, rw in enumerate(r, 1):
        cur = [i]
        for j, hw in enumerate(h, 1):
            cur.append(min(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + (rw != hw)))
        prev = cur
    return prev[-1] / len(r)


# ---------------------------------------------------------------- STT
def gemini_stt(session, path):
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{GEMINI_MODEL}:generateContent"
    body = {
        "contents": [{"parts": [
            {"text": "Transcribe this Albanian speech exactly as spoken. Output only the transcript, "
                     "no translation, no commentary. If there is no speech, output nothing."},
            {"inline_data": {"mime_type": "audio/wav", "data": base64.b64encode(path.read_bytes()).decode()}},
        ]}],
        "generationConfig": {"temperature": 0},
    }
    t0 = time.perf_counter()
    r = session.post(url, headers={"x-goog-api-key": GEMINI_KEY}, json=body, timeout=60)
    dt = time.perf_counter() - t0
    if r.status_code >= 400:
        raise RuntimeError(f"HTTP {r.status_code}: {r.text[:250]}")
    parts = (r.json().get("candidates") or [{}])[0].get("content", {}).get("parts", [])
    return "".join(p.get("text", "") for p in parts).strip(), dt, "ok"


def groq_stt(session, path):
    url = "https://api.groq.com/openai/v1/audio/transcriptions"
    t0 = time.perf_counter()
    with open(path, "rb") as f:
        r = session.post(url, headers={"Authorization": f"Bearer {GROQ_KEY}"}, timeout=60,
                         files={"file": (path.name, f, "audio/wav")},
                         data={"model": GROQ_MODEL, "language": "sq", "temperature": "0",
                               "response_format": "json"})
    dt = time.perf_counter() - t0
    r.raise_for_status()
    return r.json().get("text", "").strip(), dt, "ok"


def cartesia_stt(session, path):
    # Cartesia REST speech-to-text. Verify the endpoint/version against their current docs if this errors.
    url = "https://api.cartesia.ai/stt"
    headers = {"X-API-Key": CARTESIA_KEY, "Cartesia-Version": "2025-04-16"}
    t0 = time.perf_counter()
    with open(path, "rb") as f:
        r = session.post(url, headers=headers, timeout=30,
                         files={"file": (path.name, f, "audio/wav")},
                         data={"model": "ink-whisper", "language": "sq"})
    dt = time.perf_counter() - t0
    r.raise_for_status()
    return r.json().get("text", ""), dt, "ok"


# ---------------------------------------------------------------- TTS
def edge_tts_synth(text, voice, out_path):
    import edge_tts

    async def go():
        t0 = time.perf_counter()
        first = None
        chunks = []
        async for ev in edge_tts.Communicate(text, voice).stream():
            if ev["type"] == "audio":
                if first is None:
                    first = time.perf_counter() - t0
                chunks.append(ev["data"])
        return first, time.perf_counter() - t0, b"".join(chunks)

    first, total, data = asyncio.run(go())
    if not data:
        raise RuntimeError("no audio returned")
    out_path.write_bytes(data)
    return first or total, total


# ---------------------------------------------------------------- commands
def cmd_check(_):
    ok = False
    if GEMINI_KEY:
        r = requests.get("https://generativelanguage.googleapis.com/v1beta/models",
                         headers={"x-goog-api-key": GEMINI_KEY}, timeout=30)
        print("Gemini key:", "OK" if r.status_code == 200 else f"FAILED {r.status_code} {r.text[:150]}")
        if r.status_code == 200:
            names = [m["name"].split("/")[-1] for m in r.json().get("models", [])
                     if "generateContent" in m.get("supportedGenerationMethods", [])]
            print(f"  using model '{GEMINI_MODEL}'; available: {', '.join(sorted(names)[:25])}")
            ok = True
    else:
        print("Gemini key: not set")
    if GROQ_KEY:
        r = requests.get("https://api.groq.com/openai/v1/models",
                         headers={"Authorization": f"Bearer {GROQ_KEY}"}, timeout=30)
        print("Groq key:", "OK" if r.status_code == 200 else f"FAILED {r.status_code} {r.text[:150]}")
        ok = ok or r.status_code == 200
    else:
        print("Groq key: not set")
    print("Cartesia key:", "set" if CARTESIA_KEY else "not set (skipped)")
    try:
        import edge_tts

        voices = asyncio.run(edge_tts.list_voices())
        names = sorted(v["ShortName"] for v in voices if v["Locale"].lower() == LANG.lower())
        print(f"edge-tts voices for {LANG}: {', '.join(names) if names else 'NONE FOUND'}")
    except Exception as e:  # noqa: BLE001
        print("edge-tts problem:", e, "(pip install edge-tts)")
    try:
        import sounddevice as sd
        print("Default microphone:", sd.query_devices(kind="input")["name"])
    except Exception as e:  # noqa: BLE001
        print("sounddevice problem:", e, "(you can still drop your own WAVs into bakeoff/audio/)")
    if not ok and not CARTESIA_KEY:
        print("No working STT key yet.")


def cmd_record(args):
    import numpy as np
    import sounddevice as sd

    AUDIO.mkdir(parents=True, exist_ok=True)
    for i, sentence in enumerate(SENTENCES):
        if args.only and (i + 1) != args.only:
            continue
        p = wav_path(i)
        if p.exists() and not (args.redo or args.only):
            print(f"[{i + 1:02d}] already recorded, skipping (use --redo)")
            continue
        print(f"\n[{i + 1:02d}/{len(SENTENCES)}]  {sentence}")
        input("   Enter to start, speak, then Enter to stop... ")
        frames = []
        with sd.InputStream(samplerate=SAMPLE_RATE, channels=1, dtype="int16",
                            callback=lambda indata, n, t, s: frames.append(indata.copy())):
            input("   recording... ")
        audio = np.concatenate(frames) if frames else np.zeros((0, 1), dtype="int16")
        with wave.open(str(p), "wb") as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(SAMPLE_RATE)
            w.writeframes(audio.tobytes())
        old, _ = normalize_wav(p)
        warn = "  <-- very quiet, consider re-recording closer to the mic" if old < 0.05 else ""
        print(f"   saved {p.name} ({len(audio) / SAMPLE_RATE:.1f}s, peak was {old:.2f}){warn}")


def cmd_normalize(_):
    for i in range(len(SENTENCES)):
        p = wav_path(i)
        if p.exists():
            old, _new = normalize_wav(p)
            print(f"{p.name}: peak {old:.3f} -> boosted" + ("  (very quiet)" if old < 0.05 else ""))


def run_stt():
    session = requests.Session()
    providers = []
    if GEMINI_KEY:
        providers.append(("gemini", gemini_stt))
    if GROQ_KEY:
        providers.append(("groq", groq_stt))
    if CARTESIA_KEY:
        providers.append(("cartesia", cartesia_stt))

    first = next((wav_path(i) for i in range(len(SENTENCES)) if wav_path(i).exists()), None)
    if first:  # warm up connections so the first timed call isn't penalised
        for _, fn in providers:
            try:
                fn(session, first)
            except Exception:  # noqa: BLE001
                pass

    rows = []
    for i, ref in enumerate(SENTENCES):
        p = wav_path(i)
        if not p.exists():
            print(f"[{i + 1:02d}] no recording, skipped")
            continue
        row = {"n": i + 1, "ref": ref, "audio_s": round(wav_seconds(p), 2), "stt": {}}
        for name, fn in providers:
            try:
                text, dt, status = fn(session, p)
                row["stt"][name] = {"text": text, "latency": round(dt, 2), "status": status,
                                    "wer": round(wer(ref, text), 3),
                                    "wer_folded": round(wer(ref, text, fold=True), 3)}
            except Exception as e:  # noqa: BLE001
                row["stt"][name] = {"text": "", "latency": None, "status": f"error: {e}",
                                    "wer": 1.0, "wer_folded": 1.0}
            r = row["stt"][name]
            print(f"[{i + 1:02d}] {name:9s} {r['latency']}s  WER {r['wer']:.2f}  {r['text']!r}")
            if str(r["status"]).startswith("error"):
                print(f"     -> {r['status'][:300]}")
        rows.append(row)
    return rows, [n for n, _ in providers]


def run_tts():
    TTS_DIR.mkdir(parents=True, exist_ok=True)
    try:  # warm-up
        edge_tts_synth("Përshëndetje.", VOICES[0], TTS_DIR / "_warmup.mp3")
    except Exception as e:  # noqa: BLE001
        print("TTS warm-up failed:", e)
    rows = []
    for i, text in enumerate(SENTENCES):
        row = {"n": i + 1, "tts": {}}
        for v in VOICES:
            out = TTS_DIR / f"{i + 1:02d}_{v}.mp3"
            try:
                ttfb, total = edge_tts_synth(text, v, out)
                row["tts"][v] = {"first_audio": round(ttfb, 2), "total": round(total, 2),
                                 "file": f"tts/{out.name}"}
            except Exception as e:  # noqa: BLE001
                row["tts"][v] = {"first_audio": None, "total": None, "file": None, "error": str(e)}
            print(f"[{i + 1:02d}] {v}  first audio {row['tts'][v]['first_audio']}s")
        rows.append(row)
    return rows


def med(xs):
    xs = [x for x in xs if x is not None]
    return round(statistics.median(xs), 2) if xs else None


def avg(xs):
    xs = [x for x in xs if x is not None]
    return round(sum(xs) / len(xs), 3) if xs else None


def summarize(stt_rows, providers, tts_rows):
    s = {"stt": {}, "tts": {}}
    for p in providers:
        items = [r["stt"][p] for r in stt_rows if p in r["stt"]]
        s["stt"][p] = {
            "avg_wer": avg([i["wer"] for i in items]),
            "avg_wer_folded": avg([i["wer_folded"] for i in items]),
            "median_latency": med([i["latency"] for i in items]),
            "empty_or_failed": sum(1 for i in items if not i["text"]),
            "n": len(items),
        }
    for v in VOICES:
        items = [r["tts"][v] for r in tts_rows if v in r["tts"]]
        s["tts"][v] = {"median_first_audio": med([i["first_audio"] for i in items]),
                       "failed": sum(1 for i in items if i["first_audio"] is None)}
    return s


def write_reports(stt_rows, providers, tts_rows, summary):
    (ROOT / "results.json").write_text(
        json.dumps({"stt": stt_rows, "tts": tts_rows, "summary": summary}, ensure_ascii=False, indent=2),
        encoding="utf-8")

    # markdown
    md = ["# Resonant bake-off\n", "## STT summary (lower WER is better)\n",
          "| provider | avg WER | avg WER (ignoring ë/ç) | median latency s | empty/failed | clips |",
          "|---|---|---|---|---|---|"]
    for p, v in summary["stt"].items():
        md.append(f"| {p} | {v['avg_wer']} | {v['avg_wer_folded']} | {v['median_latency']} | "
                  f"{v['empty_or_failed']} | {v['n']} |")
    md += ["\n## TTS summary\n", "| voice | median first audio s | failed |", "|---|---|---|"]
    for v, d in summary["tts"].items():
        md.append(f"| {v} | {d['median_first_audio']} | {d['failed']} |")
    md += ["\n## Per sentence\n"]
    for r in stt_rows:
        md.append(f"**{r['n']:02d}** {r['ref']}  ({r['audio_s']}s audio)")
        for p in providers:
            x = r["stt"][p]
            md.append(f"- {p}: `{x['text']}`  WER {x['wer']}  {x['latency']}s  {x['status']}")
        md.append("")
    (ROOT / "report.md").write_text("\n".join(md), encoding="utf-8")

    # html with audio players + rating form for a native speaker
    tts_by_n = {r["n"]: r for r in tts_rows}
    h = ["<meta charset='utf-8'><title>Resonant bake-off</title>",
         "<style>body{font:15px system-ui;max-width:980px;margin:24px auto;padding:0 12px}"
         "table{border-collapse:collapse;width:100%}td,th{border:1px solid #ccc;padding:6px;vertical-align:top}"
         ".ref{font-weight:600}.bad{color:#b00}select{width:60px}</style>",
         "<h1>Resonant bake-off</h1><h2>STT summary</h2><table><tr><th>provider<th>avg WER<th>avg WER (no ë/ç)"
         "<th>median latency s<th>empty/failed</tr>"]
    for p, v in summary["stt"].items():
        h.append(f"<tr><td>{p}<td>{v['avg_wer']}<td>{v['avg_wer_folded']}<td>{v['median_latency']}"
                 f"<td>{v['empty_or_failed']}</tr>")
    h.append("</table><h2>TTS summary</h2><table><tr><th>voice<th>median first audio s<th>failed</tr>")
    for v, d in summary["tts"].items():
        h.append(f"<tr><td>{v}<td>{d['median_first_audio']}<td>{d['failed']}</tr>")
    h.append("</table><h2>Per sentence</h2>"
             "<p>Native rater: score each voice 1-5 for pronunciation and naturalness, then click Export ratings.</p>"
             "<table><tr><th>#<th>What was said / what each STT heard<th>Voices</tr>")
    for r in stt_rows:
        cell = [f"<div class='ref'>{html.escape(r['ref'])}</div>"]
        for p in providers:
            x = r["stt"][p]
            cls = "bad" if x["wer"] > 0.3 else ""
            cell.append(f"<div class='{cls}'>{p}: {html.escape(x['text']) or '(empty)'} "
                        f"<small>WER {x['wer']}, {x['latency']}s</small></div>")
        voices = []
        for v in VOICES:
            t = tts_by_n.get(r["n"], {"tts": {}})["tts"].get(v, {})
            if t.get("file"):
                voices.append(
                    f"<div>{v.split('-')[2]} <small>{t['first_audio']}s</small><br>"
                    f"<audio controls preload='none' src='{t['file']}'></audio><br>"
                    f"<select data-k='{r['n']}|{v}|pron'><option>-</option>"
                    + "".join(f"<option>{k}</option>" for k in range(1, 6)) + "</select> pron "
                    f"<select data-k='{r['n']}|{v}|nat'><option>-</option>"
                    + "".join(f"<option>{k}</option>" for k in range(1, 6)) + "</select> natural</div>")
        h.append(f"<tr><td>{r['n']}<td>{''.join(cell)}<td>{''.join(voices)}</tr>")
    h.append("</table><p><button onclick='ex()'>Export ratings</button></p>"
             "<script>function ex(){let rows=['sentence,voice,metric,score'];"
             "document.querySelectorAll('select').forEach(s=>{if(s.value!='-'){rows.push(s.dataset.k.split('|').join(',')+','+s.value)}});"
             "let a=document.createElement('a');a.href=URL.createObjectURL(new Blob([rows.join('\\n')]));"
             "a.download='ratings.csv';a.click()}</script>")
    (ROOT / "report.html").write_text("\n".join(h), encoding="utf-8")


def cmd_run(_):
    need_any()
    ROOT.mkdir(exist_ok=True)
    if not any(wav_path(i).exists() for i in range(len(SENTENCES))):
        sys.exit("No recordings found. Run: python bakeoff.py record")
    stt_rows, providers = run_stt()
    tts_rows = run_tts()
    summary = summarize(stt_rows, providers, tts_rows)
    write_reports(stt_rows, providers, tts_rows, summary)
    print("\n=== SUMMARY ===")
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    print(f"\nOpen {ROOT / 'report.html'} (give it to a native speaker to rate the voices).")


def main():
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest="cmd", required=True)
    sub.add_parser("check").set_defaults(fn=cmd_check)
    rec = sub.add_parser("record")
    rec.add_argument("--only", type=int, help="re-record just this sentence number")
    rec.add_argument("--redo", action="store_true", help="re-record everything")
    rec.set_defaults(fn=cmd_record)
    sub.add_parser("run").set_defaults(fn=cmd_run)
    sub.add_parser("normalize", help="boost volume of existing recordings").set_defaults(fn=cmd_normalize)
    args = ap.parse_args()
    args.fn(args)


if __name__ == "__main__":
    main()
