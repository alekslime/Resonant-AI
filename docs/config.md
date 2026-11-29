# Keys, accounts and settings

Where every configurable value lives, and what you do when you change it. Nothing about a LiveKit project is
hardcoded in the app any more.

## Where each thing lives

| Thing | Where you set it | Takes effect |
|---|---|---|
| LiveKit URL, API key, API secret | `agent/.env` on the PC. The phone never sees them | Restart `token_server.py` and `agent_v2.py` |
| `TOKEN_KEY` | `agent/.env` and, on the phone, Server setup > Live token key. The two must match | Phone: next time Live opens. PC: restart `token_server.py` |
| Token server address (PC address and port) | Phone: Server setup > Live token address (or `live.tokenUrl` in `local.properties`, needs a rebuild). No default: with none set, Live says so | Next time Live opens |
| Cloud AI key, address, model on the phone | Server setup > Cloud AI key / address / model (or `cloud.*` in `local.properties`, needs a rebuild) | Next question. Saving also lifts "switched off after a wrong key" |
| Cloud AI key, address, model on the PC (`CLOUD_*`) | `agent/.env` | Restart `agent_v2.py` |
| Ollama address and model on the phone | Server setup (or `ollama.*` in `local.properties`) | Next question |
| Ollama address and model on the PC (`OLLAMA_*`) | `agent/.env` | Restart `agent_v2.py` |
| Picture model on the phone (`ollama.visionModel`) | `local.properties` only | Rebuild |
| Voice mode, language, hosted model ids (`VOICE_*`, `HOSTED_*`) | `agent/.env` | Restart `agent_v2.py` |
| Albanian voice from Microsoft (`HOSTED_TTS=edge:sq-AL-AnilaNeural` or `edge:sq-AL-IlirNeural`), Albanian-only mode. Needs `agent/edge_voice.py` and `pip install edge-tts`. The hosted voice stays as the fallback | `agent/.env` | Restart `agent_v2.py` |
| Gemini, Groq, Cartesia keys (bake-off) | `agent/.env` | Next run of `bakeoff.py` |
| Whisper and on-phone AI download addresses | Constants in `WhisperModelManager.kt` and `PhoneAiModelManager.kt` (Hugging Face, not tied to an account) | Rebuild |

`agent/.env.example` lists every variable the agent reads, with its default.

The Cloud AI key is used in two places that do not talk to each other: the PC agent (`CLOUD_API_KEY`) and the
phone (Server setup). A new Meta key means changing both.

## Switching accounts

One-time, for each account: fill in `agent/.env`, then `python config.py save NAME`.

1. `python config.py use NAME` makes that account the current `.env`. The old `.env` is kept as `.env.bak`.
2. Restart `token_server.py` and `agent_v2.py`. They only read `.env` when they start.
3. `python config.py check` tests the lot.
4. The phone needs nothing, because it gets the LiveKit address and its join token from your token server. Only if
   `TOKEN_KEY` differs between the two accounts, update Live token key in Server setup (`use` tells you).

A new PC or Wi-Fi changes only Live token address on the phone.

## `config.py`

Run from the `agent` folder.

| Command | What it does |
|---|---|
| `python config.py show` | Lists what is set. Secrets show only their last 4 characters |
| `python config.py check` | Tests against the real services, one line each: OK, WARN, FAIL or SKIP |
| `python config.py save NAME` | Keeps the current `.env` as `agent/profiles/NAME.env` (`--force` to replace one) |
| `python config.py use NAME` | Makes a profile the current `.env` |
| `python config.py list` | Your profiles, with the LiveKit project and key tail of each |

What `check` tests:

- LiveKit URL, key and secret as a set. Catches keys copied from different projects, and a PC clock that is off.
- LiveKit Inference (hosted voice, Albanian). This sends one tiny request and uses a few LiveKit credits.
- Ollama is up and has your model.
- The cloud model accepts the key (sends one 16-token message).
- Gemini and Groq keys. Cartesia is not checked here: use `python bakeoff.py check`.
- The token server is running with this `.env`. Catches "I switched account but forgot to restart", and prints the
  address and key to type on the phone.
- A variable set in the system environment that overrides `.env` (python-dotenv does not override those).

## Keeping keys safe

- `agent/.env`, `agent/.env.bak` and `agent/profiles/` are git-ignored. They hold full keys: leave them out of any
  zip you share.
- On the phone, keys are kept in the app's private storage (Android backup is off). They are not encrypted at rest.
- A key in `local.properties` is compiled into the APK. Do not give that APK to other people. A key typed in
  Server setup is not in the APK.
