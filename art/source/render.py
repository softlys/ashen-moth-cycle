"""Rebuild item strips, the mod badge and the activation cue. Python 3.10+, Pillow, FFmpeg."""
from pathlib import Path
import math
import os
import struct
import subprocess
import json

from PIL import Image, ImageDraw

SRC = Path(__file__).parent
PACK = SRC.parent.parent / "src/main/resources"
spec = json.loads((SRC / "score.json").read_text(encoding="utf-8"))
assets = PACK / "assets" / spec["namespace"]
pictures = []

for name, art in spec["sprites"].items():
    inks = [("#" + rgb) for rgb in art["palette"].split()]
    img = Image.new("RGBA", (16, 16))
    pen = ImageDraw.Draw(img)
    for operation in art["layers"]:
        kind, color, *points = operation
        if kind == "p":
            pen.polygon(points, fill=inks[color])
        elif kind == "l":
            pen.line(points, fill=inks[color])
        elif kind == "r":
            pen.rectangle(points, fill=inks[color])
        elif kind == "o":
            pen.ellipse(points, fill=inks[color])
        else:
            raise ValueError(kind)
    edge = Image.new("RGBA", img.size)
    for x in range(16):
        for y in range(16):
            if img.getpixel((x, y))[3]:
                for u, v in ((x-1, y), (x+1, y), (x, y-1), (x, y+1)):
                    if 0 <= u < 16 and 0 <= v < 16:
                        edge.putpixel((u, v), (*bytes.fromhex(inks[0][1:]), 255))
    base = Image.alpha_composite(edge, img)
    pictures.append(base)
    if name == "badge":
        continue
    strip = Image.new("RGBA", (16, 64))
    for k in range(4):
        frame = base.copy()
        for x in range(16):
            for y in range(16):
                px = frame.getpixel((x, y))
                if px[3] and x - y in (4*k - 4, 4*k - 3) and max(px[:3]) > 120:
                    frame.putpixel((x, y), (*(min(255, v + 60) for v in px[:3]), 255))
        strip.paste(frame, (0, 16*k))
    folder = assets / "textures/item"
    folder.mkdir(parents=True, exist_ok=True)
    strip.save(folder / (name + ".png"))
    (folder / (name + ".png.mcmeta")).write_text(
        '{"animation":{"frametime":3,"frames":[0,1,2,3,{"index":0,"time":28}]}}\n',
        encoding="utf-8",
    )

badge = Image.new("RGB", (128, 128), "#101226")
draw = ImageDraw.Draw(badge)
draw.rounded_rectangle((5, 5, 122, 122), radius=16, fill="#212441", outline=inks[2], width=3)
icon = pictures[0].resize((96, 96), Image.Resampling.NEAREST)
badge.paste(icon, (16, 16), icon)
badge.save(PACK / "badge.png")
preview = Image.new("RGB", (128 * len(pictures), 128), "#171930")
for i, image in enumerate(pictures):
    enlarged = image.resize((112, 112), Image.Resampling.NEAREST)
    preview.paste(enlarged, (128*i + 8, 8), enlarged)
preview.save(SRC.parent / "preview.png")

pcm = bytearray()
rate = 44100
for i in range(int(.56 * rate)):
    sample = 0
    for j, frequency in enumerate(spec["notes"]):
        t = i / rate - .072 * j
        if t < 0:
            continue
        envelope = min(1, t * 170) * math.exp(-12 * t)
        phase = math.tau * frequency * t
        sample += envelope * (math.sin(phase) + .21 * math.sin(phase * 2.01))
    pcm.extend(struct.pack("<h", int(11500 * sample)))
(assets / "sounds").mkdir(exist_ok=True, parents=True)
subprocess.run([
    os.environ.get("FFMPEG", "ffmpeg"), "-loglevel", "error", "-y",
    "-f", "s16le", "-ar", str(rate), "-ac", "1", "-i", "-",
    "-c:a", "libvorbis", "-q:a", "5", str(assets / "sounds/signal.ogg")
], input=pcm, check=True)
