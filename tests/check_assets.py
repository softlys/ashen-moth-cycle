"""Static resource checks. Run from the repository root with Python 3.10+ and Pillow."""
from pathlib import Path
import json
import os
import subprocess

from PIL import Image

base = Path("src/main/resources")
score = json.loads(Path("art/source/score.json").read_text(encoding="utf-8"))
mid = score["namespace"]
assets = base / "assets" / mid

def read(path):
    return json.loads(path.read_text(encoding="utf-8"))

for rule in list(base.rglob("*.json")) + list(base.rglob("*.mcmeta")):
    read(rule)
with Image.open(base / "badge.png") as icon:
    assert icon.size == (128, 128)
    icon.verify()
names = read(assets / "lang/en_us.json")
sprites = set(score["sprites"]) - {"badge"}
assert {path.stem for path in (assets / "models/item").glob("*.json")} == sprites
for sprite in sprites:
    model = read(assets / "models/item" / (sprite + ".json"))
    assert model["textures"]["layer0"] == f"{mid}:item/{sprite}"
    assert f"item.{mid}.{sprite}" in names
    path = assets / "textures/item" / (sprite + ".png")
    frames = read(path.with_suffix(".png.mcmeta"))["animation"]["frames"]
    with Image.open(path) as image:
        assert image.size == (16, 64) and image.mode == "RGBA"
        assert set(frames[:4]) == set(range(4))
        cells = [image.crop((0, i*16, 16, (i+1)*16)) for i in range(4)]
        assert all(cell.getbbox() for cell in cells)
        assert len({cell.tobytes() for cell in cells}) > 1

event = read(assets / "sounds.json")["signal"]
assert event["subtitle"] in names and event["sounds"] == [f"{mid}:signal"]
sound = assets / "sounds/signal.ogg"
pcm = subprocess.check_output([
    os.environ.get("FFMPEG", "ffmpeg"), "-loglevel", "error", "-i", str(sound),
    "-ac", "1", "-ar", "44100", "-f", "s16le", "-"
])
assert 42000 < len(pcm) < 51000 and any(pcm)
print(f"{mid} passed. {len(sprites)} item models, JSON, badge and Vorbis cue checked.")

