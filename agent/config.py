"""Swap and check Resonant's keys and accounts. Run from the agent folder.

  python config.py show           what is set (secrets show only their last 4 characters)
  python config.py check          test it against the real services (LiveKit, your model, Gemini, Groq ...)
  python config.py save NAME      keep the current .env as a profile (agent/profiles/NAME.env)
  python config.py use NAME       make a profile the current .env (the old one is kept as .env.bak)
  python config.py list           the profiles you have

Profiles are git-ignored, like .env. After `use`, restart token_server.py and agent_v2.py: they read .env when
they start. Nothing here prints a full key.
"""
from __future__ import annotations

import json
import os
import re
import shutil
import socket
import subprocess
import sys
from datetime import datetime, timezone
from email.utils import parsedate_to_datetime
from pathlib import Path
import urllib.error
import urllib.request

HERE = Path(__file__).resolve().parent
ENV = HERE / ".env"
BAK = HERE / ".env.bak"
PROFILES = HERE / "profiles"

SECRETS = {
    "LIVEKIT_API_KEY", "LIVEKIT_API_SECRET", "LIVEKIT_INFERENCE_API_KEY", "LIVEKIT_INFERENCE_API_SECRET",
    "TOKEN_KEY", "CLOUD_API_KEY", "GEMINI_API_KEY", "GROQ_API_KEY", "CARTESIA_API_KEY",
}
EXAMPLE_VALUES = {
    "your-livekit-api-key", "your-livekit-api-secret", "wss://your-project.livekit.cloud",
    "make-a-long-random-string",
}
ALBANIAN_OR_AUTO = {"sq", "al", "albanian", "shqip", "auto", "multi", "detect"}

counts = {"ok": 0, "fail": 0, "warn": 0, "skip": 0}


def say(kind: str, msg: str) -> None:
    counts[kind.lower()] += 1
    print(f"{kind.upper():5} {msg}")


def parse_env(path: Path) -> dict:
    data: dict = {}
    for raw in path.read_text(encoding="utf-8-sig").splitlines():
        line = raw.strip()
        if not line or line.startswith("#"):
            continue
        if line.startswith("export "):
            line = line[7:].strip()
        if "=" not in line:
            continue
        key, value = line.split("=", 1)
        key, value = key.strip(), value.strip()
        if len(value) >= 2 and value[0] in "\"'" and value[-1] == value[0]:
            value = value[1:-1]
        else:
            value = re.split(r"\s+#", value, maxsplit=1)[0].strip()
        data[key] = value
    return data


def mask(name: str, value: str) -> str:
    if not value:
        return "(empty)"
    if name not in SECRETS:
        return value
    if len(value) <= 8:
        return "****"
    return f"...{value[-4:]} (length {len(value)})"


def need_env() -> dict:
    if not ENV.exists():
        sys.exit("No agent/.env yet. Copy .env.example to .env and fill it in, or: python config.py use NAME")
    return parse_env(ENV)


def shadowed(cfg: dict) -> list:
    """Names that the system environment sets to something else. python-dotenv does not override those, so .env loses."""
    return [k for k, v in cfg.items() if k in os.environ and os.environ[k] != v]


def hosted_mode(cfg: dict) -> bool:
    return cfg.get("VOICE_BACKEND", "local").lower() == "hosted" or cfg.get("VOICE_LANGUAGE", "en").lower() in ALBANIAN_OR_AUTO


# ---------------------------------------------------------------- profiles

def profile_file(name: str) -> Path:
    if not re.fullmatch(r"[A-Za-z0-9_-]{1,40}", name):
        sys.exit("A profile name is letters, digits, - and _ only (up to 40).")
    return PROFILES / f"{name}.env"


def project_host(cfg: dict) -> str:
    return re.sub(r"^wss?://", "", cfg.get("LIVEKIT_URL", "")).rstrip("/") or "(no LIVEKIT_URL)"


def cmd_list() -> None:
    files = sorted(PROFILES.glob("*.env")) if PROFILES.exists() else []
    if not files:
        print("No profiles yet. Save the current .env with:  python config.py save NAME")
        return
    current = ENV.read_bytes() if ENV.exists() else None
    for f in files:
        cfg = parse_env(f)
        mark = "  <- current .env" if current is not None and f.read_bytes() == current else ""
        print(f"{f.stem:20} {project_host(cfg):45} key {mask('LIVEKIT_API_KEY', cfg.get('LIVEKIT_API_KEY', ''))}{mark}")


def cmd_save(name: str, force: bool) -> None:
    need_env()
    target = profile_file(name)
    if target.exists() and not force:
        sys.exit(f"Profile '{name}' already exists. Use  python config.py save {name} --force  to replace it.")
    PROFILES.mkdir(exist_ok=True)
    shutil.copy2(ENV, target)
    print(f"Saved the current .env as profile '{name}'.")


def cmd_use(name: str) -> None:
    src = profile_file(name)
    if not src.exists():
        print(f"No profile called '{name}'.")
        cmd_list()
        sys.exit(1)
    old = parse_env(ENV) if ENV.exists() else {}
    if ENV.exists() and ENV.read_bytes() != src.read_bytes():
        shutil.copy2(ENV, BAK)
        print("The old .env is kept as .env.bak (save it as a profile first if you want to keep it).")
    shutil.copy2(src, ENV)
    new = parse_env(ENV)
    print(f"Now using '{name}': {project_host(new)}")
    if old and old.get("TOKEN_KEY") != new.get("TOKEN_KEY"):
        print("TOKEN_KEY changed: update 'Live token key' on the phone (Settings > Debug Mode > Server setup).")
    print("Restart token_server.py and agent_v2.py now, they read .env only when they start. Then:  python config.py check")
    for k in shadowed(new):
        print(f"WARNING {k} is also set in your system environment and wins over .env. Remove it there.")


# ---------------------------------------------------------------- show

def cmd_show() -> None:
    cfg = need_env()
    print(f"{ENV}\n")
    for k, v in cfg.items():
        print(f"  {k:30} {mask(k, v)}")
    print(f"\nVoice: {'hosted (LiveKit Inference)' if hosted_mode(cfg) else 'local (Whisper, Ollama, Kokoro)'}")
    print(f"Cloud model: {'on, ' + cfg.get('CLOUD_MODEL', 'muse-spark-1.3') if cfg.get('CLOUD_API_KEY') else 'off (Ollama answers)'}")
    for k in shadowed(cfg):
        print(f"WARNING {k} is also set in your system environment and wins over .env. Remove it there.")


# ---------------------------------------------------------------- check

def http(method: str, url: str, headers: dict | None = None, data: bytes | None = None, timeout: int = 15):
    """(status, body, headers). status is None when the service could not be reached at all."""
    req = urllib.request.Request(url, data=data, method=method, headers={"User-Agent": "resonant-config/1.0", **(headers or {})})
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            return r.status, r.read().decode("utf-8", "replace"), r.headers
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode("utf-8", "replace"), e.headers
    except (urllib.error.URLError, socket.timeout, OSError) as e:
        return None, str(getattr(e, "reason", e)), {}


def clock_skew(headers) -> float | None:
    date = headers.get("Date") if headers else None
    if not date:
        return None
    return (datetime.now(timezone.utc) - parsedate_to_datetime(date)).total_seconds()


def check_livekit(cfg: dict) -> None:
    try:
        from livekit import api
    except ImportError:
        say("skip", "LiveKit: livekit-api is not installed here (pip install livekit-api)")
        return
    url, key, secret = cfg["LIVEKIT_URL"], cfg["LIVEKIT_API_KEY"], cfg["LIVEKIT_API_SECRET"]
    token = api.AccessToken(key, secret).with_grants(api.VideoGrants(room_list=True)).to_jwt()
    host = re.sub(r"^ws", "http", url).rstrip("/")
    code, body, headers = http(
        "POST", host + "/twirp/livekit.RoomService/ListRooms",
        {"Authorization": "Bearer " + token, "Content-Type": "application/json"}, b"{}",
    )
    if code == 200:
        say("ok", f"LiveKit accepts this URL, key and secret together ({project_host(cfg)})")
    elif code in (401, 403):
        say("fail", "LiveKit refused the key and secret for this URL. They are probably from different projects: copy all "
                    "three from the SAME project (dashboard > Settings > Keys). A wrong PC clock does this too, see below.")
    elif code is None:
        say("fail", f"Cannot reach LiveKit at {host}: {body}")
    elif code in (400, 404, 415):
        say("warn", f"LiveKit answered {code} to this check itself ({body[:80]}). That may be the checker, not your keys: try the phone.")
    else:
        say("fail", f"LiveKit answered {code}: {body[:120]}")
    skew = clock_skew(headers)
    if skew is not None:
        if abs(skew) > 30:
            say("fail", f"This PC's clock is {skew:+.0f} s from LiveKit's. Set the time zone and automatic time, or tokens are refused.")
        else:
            say("ok", f"PC clock is within {abs(skew):.0f} s of LiveKit's")


def check_inference() -> None:
    script = HERE / "inference_check.py"
    try:
        out = subprocess.run([sys.executable, str(script)], cwd=HERE, capture_output=True, text=True, timeout=45)
    except (subprocess.TimeoutExpired, OSError) as e:
        say("fail", f"LiveKit Inference check did not finish: {e}")
        return
    text = out.stdout + out.stderr
    m = re.search(r"^status\s*:\s*(\d+)", text, re.M)
    if m and m.group(1) == "200":
        say("ok", "LiveKit Inference (hosted voice) answered 200")
    elif m:
        body = re.search(r"^body\s*:\s*(.*)", text, re.M)
        say("fail", f"LiveKit Inference answered {m.group(1)}: {(body.group(1) if body else '')[:150]}")
    else:
        last = text.strip().splitlines()[-1][:150] if text.strip() else "no output"
        say("fail", "LiveKit Inference check could not run: " + last)


def check_ollama(cfg: dict, required: bool) -> None:
    base = cfg.get("OLLAMA_URL", "http://localhost:11434/v1").rstrip("/")
    base = re.sub(r"/v1$", "", base)
    model = cfg.get("OLLAMA_MODEL", "llama3.2")
    code, body, _ = http("GET", base + "/api/tags", timeout=5)
    miss = "fail" if required else "warn"
    if code != 200:
        say(miss, f"Ollama is not answering at {base}" + ("" if required else " (only the fallback and command router)"))
        return
    names = [m.get("name", "") for m in json.loads(body).get("models", [])]
    if any(n == model or n.startswith(model + ":") for n in names):
        say("ok", f"Ollama is up and has {model}")
    else:
        say(miss, f"Ollama is up but has no '{model}'. Run: ollama pull {model}")


def check_cloud(cfg: dict) -> None:
    key = cfg.get("CLOUD_API_KEY", "")
    if not key:
        say("skip", "Cloud model: no CLOUD_API_KEY (Ollama answers)")
        return
    base = cfg.get("CLOUD_BASE_URL", "https://api.meta.ai/v1").rstrip("/")
    model = cfg.get("CLOUD_MODEL", "muse-spark-1.3")
    payload = json.dumps({"model": model, "max_tokens": 16, "messages": [{"role": "user", "content": "hi"}]}).encode()
    code, body, _ = http("POST", base + "/chat/completions", {"Authorization": "Bearer " + key, "Content-Type": "application/json"}, payload, 30)
    if code == 200:
        say("ok", f"Cloud model {model} accepted the key")
    elif code in (401, 403):
        say("fail", f"Cloud model refused the key (HTTP {code})")
    elif code == 402:
        say("fail", "Cloud model says billing or credits are missing (HTTP 402)")
    elif code == 429:
        say("warn", "Cloud model is rate limiting this key (HTTP 429)")
    elif code is None:
        say("fail", f"Cannot reach the cloud model at {base}: {body}")
    else:
        say("fail", f"Cloud model answered {code}: {body[:120]}")


def check_simple_key(cfg: dict, name: str, url: str, header: dict) -> None:
    if not cfg.get(name):
        say("skip", f"{name} not set")
        return
    code, body, _ = http("GET", url, header)
    if code == 200:
        say("ok", f"{name} works")
    elif code is None:
        say("fail", f"{name}: cannot reach the service: {body}")
    else:
        say("fail", f"{name} was refused (HTTP {code})")


def lan_ip() -> str | None:
    try:
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.connect(("8.8.8.8", 80))  # no packet is sent; this only picks the outgoing interface
        ip = s.getsockname()[0]
        s.close()
        return ip
    except OSError:
        return None


def check_token_server(cfg: dict) -> None:
    port = cfg.get("TOKEN_PORT", "8787")
    code, body, _ = http("GET", f"http://127.0.0.1:{port}/token?name=config-check", {"X-Resonant-Key": cfg["TOKEN_KEY"]}, timeout=5)
    if code is None:
        say("skip", f"Token server is not running on port {port}. Start it (dev.ps1) before the phone connects.")
    elif code == 200:
        served = json.loads(body).get("serverUrl", "")
        if served != cfg["LIVEKIT_URL"]:
            say("fail", f"The running token server hands out {served}, but .env says {cfg['LIVEKIT_URL']}. Restart token_server.py.")
        else:
            say("ok", "Token server is running with this .env")
    elif code == 401:
        say("fail", "Token server refused the TOKEN_KEY from .env: it was started with a different one. Restart token_server.py.")
    else:
        say("fail", f"Token server answered {code}")
    ip = lan_ip()
    if ip:
        print(f"\nPhone, Settings > Debug Mode > Server setup:\n  Live token address  {ip}:{port}\n  Live token key      {mask('TOKEN_KEY', cfg['TOKEN_KEY'])}")


def cmd_check() -> None:
    cfg = need_env()
    for name in ("LIVEKIT_URL", "LIVEKIT_API_KEY", "LIVEKIT_API_SECRET", "TOKEN_KEY"):
        value = cfg.get(name, "")
        if not value:
            say("fail", f"{name} is empty in .env")
        elif value in EXAMPLE_VALUES:
            say("fail", f"{name} is still the example value")
    if cfg.get("LIVEKIT_URL") and not cfg["LIVEKIT_URL"].startswith(("wss://", "ws://")):
        say("fail", "LIVEKIT_URL must start with wss:// (the phone cannot join with https://)")
    for k in shadowed(cfg):
        say("warn", f"{k} is also set in your system environment and wins over .env. Remove it there.")
    if counts["fail"]:
        print("\nFix the lines above first, nothing else is tested until they are right.")
        sys.exit(1)

    hosted = hosted_mode(cfg)
    check_livekit(cfg)
    if hosted:
        check_inference()
    check_ollama(cfg, required=not hosted and not cfg.get("CLOUD_API_KEY"))
    check_cloud(cfg)
    check_simple_key(cfg, "GEMINI_API_KEY", "https://generativelanguage.googleapis.com/v1beta/models?pageSize=1", {"x-goog-api-key": cfg.get("GEMINI_API_KEY", "")})
    check_simple_key(cfg, "GROQ_API_KEY", "https://api.groq.com/openai/v1/models", {"Authorization": "Bearer " + cfg.get("GROQ_API_KEY", "")})
    if cfg.get("CARTESIA_API_KEY"):
        say("skip", "CARTESIA_API_KEY is set; not checked here, run: python bakeoff.py check")
    check_token_server(cfg)
    print(f"\n{counts['ok']} ok, {counts['warn']} warnings, {counts['fail']} failed, {counts['skip']} skipped")
    sys.exit(1 if counts["fail"] else 0)


def main(argv: list) -> None:
    if not argv or argv[0] in ("-h", "--help", "help"):
        print(__doc__)
        return
    cmd, rest = argv[0], argv[1:]
    if cmd == "show":
        cmd_show()
    elif cmd == "check":
        cmd_check()
    elif cmd == "list":
        cmd_list()
    elif cmd == "save" and rest:
        cmd_save(rest[0], "--force" in rest)
    elif cmd == "use" and rest:
        cmd_use(rest[0])
    else:
        print(__doc__)
        sys.exit(2)


if __name__ == "__main__":
    main(sys.argv[1:])
