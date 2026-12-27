"""Writes the test resource pack for Voxelyn Entity Textures.

Every texture is drawn here from scratch (flat colours, noise, a simple face), so the pack contains no art from
Minecraft, OptiFine, Entity Texture Features or any other pack. Run: python make_pack.py
"""
import os
import struct
import zlib

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "voxelyn-entity-textures-test")


def png(path, width, height, pixel):
    rows = b"".join(b"\x00" + b"".join(bytes(pixel(x, y)) for x in range(width)) for y in range(height))

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)

    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
                + chunk(b"IDAT", zlib.compress(rows, 9)) + chunk(b"IEND", b""))


def noise(x, y, seed):
    n = (x * 374761393 + y * 668265263 + seed * 982451653) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFF) / 255.0


# Where a humanoid model's head front sits on a 64x64 texture: x 8..15, y 8..15.
def face(x, y):
    fx, fy = x - 8, y - 8
    if not (0 <= fx < 8 and 0 <= fy < 8):
        return None
    if fy == 3 and fx in (1, 2, 5, 6):
        return "eye"
    if fy == 6 and 2 <= fx <= 5:
        return "mouth"
    return None


def body(base, seed, stripes=False):
    def pixel(x, y):
        if x >= 32 and y < 16:
            return (0, 0, 0, 0)  # the hat layer over the head: left clear so the face shows
        shade = 0.8 + 0.2 * noise(x, y, seed)
        if stripes and (x + y) % 6 < 2:
            shade *= 0.6
        part = face(x, y)
        if part == "eye":
            return (250, 250, 250, 255)
        if part == "mouth":
            return (30, 20, 20, 255)
        return (int(base[0] * shade), int(base[1] * shade), int(base[2] * shade), 255)
    return pixel


def glow(colour):
    """Emissive overlay: the eyes, and a chevron pattern over the rest of the texture. Everything else is clear."""
    def pixel(x, y):
        if face(x, y) == "eye" or (y >= 16 and (x + (y % 8 if y % 8 < 4 else 7 - y % 8)) % 8 == 0):
            return colour + (255,)
        return (0, 0, 0, 0)
    return pixel


zombie = os.path.join(OUT, "assets", "minecraft", "optifine", "random", "entity", "zombie")
png(os.path.join(zombie, "zombie2.png"), 64, 64, body((90, 40, 130), 2))            # purple: the named one
png(os.path.join(zombie, "zombie2_e.png"), 64, 64, glow((60, 255, 220)))             # its emissive overlay
png(os.path.join(zombie, "zombie3.png"), 64, 64, body((215, 185, 110), 3, True))     # sand, striped: desert
png(os.path.join(zombie, "zombie4.png"), 64, 64, body((50, 90, 200), 4))             # blue
png(os.path.join(zombie, "zombie5.png"), 64, 64, body((200, 60, 50), 5))             # red
with open(os.path.join(zombie, "zombie.properties"), "w", newline="\n") as f:
    f.write("# Voxelyn Entity Textures test pack: OptiFine format random entity rules.\n"
            "# Rule 1: a zombie named Glow is purple, with glowing markings (zombie2_e.png).\n"
            "textures.1=2\n"
            "name.1=Glow\n"
            "# Rule 2: zombies that spawned in a desert are sand coloured and striped.\n"
            "textures.2=3\n"
            "biomes.2=desert\n"
            "# Rule 3: every other zombie is the normal texture, blue or red, picked by its id.\n"
            "textures.3=1 4 5\n")

# An emissive overlay on a vanilla texture that has no rules: glowing chevrons on every creeper.
png(os.path.join(OUT, "assets", "minecraft", "textures", "entity", "creeper", "creeper_e.png"), 64, 32,
    lambda x, y: (255, 140, 30, 255) if (x + (y % 8 if y % 8 < 4 else 7 - y % 8)) % 8 == 0 else (0, 0, 0, 0))


def flat(base, seed, bands=0):
    """An opaque sheet of one colour with noise, optionally banded: reads clearly on any box model."""
    def pixel(x, y):
        shade = 0.75 + 0.25 * noise(x, y, seed)
        if bands and (y // bands) % 2 == 0:
            shade *= 0.7
        return (int(base[0] * shade), int(base[1] * shade), int(base[2] * shade), 255)
    return pixel


# Block entities drawn from an atlas. A chest in a desert is teal with a glowing lattice; the files sit in the OptiFine
# folder, which the chest atlas does not stitch, so the texture is drawn as a file of its own.
chest = os.path.join(OUT, "assets", "minecraft", "optifine", "random", "entity", "chest")
for name in ("normal", "christmas"):  # vanilla draws the Christmas chest from 24 to 26 December
    png(os.path.join(chest, name + "2.png"), 64, 64, flat((30, 150, 150), 11, 4))
    png(os.path.join(chest, name + "2_e.png"), 64, 64,
        lambda x, y: (255, 230, 80, 255) if x % 7 == 0 or y % 7 == 0 else (0, 0, 0, 0))
    with open(os.path.join(chest, name + ".properties"), "w", newline="\n") as f:
        f.write("# A chest standing in a desert is teal, with a glowing lattice (" + name + "2_e.png).\n"
                "textures.1=2\n"
                "biomes.1=desert\n")

# A shulker box in a desert is magenta and banded. These files sit beside vanilla's, in the folder the shulker box
# atlas stitches, so the texture is drawn from the atlas.
shulker = os.path.join(OUT, "assets", "minecraft", "textures", "entity", "shulker")
png(os.path.join(shulker, "shulker2.png"), 64, 64, flat((210, 60, 170), 12, 6))
with open(os.path.join(shulker, "shulker.properties"), "w", newline="\n") as f:
    f.write("# An undyed shulker box standing in a desert is magenta and banded.\n"
            "textures.1=2\n"
            "biomes.1=desert\n")

# A spider named Glow is slate blue, and its eyes layer follows: spider_eyes2.png has no rules of its own and is
# picked because the spider's base texture became spider2.png. Vanilla keeps the eyes' render type in a static field.
spider = os.path.join(OUT, "assets", "minecraft", "optifine", "random", "entity", "spider")
png(os.path.join(spider, "spider2.png"), 64, 32, flat((70, 90, 160), 13))
png(os.path.join(spider, "spider_eyes2.png"), 64, 32,   # the head's front face is at x 40..47, y 12..19
    lambda x, y: (60, 255, 90, 255) if 40 <= x < 48 and 13 <= y < 18 and (x + y) % 2 == 0 else (0, 0, 0, 0))
with open(os.path.join(spider, "spider.properties"), "w", newline="\n") as f:
    f.write("# A spider named Glow is slate blue with a row of green eyes.\n"
            "textures.1=2\n"
            "name.1=Glow\n")

png(os.path.join(OUT, "pack.png"), 64, 64, body((90, 40, 130), 9))
with open(os.path.join(OUT, "pack.mcmeta"), "w", newline="\n") as f:
    f.write('{\n  "pack": {\n    "description": "Test pack for Voxelyn Entity Textures (original art)",\n'
            '    "min_format": 104,\n    "max_format": 104\n  }\n}\n')
print("wrote", OUT)
