"""Caption a real Android emulator recording for the Play Console declaration."""
import json
import os
import re

from capture import CAPTURE, ROOT
from video import ffmpeg


ASS_HEADER = """[Script Info]
ScriptType: v4.00+
PlayResX: 1080
PlayResY: 1920
WrapStyle: 2
ScaledBorderAndShadow: yes

[V4+ Styles]
Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, BackColour, Bold, Italic, Underline, StrikeOut, ScaleX, ScaleY, Spacing, Angle, BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding
Style: Title,Arial,36,&H004D2B73,&H00000000,&H00000000,&H00000000,-1,0,0,0,100,100,1,0,1,0,0,8,52,52,25,1
Style: Caption,Arial,38,&H00312339,&H00000000,&H00000000,&H00000000,0,0,0,0,100,100,0,0,1,0,0,2,48,48,53,1

[Events]
Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
"""


def timestamp(seconds):
    centiseconds = round(seconds * 100)
    minutes, centiseconds = divmod(centiseconds, 6000)
    hours, minutes = divmod(minutes, 60)
    return f"{hours}:{minutes:02d}:{centiseconds // 100:02d}.{centiseconds % 100:02d}"


def dialogue(start, end, style, text):
    return f"Dialogue: 0,{timestamp(start)},{timestamp(end)},{style},,0,0,0,,{text}\n"


def main():
    os.chdir(ROOT)
    scenes = json.loads((CAPTURE / "accessibility-demo-scenes.json").read_text(encoding="utf-8"))
    duration = sum(scene["end"] - scene["start"] for scene in scenes)
    subtitles = CAPTURE / "accessibility-demo.ass"
    parts = [ASS_HEADER, dialogue(0, duration, "Title", "BATTERY CUTENESS OVERLOAD  ·  ACCESSIBILITY")]
    inputs = []
    filters = []
    elapsed = 0
    for index, scene in enumerate(scenes):
        length = scene["end"] - scene["start"]
        inputs += ["-ss", scene["start"], "-t", length, "-i", CAPTURE / scene["file"]]
        filters.append(
            f"[{index}:v]fps=24:start_time=0,tpad=stop_mode=clone:stop_duration={length},"
            f"trim=end_frame={round(length * 24)},setpts=N/(24*TB),"
            "scale=720:1600:force_original_aspect_ratio=decrease,setsar=1,"
            f"pad=720:1600:(ow-iw)/2:(oh-ih)/2,format=yuv420p[clip{index}]"
        )
        parts.append(dialogue(elapsed, elapsed + length, "Caption", scene["caption"].replace("\n", r"\N")))
        elapsed += length
    concat_inputs = "".join(f"[clip{index}]" for index in range(len(scenes)))
    filters.append(
        f"{concat_inputs}concat=n={len(scenes)}:v=1:a=0,"
        "pad=1080:1920:(ow-iw)/2:96:color=0xfff3f8,ass=.capture/accessibility-demo.ass[demo]"
    )
    subtitles.write_text("".join(parts), encoding="utf-8")
    gradle = (ROOT / "app" / "build.gradle.kts").read_text(encoding="utf-8")
    version = re.search(r'versionName\s*=\s*"([\d.]+)"', gradle).group(1)
    output = ROOT / "release" / f"accessibility-declaration-demo-{version}.mp4"
    output.parent.mkdir(exist_ok=True)
    ffmpeg(
        *inputs, "-filter_complex_threads", "2", "-filter_complex", ";".join(filters), "-map", "[demo]",
        "-t", round(duration, 2), "-an", "-c:v", "libx264", "-threads", "2", "-preset", "veryfast",
        "-crf", "19", "-pix_fmt", "yuv420p", "-movflags", "+faststart", output,
    )


if __name__ == "__main__":
    main()
