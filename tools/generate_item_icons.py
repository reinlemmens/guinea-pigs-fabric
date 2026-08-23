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


def skewer(base, edge, char, seed, cooked):
    """Guinea pig on a spit — cuy is traditionally roasted whole on a stick.

    Deliberately not a generic meat blob: at inventory size that reads as beef
    or a porkchop, and the point is to be distinguishable at a glance.
    """
    px = blank()
    rand = rng(seed)
    stick = (0x6B, 0x4F, 0x2E)
    stick_lit = (0x8A, 0x68, 0x3E)

    # Diagonal skewer from bottom-left to top-right.
    for t in range(16):
        x, y = t, 15 - t
        put(px, x, y, stick_lit if t % 3 else stick)
        if x + 1 < SIZE:
            put(px, x + 1, y, stick)

    # The body: a fat oval threaded on the middle of the stick.
    # rx is thickness across the stick, ry is length along it.
    cx, cy, rx, ry = 8.0, 7.6, 3.1, 5.0
    for y in range(SIZE):
        for x in range(SIZE):
            # Rotate the sample point 45 degrees so the body lies along the stick.
            dx0, dy0 = x - cx, y - cy
            dx = (dx0 + dy0) * 0.7071
            dy = (dy0 - dx0) * 0.7071
            if (dx / rx) ** 2 + (dy / ry) ** 2 <= 1.0:
                edgeish = (dx / rx) ** 2 + (dy / ry) ** 2 > 0.55
                c = edge if edgeish else base
                shade = 1.0 - 0.16 * (y - 3) / 12
                put(px, x, y, tuple(max(0, min(255, int(v * shade * (0.95 + 0.1 * rand()))))
                                    for v in c))

    if cooked:
        # Char bands running across the roast, perpendicular to the stick.
        for offset in (-3, 0, 3):
            for k in range(-2, 3):
                mx = int(cx + offset * 0.7071 + k * 0.7071)
                my = int(cy - offset * 0.7071 + k * 0.7071)
                put(px, mx, my, char)
    else:
        # Raw: paler marbling so it reads as uncooked.
        for (mx, my) in ((7, 6), (10, 9), (6, 8), (9, 5)):
            put(px, mx, my, tuple(min(255, int(v * 1.16)) for v in base))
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
    "raw_guinea_pig": lambda: skewer(
        (0xCE, 0x7C, 0x82), (0xAB, 0x5B, 0x63), (0x5A, 0x33, 0x2C), 11, cooked=False),
    "cooked_guinea_pig": lambda: skewer(
        (0xA9, 0x6A, 0x33), (0x7E, 0x48, 0x1F), (0x4A, 0x2A, 0x14), 29, cooked=True),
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
