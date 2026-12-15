"""Edit emulator recordings into a landscape Play Store trailer."""
import math
import subprocess
import wave
from array import array
from pathlib import Path

import imageio_ffmpeg
from PIL import ImageDraw

from render import CAPTURE, STORE, FRAME, MUTED, brand, bunny, paper, sparkle, text


FFMPEG = imageio_ffmpeg.get_ffmpeg_exe()
W, H = 1920, 1080
SCREEN_W, SCREEN_H = 416, 924
SCREEN_X, SCREEN_Y = 1150, 78


def ffmpeg(*arguments):
    subprocess.run([FFMPEG, "-hide_banner", "-loglevel", "error", "-y", *map(str, arguments)], check=True)


def card(index, heading, subtitle, variation, screen):
    img, draw, light, trim = paper((W, H), variation)
    if screen:
        draw.ellipse((963, 98, 1757, 989), fill=light)
        draw.rounded_rectangle((SCREEN_X - 19, SCREEN_Y - 19, SCREEN_X + SCREEN_W + 19, SCREEN_Y + SCREEN_H + 19),
                               radius=32, fill=FRAME, outline="#967083", width=3)
        sparkle(draw, 1010, 296, 38, trim)
        sparkle(draw, 1695, 739, 42, trim)
        brand(draw, 145, 237, 1.4)
        for row, line in enumerate(heading):
            text(draw, (137, 330 + row * 115), line, 104, "serif")
        for row, line in enumerate(subtitle):
            text(draw, (145, 616 + row * 55), line, 41, fill=MUTED)
    else:
        draw.ellipse((1171, 211, 1737, 872), fill=light)
        bunny(draw, (1157, 247), 5.4)
        sparkle(draw, 1111, 282, 45, trim)
        sparkle(draw, 1731, 766, 41, trim)
        for row, line in enumerate(heading):
            text(draw, (138, 284 + row * 125), line, 111, "serif" if row == 0 else "italic")
        for row, line in enumerate(subtitle):
            text(draw, (145, 674 + row * 56), line, 43, fill=MUTED)
    dest = CAPTURE / f"video-card-{index}.png"
    img.save(dest)
    return dest


def soundtrack(out, duration):
    """Soft original plucked tones under the UI captures."""
    rate = 44100
    signal = array("f", [0.0]) * int(duration * rate)
    bars = ((60, 64, 67, 71), (57, 60, 64, 67), (53, 57, 60, 64), (55, 59, 62, 67))
    beat = .58
    for index in range(math.ceil(duration / beat)):
        chord = bars[(index // 4) % len(bars)]
        note = chord[(0, 2, 1, 3, 2, 1, 3, 1)[index % 8]] + (12 if index % 4 else 0)
        start = int(index * beat * rate)
        for n in range(min(int(1.42 * rate), len(signal) - start)):
            t = n / rate
            frequency = 440 * 2 ** ((note - 69) / 12)
            envelope = min(1.0, t / .012) * math.exp(-4.2 * t) * min(1.0, (1.42 - t) / .16)
            signal[start + n] += .115 * envelope * (math.sin(2 * math.pi * frequency * t)
                                                     + .27 * math.sin(2 * math.pi * frequency * 2 * t))
    samples = array("h", (int(value * 32767 * min(1.0, (duration - i / rate) / 1.6, (i / rate) / .2))
                          for i, value in enumerate(signal)))
    with wave.open(str(out), "wb") as sound:
        sound.setparams((1, 2, rate, 0, "NONE", "not compressed"))
        sound.writeframes(samples.tobytes())


def main():
    scenes = [
        (None, ("Battery Cuteness", "Overload"), ("30 animated battery companions",), 0, 2.45),
        ("idle", ("Unplugged", "and unhurried"), ("A softer loop beside your", "live battery readout."), 0, 4.9),
        ("power", ("Plug in.", "Watch it hop."), ("Perkier poses and floating hearts", "when power connects."), 1, 5.7),
        ("collection", ("A collection", "of 30 friends"), ("Pick a companion for your", "everyday battery checks."), 2, 4.6),
        ("detail", ("Try either", "charging mood"), ("Preview both looks and save", "your favorite companions."), 3, 4.65),
        (None, ("Battery Cuteness", "Overload"), ("Find your favorite companion.",), 4, 2.9),
    ]
    if (CAPTURE / "overlay.webm").is_file():
        scenes.insert(-1, ("overlay", ("On your", "everyday screen"),
                          ("Keep your companion and battery", "level in view above other apps."), 0, 5.4))
    parts = []
    for i, (clip, heading, subtitle, palette, duration) in enumerate(scenes):
        artwork = card(i, heading, subtitle, palette, clip is not None)
        args = ["-loop", "1", "-framerate", "30", "-i", artwork]
        fade = f"fade=t=in:st=0:d=0.22,fade=t=out:st={duration - .22}:d=0.22"
        if clip:
            motion = CAPTURE / f"{clip}.webm"
            args += ["-i", motion, "-filter_complex",
                     f"[1:v]fps=30,crop=trunc(ih*9/40)*2:ih,scale={SCREEN_W}:{SCREEN_H},setsar=1[app];"
                     f"[0:v][app]overlay={SCREEN_X}:{SCREEN_Y},{fade}[edit]", "-map", "[edit]"]
        else:
            args += ["-vf", fade]
        out = CAPTURE / f"video-segment-{i}.mp4"
        ffmpeg(*args, "-t", duration, "-an", "-c:v", "libx264", "-threads", "2", "-preset", "fast",
               "-crf", "19", "-pix_fmt", "yuv420p", out)
        parts.append(out)
    playlist = CAPTURE / "video-concat.txt"
    playlist.write_text("".join(f"file '{part.name}'\n" for part in parts), encoding="utf-8")
    soundtrack_file = CAPTURE / "soundtrack.wav"
    soundtrack(soundtrack_file, sum(scene[-1] for scene in scenes))
    ffmpeg("-f", "concat", "-safe", "0", "-i", playlist, "-i", soundtrack_file, "-map", "0:v",
           "-map", "1:a", "-c:v", "copy", "-c:a", "aac", "-b:a", "160k", "-movflags", "+faststart",
           STORE / "preview.mp4")


if __name__ == "__main__":
    main()
