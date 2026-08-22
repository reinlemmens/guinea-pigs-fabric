#!/usr/bin/env python3
"""Generate guinea pig coat textures.

Twelve coats from one generator, so they stay visually consistent and a
thirteenth is a one-line change. No third-party dependencies: PNGs are written
with zlib and struct directly.

The UV layout here MUST match GuineaPigModel.java. Both derive from LAYOUT
below; if you move a box in one, move it in the other.

Usage:
    python3 tools/generate_textures.py --out <dir>
"""

import argparse
import pathlib
import struct
import zlib

WIDTH, HEIGHT = 64, 32

# Unwrapped box regions, (x, y, w, h). Mirrors GuineaPigModel's UV origins.
#   body 6w x 5h x 10d  -> 2*(10+6) = 32 wide, 10+5 = 15 tall
#   head 5w x 5h x 5d   -> 2*(5+5)  = 20 wide, 5+5  = 10 tall
#   ear  2w x 2h x 1d   -> 2*(1+2)  = 6 wide,  1+2  = 3 tall
#   leg  2w x 3h x 2d   -> 2*(2+2)  = 8 wide,  2+3  = 5 tall
LAYOUT = {
    "body": (0, 0, 32, 15),
    "head": (32, 0, 20, 10),
    "ear_l": (52, 0, 6, 3),
    "ear_r": (52, 4, 6, 3),
    "leg_fl": (0, 16, 8, 5),
    "leg_fr": (10, 16, 8, 5),
    "leg_bl": (20, 16, 8, 5),
    "leg_br": (30, 16, 8, 5),
}

EXTREMITIES = ("head", "ear_l", "ear_r", "leg_fl", "leg_fr", "leg_bl", "leg_br")
LEGS = ("leg_fl", "leg_fr", "leg_bl", "leg_br")

# Base coat colours, plus the secondary used by patterned coats.
PALETTE = {
    "white":        ((0xEE, 0xE8, 0xDE), (0xD4, 0xCA, 0xBB)),
    "cream":        ((0xE8, 0xD2, 0xA0), (0xCB, 0xB0, 0x77)),
    "ginger":       ((0xC2, 0x6B, 0x2E), (0x99, 0x4D, 0x1C)),
    "chocolate":    ((0x6B, 0x45, 0x2B), (0x4A, 0x2E, 0x1B)),
    "black":        ((0x33, 0x2E, 0x2C), (0x1E, 0x1B, 0x1A)),
    "grey":         ((0x8A, 0x86, 0x82), (0x66, 0x63, 0x60)),
    "dutch_belt":   ((0x4A, 0x3A, 0x30), (0xEE, 0xE8, 0xDE)),
    "tortoiseshell": ((0xC2, 0x6B, 0x2E), (0x33, 0x2E, 0x2C)),
    "roan":         ((0x7A, 0x6E, 0x66), (0xDD, 0xD6, 0xCC)),
    "agouti":       ((0x8A, 0x6B, 0x3F), (0x4A, 0x38, 0x22)),
    "himalayan":    ((0xEE, 0xE8, 0xDE), (0x3A, 0x2E, 0x2A)),
    "brindle":      ((0x9A, 0x5E, 0x2E), (0x4A, 0x2E, 0x1B)),
}

# Which pattern function each coat uses.
PATTERN = {
    "white": "solid", "cream": "solid", "ginger": "solid",
    "chocolate": "solid", "black": "solid", "grey": "solid",
    "dutch_belt": "belt", "tortoiseshell": "patches", "roan": "speckle",
    "agouti": "ticking", "himalayan": "points", "brindle": "stripes",
}


def rng(seed):
    """Deterministic LCG, so reruns are byte-identical."""
    state = seed & 0xFFFFFFFF

    def nxt():
        nonlocal state
        state = (1103515245 * state + 12345) & 0x7FFFFFFF
        return state / 0x7FFFFFFF
    return nxt


def seed_of(name):
    return sum((i + 1) * ord(c) for i, c in enumerate(name))


def shade(colour, factor):
    return tuple(max(0, min(255, int(c * factor))) for c in colour)


def solid(px, region, base, alt, rand, part):
    x, y, w, h = region
    for j in range(y, y + h):
        for i in range(x, x + w):
            # Faint vertical shading so flat coats aren't dead flat.
            px[j][i] = shade(base, 1.0 - 0.06 * ((j - y) / max(1, h - 1)))


def belt(px, region, base, alt, rand, part):
    """White band around the midsection; extremities stay base."""
    solid(px, region, base, alt, rand, part)
    if part != "body":
        return
    x, y, w, h = region
    band_start = x + int(w * 0.38)
    band_end = x + int(w * 0.62)
    for j in range(y, y + h):
        for i in range(band_start, band_end):
            px[j][i] = shade(alt, 1.0 - 0.06 * ((j - y) / max(1, h - 1)))


def patches(px, region, base, alt, rand, part):
    """Tortoiseshell: irregular blocks of the secondary colour."""
    solid(px, region, base, alt, rand, part)
    x, y, w, h = region
    for _ in range(max(2, (w * h) // 40)):
        px0 = x + int(rand() * w)
        py0 = y + int(rand() * h)
        pw = 2 + int(rand() * 4)
        ph = 2 + int(rand() * 3)
        for j in range(py0, min(py0 + ph, y + h)):
            for i in range(px0, min(px0 + pw, x + w)):
                px[j][i] = alt


def speckle(px, region, base, alt, rand, part):
    """Roan: dense single-pixel mix of base and secondary."""
    x, y, w, h = region
    for j in range(y, y + h):
        for i in range(x, x + w):
            px[j][i] = alt if rand() < 0.42 else base


def ticking(px, region, base, alt, rand, part):
    """Agouti: banded hairs, read as fine horizontal ticking."""
    x, y, w, h = region
    for j in range(y, y + h):
        for i in range(x, x + w):
            t = rand()
            if (i + j) % 3 == 0 and t < 0.7:
                px[j][i] = alt
            else:
                px[j][i] = shade(base, 0.95 + 0.1 * t)


def points(px, region, base, alt, rand, part):
    """Himalayan: pale body, dark head, ears and feet."""
    if part in EXTREMITIES:
        solid(px, region, alt, base, rand, part)
    else:
        solid(px, region, base, alt, rand, part)


def stripes(px, region, base, alt, rand, part):
    """Brindle: irregular vertical striping."""
    x, y, w, h = region
    for i in range(x, x + w):
        striped = rand() < 0.35
        for j in range(y, y + h):
            px[j][i] = alt if striped else shade(base, 0.96 + 0.08 * rand())


PATTERN_FN = {
    "solid": solid, "belt": belt, "patches": patches, "speckle": speckle,
    "ticking": ticking, "points": points, "stripes": stripes,
}


def build(name):
    base, alt = PALETTE[name]
    fn = PATTERN_FN[PATTERN[name]]
    rand = rng(seed_of(name))
    # Transparent background; only the unwrapped regions get pixels.
    px = [[(0, 0, 0, 0)] * WIDTH for _ in range(HEIGHT)]
    for part, region in LAYOUT.items():
        fn(px, region, base, alt, rand, part)
    return px


def write_png(path, px):
    raw = bytearray()
    for row in px:
        raw.append(0)  # filter type 0
        for pixel in row:
            if len(pixel) == 3:
                raw += bytes(pixel) + b"\xff"
            else:
                raw += bytes(pixel)

    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", WIDTH, HEIGHT, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(bytes(raw), 9))
    png += chunk(b"IEND", b"")
    path.write_bytes(png)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", required=True)
    args = ap.parse_args()
    out = pathlib.Path(args.out)
    out.mkdir(parents=True, exist_ok=True)
    for name in PALETTE:
        write_png(out / f"{name}.png", build(name))
        print(f"wrote {name}.png")


if __name__ == "__main__":
    main()
