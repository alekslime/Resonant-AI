"""Asks LiveKit's Inference gateway one tiny question with the same credentials the agent uses,
and prints exactly what comes back. Run from the agent folder:  python inference_check.py"""
import asyncio
import datetime
import email.utils
import os

import aiohttp
from dotenv import load_dotenv

load_dotenv()
from livekit.agents.inference._utils import create_access_token, get_default_inference_url, resolve_credentials

key, secret = resolve_credentials(None, None)
print("LIVEKIT_URL            :", os.getenv("LIVEKIT_URL"))
print("API key used           :", key[:7] + "...", f"(length {len(key)}); secret length {len(secret)}")
print("LIVEKIT_INFERENCE_* set:", bool(os.getenv("LIVEKIT_INFERENCE_API_KEY") or os.getenv("LIVEKIT_INFERENCE_API_SECRET")))
print("gateway                :", get_default_inference_url())


async def main() -> None:
    token = create_access_token(key, secret)
    async with aiohttp.ClientSession() as http:
        async with http.post(
            get_default_inference_url() + "/chat/completions",
            headers={"Authorization": f"Bearer {token}"},
            json={"model": "openai/gpt-4.1-mini", "max_tokens": 5, "messages": [{"role": "user", "content": "hi"}]},
        ) as r:
            print("\nstatus :", r.status)
            for h, v in r.headers.items():
                if "livekit" in h.lower() or "retry" in h.lower():
                    print(f"header : {h}: {v}")
            print("body   :", (await r.text())[:600])
            server = r.headers.get("Date")
            if server:
                skew = (datetime.datetime.now(datetime.timezone.utc) - email.utils.parsedate_to_datetime(server)).total_seconds()
                print(f"\nclock  : this PC is {skew:+.0f} s from LiveKit's server clock (should be within a few seconds)")


asyncio.run(main())
