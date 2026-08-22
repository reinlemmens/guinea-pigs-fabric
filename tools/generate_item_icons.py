#!/usr/bin/env python3
"""Generate the 16x16 item icons: raw meat, cooked meat, spawn egg.

Same approach as the coat textures — deterministic, no image library.

Usage:
    python3 tools/generate_item_icons.py --out <dir>
"""

import argparse
import pathlib
import struct
import zlib

SIZE = 16
T = (0, 0, 0, 0)


def blank():
    return [[T] * SIZE for _ in range(SIZE)]


def rng(seed):
    state = seed & 0xFFFFFFFF

    def nxt():
        nonlocal state
        state = (1103515245 * state + 12345) & 0x7FFFFFFF
        return state / 0x7FFFFFFF
    return nxt


def put(px, x, y, c):
    if 0 <= x < SIZE and 0 <= y < SIZE:
        px[y][x] = c if len(c) == 4 else c + (255,)


def meat(base, edge, fat, seed):
    """A rounded cut of meat with a paler rim and a bone nub."""
    px = blank()
    rand = rng(seed)
    cx, cy, rx, ry = 7.5, 8.5, 5.2, 4.6
    for y in range(SIZE):
        for x in range(SIZE):
            dx, dy = (x - cx) / rx, (y - cy) / ry
            d = dx * dx + dy * dy
            if d <= 1.0:
                shade = 1.0 - 0.18 * (y - 4) / 12
                c = base if d < 0.62 else edge
                jitter = 0.94 + 0.12 * rand()
                put(px, x, y, tuple(min(255, int(v * shade * jitter)) for v in c))
    # Bone sticking out of the top-left.
    for (x, y) in ((4, 3), (5, 3), (4, 4), (5, 4), (5, 2)):
        put(px, x, y, fat)
    put(px, 6, 4, tuple(int(v * 0.85) for v in fat))
    return px


def spawn_egg(base, spot, seed):
    """Vanilla-style egg silhouette with speckles."""
    px = blank()
    rand = rng(seed)
    cx, cy, rx, ry = 7.5, 9.0, 4.2, 5.6
    for y in range(SIZE):
        for x in range(SIZE):
            dx, dy = (x - cx) / rx, (y - cy) / ry
            # Taper the top so it reads as an egg rather than an ellipse.
            taper = 1.0 + 0.22 * max(0.0, (cy - y) / ry)
            if (dx * taper) ** 2 + dy * dy <= 1.0:
                shade = 1.12 - 0.30 * (y - 3) / 13
                c = spot if rand() < 0.26 else base
                put(px, x, y, tuple(max(0, min(255, int(v * shade))) for v in c))
    return px


ICONS = {
    "raw_guinea_pig":      lambda: meat((0xC4, 0x6E, 0x74), (0xA2, 0x51, 0x5A), (0xE8, 0xDF, 0xCE), 11),
    "cooked_guinea_pig":   lambda: meat((0x8A, 0x53, 0x2C), (0x6A, 0x3C, 0x1E), (0xE8, 0xDF, 0xCE), 29),
    "guinea_pig_spawn_egg": lambda: spawn_egg((0xC2, 0x6B, 0x2E), (0xEE, 0xE8, 0xDE), 47),
}


def write_png(path, px):
    raw = bytearray()
    for row in px:
        raw.append(0)
        for p in row:
            raw += bytes(p if len(p) == 4 else p + (255,))

    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", SIZE, SIZE, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(bytes(raw), 9))
    png += chunk(b"IEND", b"")
    pathlib.Path(path).write_bytes(png)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", required=True)
    args = ap.parse_args()
    out = pathlib.Path(args.out)
    out.mkdir(parents=True, exist_ok=True)
    for name, make in ICONS.items():
        write_png(out / f"{name}.png", make())
        print(f"wrote {name}.png")


if __name__ == "__main__":
    main()
