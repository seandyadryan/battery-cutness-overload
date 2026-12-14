"""Capture app screens and short motion clips on a disposable Android emulator."""
import argparse
import re
import subprocess
import time
from pathlib import Path
from xml.etree import ElementTree
from PIL import Image, ImageChops


ROOT = Path(__file__).resolve().parents[2]
CAPTURE = ROOT / ".capture"
PACKAGE = "com.deploydulupulangnanti.batterycutness"


class Emulator:
    def __init__(self, adb, device):
        self.command = [adb, "-s", device]

    def adb(self, *args):
        return subprocess.check_output([*self.command, *args], timeout=90)

    def shell(self, *args):
        return self.adb("shell", *map(str, args))

    def launch(self):
        self.shell("am", "start", "-W", "-n", f"{PACKAGE}/.MainActivity")
        time.sleep(0.65)

    def configure(self, size, density):
        self.shell("wm", "size", size)
        self.shell("wm", "density", density)
        self.launch()
        time.sleep(0.8)

    def battery(self, charging, level=76):
        self.shell("dumpsys", "battery", "set", "ac", 1 if charging else 0)
        self.shell("dumpsys", "battery", "set", "status", 2 if charging else 3)
        self.shell("dumpsys", "battery", "set", "level", level)
        time.sleep(0.25)

    def nodes(self):
        self.shell("uiautomator", "dump", "/data/local/tmp/cuteness-window.xml")
        return list(ElementTree.fromstring(self.adb("exec-out", "cat", "/data/local/tmp/cuteness-window.xml")).iter("node"))

    def tap(self, label):
        for node in self.nodes():
            if label in (node.get("text"), node.get("content-desc")):
                left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
                self.tap_at((left + right) // 2, (top + bottom) // 2)
                return
        raise RuntimeError(f"Android UI does not show {label!r}")

    def tap_at(self, x, y):
        self.shell("input", "tap", x, y)
        time.sleep(0.75)

    def screenshot(self, label):
        dest = CAPTURE / f"{label}.png"
        device = CAPTURE / "emulator-frame.png"
        for _ in range(6):
            self.adb("emu", "screenrecord", "screenshot", device.as_posix())
            with Image.open(device) as screen:
                frame = screen.convert("RGB")
            content = ImageChops.difference(frame, Image.new("RGB", frame.size)).getbbox()
            if content:
                frame.crop(content).save(dest)
                break
            time.sleep(2)
        else:
            raise RuntimeError(f"The emulator rendered an empty frame for {label}")
        print(f"Captured {label}", flush=True)

    def record(self, title, duration):
        dest = CAPTURE / f"{title}.webm"
        response = self.adb("emu", "screenrecord", "start", "--size", "884x1104", "--bit-rate", "4M",
                            "--time-limit", str(duration), "--fps", "24", dest.as_posix())
        if b"KO:" in response:
            raise RuntimeError(response.decode(errors="replace"))
        time.sleep(duration + 1)
        if not dest.is_file() or dest.stat().st_size == 0:
            raise RuntimeError(f"No recording saved for {title}")
        print(f"Recorded {title}", flush=True)


def phone(device, record):
    device.configure("1080x2400", 420)
    device.battery(False)
    device.tap("Battery")
    device.tap("Live")
    device.screenshot("phone-idle")
    if record:
        device.record("idle", 6)
    device.battery(True, 82)
    device.screenshot("phone-power")
    if record:
        device.record("power", 7)
    device.tap("Collection")
    device.tap("All")
    device.screenshot("phone-collection")
    if record:
        device.record("collection", 6)
    device.tap("Peach Kitty")
    win = device.nodes()
    if any(node.get("content-desc") == "Add to favorites" for node in win):
        device.tap("Add to favorites")
    device.screenshot("phone-detail")
    if record:
        device.record("detail", 6)
    device.tap("Close companion")
    device.tap("Favorites")
    device.screenshot("phone-favorites")
    device.tap("All")
    device.tap("Battery")


def large(device):
    for label, size, density in (
        ("desktop", "1920x1080", 180),
        ("tablet-7", "1280x720", 190),
        ("tablet-10", "1920x1080", 240),
    ):
        device.configure(size, density)
        device.tap("Live")
        device.battery(True, 82)
        device.screenshot(f"{label}-power")
        device.battery(False)
        device.screenshot(f"{label}-idle")
        if label == "desktop":
            device.tap("Favorites")
            device.screenshot(f"{label}-favorites")
            device.tap("All")
        device.tap("Peach Kitty")
        device.screenshot(f"{label}-detail")
        device.tap("Close companion")


def fold(device):
    device.adb("emu", "unfold")
    for label, size, density in (
        ("fold-square", "1600x1600", 310),
        ("fold-wide", "1600x1200", 285),
    ):
        device.configure(size, density)
        device.battery(label == "fold-wide", 82)
        device.screenshot(label)
    device.shell("wm", "size", "reset")
    device.adb("emu", "fold")
    time.sleep(1)
    device.configure("1000x1600", 365)
    device.battery(False)
    device.screenshot("fold-outer")
    device.adb("emu", "unfold")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("group", choices=["phone", "large", "fold"])
    parser.add_argument("--adb", default="adb")
    parser.add_argument("--device", required=True)
    parser.add_argument("--record", action="store_true")
    args = parser.parse_args()
    CAPTURE.mkdir(exist_ok=True)
    device = Emulator(args.adb, args.device)
    device.shell("input", "keyevent", "82")
    try:
        if args.group == "phone":
            phone(device, args.record)
        elif args.group == "large":
            large(device)
        else:
            fold(device)
    finally:
        device.shell("dumpsys", "battery", "reset")
        device.shell("wm", "size", "reset")
        device.shell("wm", "density", "reset")


if __name__ == "__main__":
    main()
