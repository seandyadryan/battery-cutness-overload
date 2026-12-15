"""Render the English Play Store graphics from captured Android screens."""
import math
import os
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont


STORE = Path(__file__).resolve().parents[1]
CAPTURE = STORE.parent / ".capture"
FONT_DIR = Path(os.environ.get("STUDIO_FONTS", Path(os.environ.get("WINDIR", "C:/Windows")) / "Fonts"))
INK = "#392331"
MUTED = "#745262"
PINK = "#ea779f"
IVORY = "#fff8f2"
FRAME = "#3d2633"
PALETTES = [
    ("#f8dce6", "#fff7ef", "#cf779a"),
    ("#f0c1d5", "#ffe6eb", "#b96088"),
    ("#f3e3f4", "#fff1ef", "#bf87ae"),
    ("#fae4d7", "#fff3eb", "#cd8a90"),
    ("#f6d4da", "#fff6ee", "#c45781"),
]


def font(name, size):
    files = {"serif": "georgia.ttf", "italic": "georgiai.ttf", "sans": "segoeui.ttf", "bold": "seguisb.ttf"}
    return ImageFont.truetype(FONT_DIR / files[name], int(size))


def text(draw, xy, message, size, name="sans", fill=INK, anchor="la"):
    draw.text(xy, message, font=font(name, size), fill=fill, anchor=anchor)


def sparkle(draw, x, y, r, color):
    points = [(x, y - r), (x + r / 4, y - r / 4), (x + r, y), (x + r / 4, y + r / 4),
              (x, y + r), (x - r / 4, y + r / 4), (x - r, y), (x - r / 4, y - r / 4)]
    draw.polygon(points, fill=color)


def paper(size, variation):
    base, light, trim = PALETTES[variation]
    w, h = size
    img = Image.new("RGB", size, base)
    pen = ImageDraw.Draw(img)
    unit = min(w, h)
    margin = int(unit * .039)
    pen.rounded_rectangle((margin, margin, w - margin, h - margin), radius=int(unit * .052), outline=trim, width=max(1, unit // 570))
    for x in range(margin + 22, w - margin, max(17, unit // 35)):
        for y in range(margin + 23, h - margin, max(17, unit // 35)):
            pen.point((x, y), fill=trim)
    return img, pen, light, trim


def curve(draw, points, scale, origin, fill):
    x, y = origin
    polygon = []
    for p0, p1, p2, p3 in points:
        for i in range(25):
            t = i / 24
            inv = 1 - t
            px = inv ** 3 * p0[0] + 3 * inv ** 2 * t * p1[0] + 3 * inv * t ** 2 * p2[0] + t ** 3 * p3[0]
            py = inv ** 3 * p0[1] + 3 * inv ** 2 * t * p1[1] + 3 * inv * t ** 2 * p2[1] + t ** 3 * p3[1]
            polygon.append((x + px * scale, y + py * scale))
    draw.polygon(polygon, fill=fill)
    return polygon


def bunny(draw, origin, s):
    """The launcher's two-tone Mochi Bunny mark."""
    x, y = origin
    box = lambda *values: tuple((x, y)[i % 2] + value * s for i, value in enumerate(values))
    draw.ellipse(box(14, 14, 94, 94), fill="#ffe6e7")
    outline = curve(draw, [
        ((30, 43), (25, 37), (24, 23), (30, 20)), ((30, 20), (37, 17), (42, 31), (43, 36)),
        ((43, 36), (47, 35), (58, 35), (64, 36)), ((64, 36), (65, 29), (72, 18), (78, 21)),
        ((78, 21), (84, 25), (81, 39), (77, 44)), ((77, 44), (77, 56), (77, 65), (77, 73)),
        ((77, 73), (77, 80), (74, 82), (68, 82)), ((68, 82), (56, 82), (50, 82), (40, 82)),
        ((40, 82), (34, 82), (31, 79), (31, 73)), ((31, 73), (31, 63), (31, 51), (30, 43))
    ], s, origin, IVORY)
    curve(draw, [
        ((32, 53), (43, 44), (48, 47), (55, 49)), ((55, 49), (63, 53), (68, 51), (74, 49)),
        ((74, 49), (74, 61), (74, 66), (74, 73)), ((74, 73), (74, 77), (71, 79), (68, 79)),
        ((68, 79), (58, 79), (49, 79), (41, 79)), ((41, 79), (35, 79), (33, 77), (33, 73))
    ], s, origin, "#f591ad")
    draw.line(outline, fill="#56263b", width=round(3 * s), joint="curve")
    curve(draw, [((31, 39), (26, 30), (28, 21), (33, 25)),
                 ((33, 25), (36, 29), (38, 34), (39, 37))], s, origin, PINK)
    curve(draw, [((68, 37), (70, 29), (75, 23), (77, 26)),
                 ((77, 26), (79, 29), (76, 36), (74, 39))], s, origin, PINK)
    for eye in (45, 64):
        draw.ellipse(box(eye - 2.5, 57, eye + 2.5, 63), fill="#56263b")
    draw.arc(box(51, 60, 59, 70), 13, 165, fill="#56263b", width=max(1, round(1.65 * s)))
    sparkle(draw, x + 17 * s, y + 50 * s, 6.5 * s, IVORY)
    sparkle(draw, x + 90 * s, y + 61 * s, 6 * s, IVORY)


def fit(src, limit):
    ratio = min(limit[0] / src.width, limit[1] / src.height)
    return src.resize((int(src.width * ratio), int(src.height * ratio)), Image.Resampling.LANCZOS)


def mount(img, shot, center, limit, style="phone"):
    screen = fit(shot, limit)
    cx, cy = center
    w, h = screen.size
    left, top = int(cx - w / 2), int(cy - h / 2)
    radius = round(min(w, h) * (.114 if style == "phone" else .066))
    bezel = max(9, round(min(w, h) * .025))
    shell = (left - bezel, top - bezel, left + w + bezel, top + h + bezel)
    shadow = Image.new("RGBA", img.size)
    ImageDraw.Draw(shadow).rounded_rectangle((shell[0] + 4, shell[1] + 10, shell[2] + 4, shell[3] + 14),
                                            radius=radius + bezel, fill=(88, 41, 63, 100))
    shadow = shadow.filter(ImageFilter.GaussianBlur(18))
    img.paste(shadow, (0, 0), shadow)
    draw = ImageDraw.Draw(img)
    draw.rounded_rectangle(shell, radius=radius + bezel, fill=FRAME, outline="#94677a", width=3)
    mask = Image.new("L", screen.size)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, w - 1, h - 1), radius=radius, fill=255)
    img.paste(screen, (left, top), mask)
    if style in ("phone", "fold"):
        r = max(4, w // 104)
        x = int(cx)
        y = top + (w // 32 if style == "phone" else 13)
        draw.ellipse((x - r, y - r, x + r, y + r), fill="#281c26")
    if style == "desktop":
        draw.rounded_rectangle((cx - w * .038, shell[3], cx + w * .038, shell[3] + 33), radius=6, fill=FRAME)
        draw.rounded_rectangle((cx - w * .112, shell[3] + 26, cx + w * .112, shell[3] + 40), radius=7, fill=FRAME)


def brand(draw, x, y, scale=1, center=False):
    text(draw, (x, y), "Battery Cuteness Overload", 26 * scale, "bold", "#8e3455", "ma" if center else "la")


def artwork(path, name, heading, description, variation, size, style):
    screen = Image.open(CAPTURE / f"{name}.png").convert("RGB")
    img, pen, light, trim = paper(size, variation)
    w, h = size
    if style == "phone":
        brand(pen, w // 2, 94, 1.08, True)
        for index, line in enumerate(heading.split("\n")):
            text(pen, (w // 2, 154 + index * 93), line, 87, "serif", anchor="ma")
        text(pen, (w // 2, 359), description, 33, fill=MUTED, anchor="ma")
        pen.ellipse((w * .107, h * .346, w * .89, h * .834), fill=light)
        sparkle(pen, 162, 825, 35, trim)
        sparkle(pen, 930, 1180, 36, trim)
        sparkle(pen, 145, 1500, 23, trim)
        mount(img, screen, (w / 2, 1133), (650, 1375))
    elif style == "fold":
        brand(pen, w // 2, h * .075, .93 * w / 1200, True)
        headline = heading.replace("\n", " ")
        text(pen, (w // 2, h * .126), headline, min(w * .061, w * 1.66 / len(headline)), "serif", anchor="ma")
        text(pen, (w // 2, h * .218), description, w * .026, fill=MUTED, anchor="ma")
        pen.ellipse((w * .1, h * .29, w * .9, h * .91), fill=light)
        sparkle(pen, w * .12, h * .61, w * .024, trim)
        sparkle(pen, w * .88, h * .4, w * .023, trim)
        mount(img, screen, (w / 2, h * .606), (w * .77, h * .61), "fold")
    else:
        brand(pen, w * .073, h * .202, 1.15)
        for index, line in enumerate(heading.split("\n")):
            text(pen, (w * .073, h * (.275 + .091 * index)), line, 80, "serif")
        for index, line in enumerate(description.split("\n")):
            text(pen, (w * .075, h * (.516 + .045 * index)), line, 31, fill=MUTED)
        pen.ellipse((w * .42, h * .105, w * .93, h * .91), fill=light)
        sparkle(pen, w * .432, h * .25, 31, trim)
        sparkle(pen, w * .923, h * .72, 28, trim)
        mount(img, screen, (w * .674, h * .508), (w * .499, h * .69), style)
    path.parent.mkdir(exist_ok=True)
    img.save(path, optimize=True)


def identity_graphics():
    icon = Image.new("RGB", (1024, 1024), "#eb789c")
    bunny(ImageDraw.Draw(icon), (0, 0), 1024 / 108)
    icon.resize((512, 512), Image.Resampling.LANCZOS).convert("RGBA").save(STORE / "app-icon.png", optimize=True)
    feature, draw, light, trim = paper((1024, 500), 0)
    draw.ellipse((606, 46, 955, 457), fill=light)
    draw.ellipse((650, 76, 909, 430), outline=trim, width=1)
    sparkle(draw, 611, 140, 30, trim)
    sparkle(draw, 904, 329, 35, trim)
    bunny(draw, (635, 108), 2.56)
    text(draw, (78, 103), "Battery", 79, "serif")
    text(draw, (78, 190), "Cuteness", 79, "serif")
    text(draw, (80, 281), "Overload", 76, "italic", "#9d315a")
    text(draw, (85, 382), "30 animated battery companions", 25, "bold", MUTED)
    feature.save(STORE / "feature-graphic.png", optimize=True)


def graphics():
    identity_graphics()

    phone_scenes = [
        ("idle", "A sweeter look\nat your battery", "See your real battery level at a glance.", 0),
        ("power", "Little hops.\nBig charge.", "Connect to power to see a happier loop.", 1),
        ("collection", "Meet your\n30 companions", "Pick from critters, treats, and more.", 2),
        ("detail", "Try both\ncharging moods", "Preview either animation before you pick.", 3),
        ("favorites", "Keep your\nfavorites close", "Save the companions you love most.", 4),
    ]
    if (CAPTURE / "phone-overlay.png").is_file():
        phone_scenes.append(("overlay", "A pink strip\nat the top", "See your battery while using other apps.", 0))
    for number, (key, heading, description, variation) in enumerate(phone_scenes, 1):
        artwork(STORE / "phone" / f"{number:02d}-{key}.png", f"phone-{key}", heading, description, variation, (1080, 1920), "phone")

    for index, (key, heading, description, size) in enumerate([
        ("square", "Unfold the collection", "Your battery and companions, side by side.", (1600, 1600)),
        ("wide", "More room to explore", "Browse companions beside your live battery.", (1600, 1200)),
        ("outer", "Cute on the cover screen", "Your live companion fits the outer display.", (1200, 1920)),
    ], 1):
        artwork(STORE / "foldable" / f"{index:02d}-{key}.png", f"fold-{key}", heading, description, index - 1, size, "fold")

    large_labels = {
        "power": ("Charge with\na little joy", "See your companion light up\nwhen power connects.", 1),
        "idle": ("Your battery\nat a glance", "Track the real battery level\nwhile you browse companions.", 0),
        "detail": ("Preview\nboth moods", "See how each companion moves\nbefore you make it yours.", 3),
        "favorites": ("Favorites\nwithin reach", "Come back to the companions\nyou love most.", 2),
    }
    for device in ("desktop", "tablet-7", "tablet-10"):
        options = large_labels if device == "desktop" else {key: large_labels[key] for key in ("power", "idle", "detail")}
        if device == "tablet-7":
            options["idle"] = ("Settle in\nwith Mochi", "Browse the collection beside\nyour unplugged companion.", 0)
        for index, (key, (heading, description, variation)) in enumerate(options.items(), 1):
            artwork(STORE / device / f"{index:02d}-{key}.png", f"{device}-{key}", heading, description, variation,
                    (1920, 1080), "desktop" if device == "desktop" else "tablet")


if __name__ == "__main__":
    graphics()
