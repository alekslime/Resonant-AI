"""
Resonant PC agent v2 - the same voice loop, now on LiveKit's AgentSession.

  phone mic -> LiveKit -> Silero VAD -> faster-whisper -> Ollama (or the cloud model, Ollama as fallback)
  -> Kokoro (streamed) -> LiveKit -> phone speaker

What AgentSession does for us (agent.py did it by hand): turn taking, real barge-in (talk over her and she
stops), streaming from the LLM into the TTS, and the interrupt/cancel plumbing.
What stays Resonant's: the phone protocol (state, captions, commands, typed text, hold-to-talk, material,
voice settings), the spoken quiz, and the local models. agent.py is left untouched as the fallback.

Run:  python agent_v2.py dev
Two backends, chosen in .env:
  VOICE_BACKEND=local    (default) Whisper + Ollama/cloud + Kokoro, all on this PC
  VOICE_BACKEND=hosted   LiveKit Inference does the speech-to-text, the LLM and the text-to-speech
                         (uses your LiveKit credits). The VAD stays Silero, which runs here for free.
    HOSTED_STT=deepgram/nova-3   HOSTED_LLM=openai/gpt-4.1-mini   HOSTED_TTS=cartesia/sonic-3
    HOSTED_TTS_VOICE=            (optional: a voice id from LiveKit's voice list)
VOICE_LANGUAGE=sq   Albanian: she listens and answers in Albanian. This always uses the hosted backend
                    (Kokoro has no Albanian voice). Spoken screen commands and the voice quiz are English-only for now.
VOICE_LANGUAGE=auto  She detects the language of every turn (English, Albanian, ...) and answers in the same one.
                    Always hosted. A small local Whisper only identifies the language; the audio then goes to the
                    LiveKit STT model for that language. VOICE_LANGUAGES=en,sq picks the languages (default en,sq),
                    LANGID_MODEL=base is the local Whisper size (tiny/base/small). Screen commands and the quiz
                    work while she is in English.
Needs: pip install -U "livekit-agents[silero]" livekit-plugins-openai   (tested with livekit-agents 1.9.0)
It reads the same .env as agent.py. agent.py's helpers are imported, so keep both files together.
"""
import asyncio
import json
import logging
import os
import re
import socket
import unicodedata
import time

import httpx
import numpy as np
from livekit import agents, rtc
from livekit.agents import Agent, AgentSession, JobContext, WorkerOptions, cli, inference, llm, stt, tts
from livekit.agents.llm import StopResponse
from livekit.agents.voice import room_io
from livekit.plugins import openai, silero
from openai import AsyncOpenAI

from agent import (  # constants and small helpers shared with the old agent
    CLOUD_API_KEY, CLOUD_BASE_URL, CLOUD_MAX_TOKENS, CLOUD_MODEL, HERE, JUNK, KOKORO_MODEL,
    KOKORO_SPEED, KOKORO_VOICE, KOKORO_VOICES, MAX_SPEED, MIN_SPEED, OLLAMA_MODEL, OLLAMA_URL,
    SYSTEM_PROMPT, TTS_RATE, USE_CLOUD, WHISPER_MODEL, frames_to_16k_mono, is_stop_phrase,
    split_chunk, tutor_ask,
)
from voice_commands import Commands, is_quiz_request
from voice_quiz import Quiz

log = logging.getLogger("resonant-agent-v2")

MAX_HISTORY_ITEMS = 24
MIN_UTTERANCE_S = 0.5
_VL = os.getenv("VOICE_LANGUAGE", "en").strip().lower()
AUTO = _VL in ("auto", "multi", "detect")  # detect the language every turn
ALBANIAN = _VL in ("sq", "al", "albanian", "shqip")  # fixed Albanian
LANG = "sq" if ALBANIAN else "en"
LANGS = [x.strip().lower() for x in os.getenv("VOICE_LANGUAGES", "en,sq").replace(";", ",").split(",") if x.strip()]
LANGID_MODEL = os.getenv("LANGID_MODEL", "base")
LATE_FINAL_S = 0.8  # after the first final transcript, wait this long for more, then stop waiting
LANG_SWITCH_CONF = 0.7  # to leave the current language the detector must be this sure (share among LANGS)
LANG_NAMES = {"en": "English", "sq": "Albanian", "de": "German", "fr": "French", "it": "Italian", "es": "Spanish",
              "tr": "Turkish", "el": "Greek", "pt": "Portuguese", "nl": "Dutch", "ru": "Russian"}
HOSTED = AUTO or ALBANIAN or os.getenv("VOICE_BACKEND", "local").strip().lower() == "hosted"
# Albanian: Cartesia Ink Whisper and Inworld TTS 2 are the LiveKit Inference models that list it.
HOSTED_STT = os.getenv("HOSTED_STT") or ("cartesia/ink-whisper" if ALBANIAN else "deepgram/nova-3")
# Auto mode: one STT model per language. Albanian is only offered by Cartesia Ink Whisper (no auto-detect there).
STT_BY_LANG = {"sq": "cartesia/ink-whisper"}
HOSTED_LLM = os.getenv("HOSTED_LLM") or "openai/gpt-4.1-mini"
HOSTED_TTS = os.getenv("HOSTED_TTS") or ("inworld/inworld-tts-2-flash" if ALBANIAN or AUTO else "cartesia/sonic-3")
HOSTED_TTS_VOICE = (os.getenv("HOSTED_TTS_VOICE") or ("Ashley" if ALBANIAN or AUTO else "")).strip()

ALBANIAN_NOTE = (
    " The student speaks Albanian. Always answer in Albanian (shqip), in simple, natural spoken Albanian, "
    "even if the question or their material is in another language, unless they ask for another language."
    " If what the student said makes no sense, or looks like a misheard transcript, do not guess what they meant and do not answer a different question. "
    "Say in Albanian that you did not hear well and ask them to say it again slowly. "
    "Never ask whether something is bothering them unless they say so."
)
AUTO_NOTE = (
    " The student may speak any of these languages: " + ", ".join(LANG_NAMES.get(x, x) for x in LANGS) + ". "
    "Always answer in the language of their latest message, in simple, natural spoken language, "
    "unless they ask for another language."
)
# Spoken stop / continue / repeat in Albanian, compared without accents (the transcript may drop the ë and ç).
SQ_STOP = {"ndalo", "ndalu", "ndaloje", "mjaft", "mjaft tani", "prit", "hesht", "heshtje", "mos fol", "harroje", "anulo", "stop"}
SQ_CONTINUE = {"vazhdo", "vazhdo te lutem", "vazhdo me tej", "po vazhdo", "ec me tej", "me tej", "continue", "go on", "keep going"}
SQ_REPEAT = {"perserite", "perserite te lutem", "thuaje perseri", "thuaje edhe nje here", "edhe nje here", "perseri", "nje here tjeter",
              "repeat", "repeat it", "repeat that", "say it again", "again",
              "per sarita", "per serita"}  # the last two: how the recognizer often hears "perserite"


def fold(text: str) -> str:
    """Lower case, no accents, no punctuation: 'Përsërite, të lutem!' -> 'perserite te lutem'."""
    t = unicodedata.normalize("NFKD", text.lower())
    t = "".join(c for c in t if not unicodedata.combining(c))
    return " ".join(re.sub(r"[^a-z ]", " ", t).split())


# Short Albanian words that settle the language of a very short utterance (folded, no accents).
SQ_SHORT = {"po", "jo", "mire", "mir", "ndalo", "vazhdo", "pse", "kush", "ku", "kur", "cfare", "tung", "shume",
            "faleminderit", "pershendetje", "dakord", "aspak", "ndoshta", "fal", "nuk", "e di", "nuk e di"}
# Common words, folded (no accents). Words that mean something in both languages are left out.
EN_LEX = set("""the an and or but is are was were be been am you he she it we they my your his her our their this that
these those what who why how when where which can could will would should does did have has had not yes of on at for
from with about as by if so then than there here hello hi hey thanks thank please okay sure tell explain teach show
give let know want need like think say speak talk learn help more again very good great really just also because
something nothing everything today tomorrow yesterday now""".split())
SQ_LEX = set("""une ti ai ajo ju ata ato jam je eshte jemi jeni jane kam ke ka kemi keni kane nuk jo po dhe ose por qe per
nga ndaj nje dua mund duhet fol fola folim thuaj thuaje shpjego mesoj meso mesim mesoni tregoje trego ndihme ndihmo
pershendetje tungjatjeta tung mire shume faleminderit lutem okej dakord cfare pse kush ku kur sa cili cila diell
diellin diellit toke toka tokes biologji biologjine kimi fizike matematike ndalo vazhdo perserite pak shume gjithcka
asgje sot neser dje tani""".split())


def lang_score(text: str, lang: str) -> float:
    """0..1: how much of the text is made of that language's common words (+ ë/ç for Albanian)."""
    words = fold(text).split()
    if not words:
        return 0.0
    lex = SQ_LEX if lang == "sq" else EN_LEX
    score = sum(w in lex for w in words) / len(words)
    if lang == "sq" and ("ë" in text.lower() or "ç" in text.lower()):
        score += 0.3
    return min(1.0, score)


def guess_text_lang(text: str, current: str) -> str:
    """Language of a typed message or of the reply the model writes. Unclear -> stay on the current one."""
    if "sq" not in LANGS or "en" not in LANGS:
        return current
    sq, en = lang_score(text, "sq"), lang_score(text, "en")
    if sq - en >= 0.2:
        return "sq"
    if en - sq >= 0.2:
        return "en"
    return current


def decide_language(cur: str, en_text: str, sq_text: str, lid_best: str, lid_share: float, dur: float) -> str:
    """The spoken language, from the two transcripts (one per language) and the weak local detector."""
    if not en_text and not sq_text:
        return cur
    if sq_text and (set(fold(sq_text).split()) <= SQ_SHORT or fold(sq_text) in SQ_SHORT):
        return "sq"  # "jo", "po" ... the English model hears these as "your", "pour"
    s_sq, s_en = lang_score(sq_text, "sq"), lang_score(en_text, "en")
    if s_sq - s_en >= 0.2:
        return "sq"
    if s_en - s_sq >= 0.2:
        return "en"
    # unclear: the detector knows English well, Albanian poorly - trust it only for confident English
    if dur >= 2.0 and lid_best == "en" and lid_share >= 0.9:
        return "en"
    return cur


class LangState:
    """The language of the current turn. The STT (or the typed text) sets it; the voice follows."""

    def __init__(self, lang: str = "en") -> None:
        self.lang = lang
        self.on_change = None

    def set(self, lang: str) -> None:
        if lang and lang != self.lang:
            log.info("language: %s -> %s", self.lang, lang)
            self.lang = lang
            if self.on_change:
                self.on_change(lang)


def ask_for(text: str) -> str:
    """What the model is told for 'continue' / 'repeat' (in either language), else the text itself."""
    if ALBANIAN or AUTO:
        f = fold(text)
        if f in SQ_CONTINUE:
            return "Continue exactly from where you stopped. Do not repeat what you already said."
        if f in SQ_REPEAT:
            return "Say your last answer again, in simpler words."
    return tutor_ask(text)


# ---- the phone: state, captions and commands go out as participant attributes -----------------
class Phone:
    def __init__(self, local: rtc.LocalParticipant) -> None:
        self.local = local
        self._state = ""
        self._captions: list[dict] = []  # last few, published as one attribute
        self._cap_n = 0
        self._cmd_n = 0

    async def _set(self, attrs: dict) -> None:
        try:
            await self.local.set_attributes(attrs)
        except Exception as e:
            log.debug("could not publish %s: %s", list(attrs), e)

    async def set_state(self, state: str) -> None:
        """listening / thinking / speaking. Drives the dots and the tap-to-interrupt rule."""
        if state != self._state:
            self._state = state
            await self._set({"state": state})

    async def caption(self, role: str, text: str = "") -> None:
        """role: "user", "assistant" (one spoken sentence) or "done" (the exchange is finished)."""
        self._cap_n = max(self._cap_n + 1, int(time.time() * 1000))
        self._captions = (self._captions + [{"n": self._cap_n, "role": role, "text": text[:300]}])[-4:]
        await self._set({"captions": json.dumps(self._captions)})

    async def send_command(self, cmd: dict) -> None:
        self._cmd_n = max(self._cmd_n + 1, int(time.time() * 1000))
        await self._set({"cmd": json.dumps({**cmd, "n": self._cmd_n})})


# ---- what the phone's Settings can change ------------------------------------------------------
class Settings:
    def __init__(self, kokoro) -> None:
        self.kokoro = kokoro
        self.voice = KOKORO_VOICE
        self.speed = KOKORO_SPEED
        self.hold_mode = False

    def apply(self, voice=None, speed=None, mode=None) -> bool:
        """Returns True when the mic mode changed. Bad values are ignored, not fatal."""
        mode_changed = False
        if mode in ("hold", "open") and (mode == "hold") != self.hold_mode:
            self.hold_mode = mode == "hold"
            mode_changed = True
            log.info("mic mode: %s", "hold to talk" if self.hold_mode else "always open")
        if voice and self.kokoro and voice != self.voice:  # the phone's voice names are Kokoro's
            if voice in self.kokoro.get_voices():
                self.voice = voice
                log.info("voice set to %s", voice)
            else:
                log.warning("phone asked for unknown voice %r", voice)
        if speed is not None:
            try:
                value = min(MAX_SPEED, max(MIN_SPEED, float(speed)))
            except (TypeError, ValueError):
                log.warning("phone sent a bad speed %r", speed)
                return mode_changed
            if value != self.speed:
                self.speed = value
                log.info("speed set to %.2f", value)
        return mode_changed


# ---- speech to text: faster-whisper, behind LiveKit's STT interface ----------------------------
class WhisperSTT(stt.STT):
    def __init__(self, whisper, short_ok=lambda: False) -> None:
        super().__init__(capabilities=stt.STTCapabilities(streaming=False, interim_results=False))
        self.whisper = whisper
        self.short_ok = short_ok  # during a quiz a one-letter answer ("B") is short

    @property
    def model(self) -> str:
        return WHISPER_MODEL

    @property
    def provider(self) -> str:
        return "faster-whisper"

    def _transcribe(self, audio: np.ndarray) -> str:
        segments, _ = self.whisper.transcribe(
            audio, language="en", beam_size=1, temperature=0.0,
            condition_on_previous_text=False, no_speech_threshold=0.6,
            without_timestamps=True, vad_filter=False,
        )
        return " ".join(s.text.strip() for s in segments).strip()

    async def _recognize_impl(self, buffer, *, language=agents.NOT_GIVEN, conn_options):
        frames = list(buffer) if isinstance(buffer, list) else [buffer]
        audio = frames_to_16k_mono(frames)
        text = ""
        if len(audio) / 16000 >= (0.25 if self.short_ok() else MIN_UTTERANCE_S):
            t0 = time.time()
            text = await asyncio.to_thread(self._transcribe, audio)
            log.info("USER (%.1fs to transcribe): %s", time.time() - t0, text)
        return stt.SpeechEvent(
            type=stt.SpeechEventType.FINAL_TRANSCRIPT,
            alternatives=[stt.SpeechData(language="en", text=text)],
        )


# ---- speech to text, auto language: Whisper picks the language, LiveKit's model for it transcribes -
class AutoSTT(stt.STT):
    def __init__(self, langid, state: LangState, langs: list[str], short_ok=lambda: False) -> None:
        super().__init__(capabilities=stt.STTCapabilities(streaming=False, interim_results=False))
        self.langid, self.state, self.langs, self.short_ok = langid, state, langs, short_ok
        self.engines: dict[str, stt.STT] = {}

    @property
    def model(self) -> str:
        return "auto-language"

    @property
    def provider(self) -> str:
        return "livekit-inference"

    def _engine(self, lang: str) -> stt.STT:
        if lang not in self.engines:
            model = os.getenv(f"HOSTED_STT_{lang.upper()}") or STT_BY_LANG.get(lang) or HOSTED_STT
            self.engines[lang] = inference.STT(model, language=lang)
        return self.engines[lang]

    def _lid(self, audio: np.ndarray) -> tuple[str, float]:
        """(language, share) among self.langs from the local Whisper. Weak for Albanian and for short audio."""
        try:
            _, _, probs = self.langid.detect_language(audio, language_detection_segments=1)
        except Exception as e:
            log.warning("language detection failed: %s", e)
            return self.state.lang, 0.0
        p = {c: v for c, v in probs if c in self.langs}
        total = sum(p.values())
        if not p or total <= 0:
            return self.state.lang, 0.0
        best = max(p, key=p.get)
        log.info("language scores: %s", {c: round(v / total, 2) for c, v in sorted(p.items(), key=lambda kv: -kv[1])})
        return best, p[best] / total

    def _detect(self, audio: np.ndarray) -> str:
        """The language among self.langs; stays on the current one unless the detector is clearly sure."""
        best, share = self._lid(audio)
        if best != self.state.lang and share < LANG_SWITCH_CONF:
            return self.state.lang
        return best

    async def _transcribe(self, engine: stt.STT, frames) -> str:
        """Send the audio, take the final transcript as soon as it arrives (not when the connection closes)."""
        stream = engine.stream()
        parts: list[str] = []
        try:
            for f in frames:
                stream.push_frame(f)
            stream.flush()
            stream.end_input()
            it = stream.__aiter__()
            wait = 10.0
            while True:
                try:
                    ev = await asyncio.wait_for(it.__anext__(), timeout=wait)
                except StopAsyncIteration:
                    break
                except asyncio.TimeoutError:
                    if not parts:
                        log.warning("speech-to-text timed out")
                    break
                if ev.type == stt.SpeechEventType.FINAL_TRANSCRIPT and ev.alternatives:
                    t = ev.alternatives[0].text.strip()
                    if t:
                        parts.append(t)
                        wait = LATE_FINAL_S  # more finals may follow right behind; do not wait for the close
        finally:
            await stream.aclose()
        return " ".join(parts).strip()

    async def _recognize_impl(self, buffer, *, language=agents.NOT_GIVEN, conn_options):
        frames = list(buffer) if isinstance(buffer, list) else [buffer]
        audio = frames_to_16k_mono(frames)
        text, lang = "", self.state.lang
        dur = len(audio) / 16000
        if dur >= (0.25 if self.short_ok() else MIN_UTTERANCE_S):
            t0 = time.time()
            cur = self.state.lang
            if set(self.langs) == {"en", "sq"}:
                # Transcribe in BOTH languages at once and keep the one that reads as real words; the local
                # detector runs beside them and is only a tie-breaker.
                en_task = asyncio.create_task(self._transcribe(self._engine("en"), frames))
                sq_task = asyncio.create_task(self._transcribe(self._engine("sq"), frames))
                best, share = await asyncio.to_thread(self._lid, audio)
                res = await asyncio.gather(en_task, sq_task, return_exceptions=True)
                if all(isinstance(r, Exception) for r in res):
                    raise res[0]
                en_text, sq_text = ("" if isinstance(r, Exception) else r for r in res)
                lang = decide_language(cur, en_text, sq_text, best, share, dur)
                text = sq_text if lang == "sq" else en_text
                log.info("heard en=%r sq=%r", en_text, sq_text)
            else:
                spec = asyncio.create_task(self._transcribe(self._engine(cur), frames))
                lang = await asyncio.to_thread(self._detect, audio)
                if lang == cur:
                    text = await spec
                else:
                    spec.cancel()
                    text = await self._transcribe(self._engine(lang), frames)
            self.state.set(lang)
            log.info("USER [%s] (%.1fs total): %s", lang, time.time() - t0, text)
        return stt.SpeechEvent(
            type=stt.SpeechEventType.FINAL_TRANSCRIPT,
            alternatives=[stt.SpeechData(language=lang, text=text)],
        )


# ---- text to speech: Kokoro, streamed so the first audio starts sooner ---------------------------
class KokoroTTS(tts.TTS):
    def __init__(self, kokoro, settings: Settings) -> None:
        super().__init__(capabilities=tts.TTSCapabilities(streaming=False), sample_rate=TTS_RATE, num_channels=1)
        self.kokoro = kokoro
        self.settings = settings

    @property
    def model(self) -> str:
        return "kokoro"

    @property
    def provider(self) -> str:
        return "kokoro-onnx"

    def synthesize(self, text: str, *, conn_options=agents.DEFAULT_API_CONNECT_OPTIONS) -> tts.ChunkedStream:
        return _KokoroStream(tts=self, input_text=text, conn_options=conn_options)


class _KokoroStream(tts.ChunkedStream):
    async def _run(self, output_emitter: tts.AudioEmitter) -> None:
        s = self._tts.settings
        output_emitter.initialize(
            request_id=agents.utils.shortuuid(), sample_rate=TTS_RATE, num_channels=1, mime_type="audio/pcm"
        )
        lang = "en-gb" if s.voice.startswith("b") else "en-us"
        async for samples, sr in self._tts.kokoro.create_stream(
            self._input_text, voice=s.voice, speed=s.speed, lang=lang
        ):
            if sr != TTS_RATE:
                raise RuntimeError(f"unexpected Kokoro sample rate {sr}")
            output_emitter.push((np.clip(samples, -1.0, 1.0) * 32767).astype(np.int16).tobytes())
        output_emitter.flush()


async def tap_sentences(text, on_sentence):
    """Pass the text through unchanged, calling on_sentence(sentence) as each full sentence arrives.
    Used for the live captions: one sentence at a time, as it goes to the voice."""
    buf, first = "", True
    async for chunk in text:
        buf += chunk
        while piece := split_chunk(buf, first):
            sentence, buf = piece
            first = False
            if sentence:
                await on_sentence(sentence)
        yield chunk
    if buf.strip():
        await on_sentence(buf.strip())


# ---- the tutor ---------------------------------------------------------------------------------
class Tutor(Agent):
    def __init__(self, phone: Phone, lang_state: LangState | None = None) -> None:
        super().__init__(instructions=SYSTEM_PROMPT + (ALBANIAN_NOTE if ALBANIAN else AUTO_NOTE if AUTO else ""))
        self.phone = phone
        self.lang_state = lang_state or LangState(LANG)
        self.commands = Commands()
        self.quiz = Quiz.load(HERE / "quizzes.json")
        if not self.quiz.sets:
            log.info("no quizzes.json found - run python export_quizzes.py to enable 'quiz me'")
        self.material = ("", "")  # (title, text) the student opened last in the app
        self.local_llm = AsyncOpenAI(base_url=OLLAMA_URL, api_key="ollama")  # the command router
        self.caption_by_tts = True  # False in text-only mode: then the whole reply is captioned at the end

    def set_material(self, raw: str | None) -> None:
        title = text = ""
        if raw:
            try:
                data = json.loads(raw)
                title = str(data.get("title", "")).strip()
                text = str(data.get("text", "")).strip()
            except (ValueError, AttributeError):
                log.warning("bad material from the phone")
                return
        if (title, text) != self.material:
            self.material = (title, text)
            log.info("material: %s", f"{title!r} ({len(text)} characters)" if text else "none")

    # -- voice commands and the quiz, before the model is asked --
    async def route_command(self, text: str) -> dict | None:
        if not self.commands.might_be_command(text):
            return None
        t0 = time.time()
        try:
            resp = await asyncio.wait_for(
                self.local_llm.chat.completions.create(
                    model=OLLAMA_MODEL, messages=self.commands.router_messages(text),
                    max_tokens=60, temperature=0, response_format={"type": "json_object"},
                ),
                timeout=8,
            )
            data = json.loads(resp.choices[0].message.content or "{}")
        except Exception as e:
            log.debug("command router failed: %s", e)
            return None
        log.info("ROUTER (%.1fs): %s", time.time() - t0, data)
        return self.commands.from_intent(data)

    async def route(self, text: str) -> bool:
        """True when this was a stop word, a screen command or a quiz turn (so the model is not asked)."""
        if is_stop_phrase(text) or ((ALBANIAN or AUTO) and fold(text) in SQ_STOP):
            return True  # talking over her already stopped her; "stop" itself needs no answer
        if is_quiz_request(text) and not self.quiz.in_progress():
            # "Test me" / "më testo": the phone makes a swipe quiz. Checked before the language gate
            # below, so it works in Albanian and auto modes too. The phone buzzes when it is ready.
            albanian = ALBANIAN or (AUTO and self.lang_state.lang != "en")
            self.session.say(
                "Po e përgatis kuizin. Telefoni do të dridhet kur të jetë gati." if albanian
                else "Making your quiz. Your phone will buzz when it is ready.",
                add_to_chat_ctx=False,
            )
            command = {"do": "quiz", "to": "generate", "id": text.strip()[:200]}
            log.info("COMMAND: %s", command)
            await self.phone.send_command(command)
            return True
        if ALBANIAN or (AUTO and self.lang_state.lang != "en"):
            return False  # screen commands and the quiz are English only for now
        command = None if self.quiz.in_progress() else self.commands.parse(text)
        if command is None:
            lines = self.quiz.respond(text)
            if lines is not None:
                log.info("QUIZ: %s", " ".join(lines))
                self.session.say(" ".join(lines), add_to_chat_ctx=False)
                return True
            if not self.quiz.in_progress():
                command = await self.route_command(text)
        if command is None:
            return False
        log.info("COMMAND: %s", command)
        if "say" in command:
            self.session.say(command["say"], add_to_chat_ctx=False)
        else:
            await self.phone.send_command(command)
        return True

    # -- hooks --
    async def on_user_turn_completed(self, turn_ctx: llm.ChatContext, new_message: llm.ChatMessage) -> None:
        text = (new_message.text_content or "").strip()
        if not text or text.lower().strip(" .,!?") in JUNK:
            log.info("(ignored: %r)", text)
            raise StopResponse()
        await self.phone.caption("user", text)
        if await self.route(text):
            raise StopResponse()

    async def llm_node(self, chat_ctx: llm.ChatContext, tools, model_settings):
        """What the model sees: a short history, 'continue'/'repeat' spelled out, and the student's
        material riding on the newest question (where a small model reads it best). None of this is
        stored in the history."""
        ctx = chat_ctx.copy()
        ctx.truncate(max_items=MAX_HISTORY_ITEMS)
        for i in range(len(ctx.items) - 1, -1, -1):
            item = ctx.items[i]
            if item.type == "message" and item.role == "user":
                text = ask_for(item.text_content or "")
                title, material = self.material
                if material:
                    text = (
                        f'The student opened their own material, "{title}". Here it is:\n{material}\n\n'
                        "Use it only when the question is about it; keep to what it says. If it does not cover "
                        "the question, say so in one short sentence, then help from what you know. "
                        "For small talk, ignore the material.\n\n"
                        f"The student says: {text}"
                    )
                ctx.items[i] = llm.ChatMessage(role="user", content=[text])
                break
        return Agent.default.llm_node(self, ctx, tools, model_settings)

    async def _voice_follows_reply(self, text):
        """Hold the first few words of the reply, set the voice's language from them, then replay everything.
        (The voice reads its language when its stream opens, so this has to happen before it does.)"""
        it = text.__aiter__()
        buf, done = "", False
        while len(buf) < 40 and not re.search(r"[.!?…]\s*$", buf):
            try:
                buf += await it.__anext__()
            except StopAsyncIteration:
                done = True
                break
        if buf.strip():
            self.lang_state.set(guess_text_lang(buf, self.lang_state.lang))

        async def replay():
            if buf:
                yield buf
            if not done:
                async for chunk in it:
                    yield chunk

        return replay()

    async def tts_node(self, text, model_settings):
        if AUTO:
            text = await self._voice_follows_reply(text)
        if self.caption_by_tts:
            text = tap_sentences(text, lambda s: self.phone.caption("assistant", s))
        return Agent.default.tts_node(self, text, model_settings)


# ---- wiring ------------------------------------------------------------------------------------
def prewarm(proc: agents.JobProcess) -> None:
    # The turn ends when the VAD hears silence AND the session's endpointing delay has passed, so the
    # VAD's own silence is shorter than agent.py's 0.8 s.
    proc.userdata["vad"] = silero.VAD.load(
        min_speech_duration=0.3, min_silence_duration=0.4, activation_threshold=0.6
    )
    proc.userdata["whisper"] = proc.userdata["kokoro"] = proc.userdata["langid"] = None
    if HOSTED:
        log.info("hosted backend: LiveKit Inference does the STT, the LLM and the TTS")
        if HOSTED_TTS.startswith("edge:"):
            import edge_voice  # noqa: F401  (about 2 s to import: do it here, not in the first session)
        if AUTO:  # a small local Whisper that only identifies the language of each turn
            from faster_whisper import WhisperModel

            t0 = time.time()
            proc.userdata["langid"] = WhisperModel(LANGID_MODEL, device="cpu", compute_type="int8")
            log.info("language detector '%s' loaded in %.1fs", LANGID_MODEL, time.time() - t0)
        return
    from faster_whisper import WhisperModel

    t0 = time.time()
    proc.userdata["whisper"] = WhisperModel(WHISPER_MODEL, device="cpu", compute_type="int8")
    log.info("whisper '%s' loaded in %.1fs", WHISPER_MODEL, time.time() - t0)

    if KOKORO_MODEL.exists() and KOKORO_VOICES.exists():
        from kokoro_onnx import Kokoro

        t0 = time.time()
        proc.userdata["kokoro"] = Kokoro(str(KOKORO_MODEL), str(KOKORO_VOICES))
        log.info("kokoro loaded in %.1fs (voice %s)", time.time() - t0, KOKORO_VOICE)
        try:  # the first synthesis is slow; do it here, before any phone joins
            proc.userdata["kokoro"].create("Hello.", voice=KOKORO_VOICE, speed=1.0, lang="en-us")
        except Exception as e:
            log.warning("kokoro warm-up failed: %s", e)
    else:
        log.warning("Kokoro files not found (%s, %s) - running TEXT ONLY", KOKORO_MODEL, KOKORO_VOICES)


def build_llm() -> llm.LLM:
    if HOSTED:
        return inference.LLM(model=HOSTED_LLM)
    local = openai.LLM.with_ollama(model=OLLAMA_MODEL, base_url=OLLAMA_URL)
    if not USE_CLOUD:
        return local
    cloud = openai.LLM(
        model=CLOUD_MODEL, api_key=CLOUD_API_KEY, base_url=CLOUD_BASE_URL,
        timeout=httpx.Timeout(20.0), max_retries=0, reasoning_effort="low",
        max_completion_tokens=CLOUD_MAX_TOKENS,
    )
    log.info("answers come from the cloud model '%s'; Ollama is the fallback and the command router", CLOUD_MODEL)
    return llm.FallbackAdapter([cloud, local], attempt_timeout=15.0)  # cloud down -> Ollama answers this turn


async def entrypoint(ctx: JobContext) -> None:
    await ctx.connect(auto_subscribe=agents.AutoSubscribe.AUDIO_ONLY)
    log.info("joined room %s", ctx.room.name)
    if AUTO:
        log.info("auto language %s: TTS %s (%s), LLM %s", LANGS, HOSTED_TTS, HOSTED_TTS_VOICE, HOSTED_LLM)
    if ALBANIAN:
        log.info("Albanian: STT %s, TTS %s (%s), LLM %s", HOSTED_STT, HOSTED_TTS, HOSTED_TTS_VOICE, HOSTED_LLM)
    me = ctx.room.local_participant
    kokoro = ctx.proc.userdata["kokoro"]

    phone = Phone(me)
    settings = Settings(kokoro)
    lang_state = LangState(LANGS[0] if AUTO and LANGS else LANG)
    tutor = Tutor(phone, lang_state)
    tutor.caption_by_tts = kokoro is not None  # (hosted mode sets it below)
    if HOSTED:
        hosted_speed = {"last": 1.0}
        if AUTO:
            speech_in = AutoSTT(ctx.proc.userdata["langid"], lang_state, LANGS, short_ok=tutor.quiz.in_progress)
        else:
            speech_in = inference.STT(HOSTED_STT, language=LANG)
        if HOSTED_TTS.startswith("edge:") and not AUTO:  # Microsoft's Albanian voices; the hosted voice is the safety net
            from edge_voice import EdgeTTS

            speech_out = EdgeTTS(HOSTED_TTS.split(":", 1)[1] or "sq-AL-AnilaNeural")
            speech_net = tts.FallbackAdapter(
                [speech_out, inference.TTS("inworld/inworld-tts-2-flash", language="sq", voice="Ashley")]
            )
        else:
            speech_out = inference.TTS(
                HOSTED_TTS, language=lang_state.lang,
                **({"voice": HOSTED_TTS_VOICE} if HOSTED_TTS_VOICE else {}),
            )
            speech_net = speech_out
        tutor.caption_by_tts = True
        if AUTO:  # the voice follows the language of the turn
            lang_state.on_change = lambda lang: speech_out.update_options(language=lang)
    else:
        speech_in = WhisperSTT(ctx.proc.userdata["whisper"], short_ok=tutor.quiz.in_progress)
        speech_out = speech_net = KokoroTTS(kokoro, settings) if kokoro else None
    session = AgentSession(
        vad=ctx.proc.userdata["vad"],
        stt=speech_in,
        llm=build_llm(),
        tts=speech_net,
        turn_detection="vad",
        preemptive_generation=False,  # do not start answering before the turn is confirmed
        min_endpointing_delay=0.5,
        max_endpointing_delay=3.0,
        min_interruption_duration=0.5,  # a cough does not cut her off
    )

    @session.on("agent_state_changed")
    def on_agent_state(ev) -> None:
        state = "listening" if ev.new_state in ("idle", "listening", "initializing") else ev.new_state
        asyncio.create_task(phone.set_state(state))
        if state == "listening" and ev.old_state in ("thinking", "speaking"):
            asyncio.create_task(phone.caption("done"))

    @session.on("conversation_item_added")
    def on_item(ev) -> None:  # text-only mode: caption the whole reply
        item = ev.item
        if not tutor.caption_by_tts and item.type == "message" and item.role == "assistant":
            log.info("RESONANT: %s", item.text_content)
            asyncio.create_task(phone.caption("assistant", item.text_content or ""))

    @session.on("close")
    def on_close(ev) -> None:
        log.info("session closed: %s", getattr(ev, "reason", ""))

    await session.start(
        tutor,
        room=ctx.room,
        room_options=room_io.RoomOptions(text_input=False, text_output=False),
        record=False,
    )
    await phone.set_state("listening")
    try:
        await me.set_attributes({"host": socket.gethostname()})
    except Exception as e:
        log.debug("could not publish host name: %s", e)

    # -- the phone talks to us through participant attributes and data packets --
    def apply_voice_settings(voice, speed, mode) -> None:
        if settings.apply(voice, speed, mode):
            session.update_options(turn_detection="manual" if settings.hold_mode else "vad")
        if HOSTED and settings.speed != hosted_speed["last"]:
            hosted_speed["last"] = settings.speed  # the hosted voice takes a narrower range than Kokoro
            speech_out.update_options(extra_kwargs={"speed": min(1.5, max(0.6, settings.speed))})

    def apply_phone_settings(p: rtc.Participant) -> None:
        if p.identity == me.identity:
            return
        a = p.attributes
        apply_voice_settings(a.get("voice"), a.get("speed"), a.get("mode"))
        tutor.commands.set_catalog(a.get("catalog"))
        tutor.set_material(a.get("material"))

    seen = {"ptt": 0, "text": 0}

    def ptt_signal(value: str) -> None:
        """Hold-to-talk: "start:N" / "end:N". N only goes up; the phone sends each marker on two routes."""
        kind, _, num = (value or "").partition(":")
        try:
            n = int(num)
        except ValueError:
            return
        if n <= seen["ptt"] or kind not in ("start", "end") or not settings.hold_mode:
            return
        seen["ptt"] = n
        if kind == "start":
            session.interrupt()
            session.clear_user_turn()
        else:
            asyncio.create_task(finish_held_turn())

    async def finish_held_turn() -> None:
        await asyncio.sleep(0.3)  # frames still in flight
        try:
            await session.commit_user_turn()
        except Exception as e:
            log.warning("could not end the held turn: %s", e)

    def text_signal(value: str) -> None:
        """Typed message from the phone: "N|text"."""
        num, _, text = (value or "").partition("|")
        try:
            n = int(num)
        except ValueError:
            return
        text = text.strip()
        if n <= seen["text"] or not text:
            return
        seen["text"] = n
        log.info("TYPED: %s", text)
        asyncio.create_task(answer_typed(text))

    async def answer_typed(text: str) -> None:
        await session.interrupt()  # typing barges in, like tapping
        await phone.caption("user", text)
        if AUTO:
            lang_state.set(guess_text_lang(text, lang_state.lang))
        if not await tutor.route(text):
            session.generate_reply(user_input=text)

    for existing in ctx.room.remote_participants.values():
        apply_phone_settings(existing)  # the phone may have joined before we did
        text_signal(existing.attributes.get("text", ""))

    @ctx.room.on("participant_connected")
    def on_participant_connected(p: rtc.RemoteParticipant) -> None:
        apply_phone_settings(p)

    @ctx.room.on("participant_attributes_changed")
    def on_attributes_changed(changed: dict, p: rtc.Participant) -> None:
        if p.identity == me.identity:
            return
        if {"voice", "speed", "mode", "catalog", "material"} & changed.keys():
            apply_phone_settings(p)
        if "ptt" in changed:
            ptt_signal(changed["ptt"])
        if "interrupt" in changed:  # the phone bumps it when the user taps while she thinks or speaks
            session.interrupt()
        if "text" in changed:
            text_signal(changed["text"])

    @ctx.room.on("data_received")
    def on_data_received(packet: rtc.DataPacket) -> None:
        if packet.topic == "interrupt":
            session.interrupt()
        elif packet.topic == "voice":
            try:
                d = json.loads(packet.data.decode("utf-8"))
                apply_voice_settings(d.get("voice"), d.get("speed"), d.get("mode"))
            except (ValueError, AttributeError) as e:
                log.warning("bad voice packet: %s", e)
        elif packet.topic == "material":
            tutor.set_material(packet.data.decode("utf-8", errors="ignore"))
        elif packet.topic == "text":
            text_signal(packet.data.decode("utf-8", errors="ignore"))
        elif packet.topic == "ptt":
            ptt_signal(packet.data.decode("utf-8", errors="ignore"))

    @ctx.room.on("participant_disconnected")
    def on_participant_disconnected(p: rtc.RemoteParticipant) -> None:
        log.info("%s left", p.identity)


if __name__ == "__main__":
    cli.run_app(
        WorkerOptions(
            entrypoint_fnc=entrypoint,
            prewarm_fnc=prewarm,
            initialize_process_timeout=120,
            num_idle_processes=1,  # keep one process with the models loaded, ready for the next phone
        )
    )
