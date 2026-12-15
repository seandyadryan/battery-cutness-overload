"""Build the Play Console evidence video from recorded Android emulator clips."""
from render import CAPTURE, STORE
from video import SCREEN_H, SCREEN_W, SCREEN_X, SCREEN_Y, card, ffmpeg


SCENES = (
    ("apply", ("Apply the", "companion"), ("Open a character and tap", "Apply to screen."), 0, 5),
    ("permit", ("Allow the", "top strip"), ("Enable Display over other apps", "in Android Settings and return."), 2, 13),
    ("home", ("Leave the", "app"), ("The strip stays visible while", "the app is in the background."), 3, 6),
    ("charging", ("Live battery", "updates"), ("A simulated charger connection", "updates the strip on the Home screen."), 1, 10),
    ("stop", ("Hide the", "strip"), ("Tap Hide strip to remove", "the overlay and stop the service."), 0, 5),
)


def main():
    output = STORE.parent / "release" / "foreground-service-demo.mp4"
    output.parent.mkdir(exist_ok=True)
    parts = []
    for index, (name, heading, subtitle, palette, duration) in enumerate(SCENES):
        clip = CAPTURE / f"fgs-{name}.webm"
        artwork = card(index + 20, heading, subtitle, palette, screen=True)
        segment = CAPTURE / f"fgs-edit-{index}.mp4"
        ffmpeg(
            "-loop", "1", "-framerate", 30, "-i", artwork, "-i", clip,
            "-filter_complex",
            f"[1:v]fps=30,crop=trunc(ih*9/40)*2:ih,scale={SCREEN_W}:{SCREEN_H},setsar=1[phone];"
            f"[0:v][phone]overlay={SCREEN_X}:{SCREEN_Y}[video]",
            "-map", "[video]", "-t", duration, "-an", "-c:v", "libx264",
            "-threads", 2, "-preset", "fast", "-crf", 19, "-pix_fmt", "yuv420p", segment,
        )
        parts.append(segment)
    sequence = CAPTURE / "fgs-sequence.txt"
    sequence.write_text("".join(f"file '{part.name}'\n" for part in parts), encoding="utf-8")
    ffmpeg("-f", "concat", "-safe", 0, "-i", sequence, "-c", "copy", "-movflags", "+faststart", output)


if __name__ == "__main__":
    main()
