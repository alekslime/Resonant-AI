"""Albanian voice for the PC agent: Microsoft's neural voices (sq-AL-AnilaNeural, sq-AL-IlirNeural) through the
edge-tts package. Used by agent_v2.py when .env says  HOSTED_TTS=edge:sq-AL-AnilaNeural  (or ...IlirNeural).

edge-tts talks to the free service the Edge browser uses to read pages aloud. It needs no key, but it is not an
official API: Microsoft can change or block it, and it has no guarantee. agent_v2.py therefore puts the hosted voice
behind it as a fallback, so a failure sounds bad instead of silent. The text of each reply is sent to Microsoft.
"""
from __future__ import annotations

import edge_tts
from livekit import agents
from livekit.agents import tts

SAMPLE_RATE = 24000  # what the service sends (24 kHz mono MP3)


def rate_for(speed: float) -> str:
    """The phone's speed (1.0 = normal) as edge-tts wants it: '+0%', '-10%', '+25%'."""
    pct = round((min(1.5, max(0.6, speed)) - 1.0) * 100)
    return f"{pct:+d}%"


class EdgeTTS(tts.TTS):
    def __init__(self, voice: str = "sq-AL-AnilaNeural", speed: float = 1.0) -> None:
        super().__init__(capabilities=tts.TTSCapabilities(streaming=False), sample_rate=SAMPLE_RATE, num_channels=1)
        self.voice = voice
        self.rate = rate_for(speed)

    @property
    def model(self) -> str:
        return "edge-tts"

    @property
    def provider(self) -> str:
        return "microsoft-edge-tts"

    def update_options(self, *, speed: float | None = None, extra_kwargs: dict | None = None, **_ignored) -> None:
        """Same call agent_v2.py makes on the hosted voice when the student changes the speed on the phone."""
        if extra_kwargs and "speed" in extra_kwargs:
            speed = extra_kwargs["speed"]
        if speed is not None:
            self.rate = rate_for(speed)

    def synthesize(self, text: str, *, conn_options=agents.DEFAULT_API_CONNECT_OPTIONS) -> tts.ChunkedStream:
        return _EdgeStream(tts=self, input_text=text, conn_options=conn_options)


class _EdgeStream(tts.ChunkedStream):
    async def _run(self, output_emitter: tts.AudioEmitter) -> None:
        output_emitter.initialize(
            request_id=agents.utils.shortuuid(), sample_rate=SAMPLE_RATE, num_channels=1, mime_type="audio/mp3"
        )
        heard = False
        talk = edge_tts.Communicate(self._input_text, self._tts.voice, rate=self._tts.rate)
        async for chunk in talk.stream():
            if chunk["type"] == "audio":
                output_emitter.push(chunk["data"])
                heard = True
        if not heard:
            raise RuntimeError("edge-tts sent no audio")
        output_emitter.flush()
