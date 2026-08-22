#!/usr/bin/env python3
"""Generate guinea pig coat textures.

Face-aware: every cube face is filled individually, so patterns follow the
animal's body rather than the flat unwrap, and facial features land on the
correct faces. No third-party dependencies — PNGs are written with zlib.

The box definitions here MUST match GuineaPigModel.java. Both derive from
BOXES below; move a box in one and move it in the other.

Usage:
    python3 tools/generate_textures.py --out <dir>
"""

import argparse
import pathlib
import struct
import zlib

WIDTH, HEIGHT = 64, 32

# name -> (texOffs u, texOffs v, w, h, d) — identical to GuineaPigModel.
BOXES = {
    "body":   (0, 0, 6, 5, 10),
    "head":  (32, 0, 5, 5, 5),
    "ear_l": (52, 0, 1, 2, 2),
    "ear_r": (52, 5, 1, 2, 2),
    "leg_fl": (0, 16, 2, 3, 2),
    "leg_fr": (10, 16, 2, 3, 2),
    "leg_bl": (20, 16, 2, 3, 2),
    "leg_br": (30, 16, 2, 3, 2),
}

HEAD_PARTS = ("head", "ear_l", "ear_r")
LEGS = ("leg_fl", "leg_fr", "leg_bl", "leg_br")
EXTREMITIES = HEAD_PARTS + LEGS


def faces(u, v, w, h, d):
    """Minecraft's box unwrap, as six (x, y, w, h) rects."""
    return {
        "top":    (u + d,         v,     w, d),
        "bottom": (u + d + w,     v,     w, d),
        "east":   (u,             v + d, d, h),
        "north":  (u + d,         v + d, w, h),
        "west":   (u + d + w,     v + d, d, h),
        "south":  (u + d + w + d, v + d, w, h),
    }


# Base coat plus the secondary colour each pattern uses.
PALETTE = {
    "white":         ((0xEE, 0xE8, 0xDE), (0xC9, 0xBF, 0xB2)),
    "cream":         ((0xE8, 0xD2, 0xA0), (0xC4, 0xA5, 0x6C)),
    "ginger":        ((0xC2, 0x6B, 0x2E), (0x8E, 0x46, 0x18)),
    "chocolate":     ((0x6B, 0x45, 0x2B), (0x45, 0x2A, 0x18)),
    "black":         ((0x3A, 0x34, 0x31), (0x20, 0x1C, 0x1A)),
    "grey":          ((0x8A, 0x86, 0x82), (0x5E, 0x5B, 0x58)),
    "dutch_belt":    ((0x4A, 0x3A, 0x30), (0xEE, 0xE8, 0xDE)),
    "tortoiseshell": ((0xC2, 0x6B, 0x2E), (0x33, 0x2E, 0x2C)),
    "roan":          ((0x6E, 0x63, 0x5C), (0xE0, 0xD9, 0xD0)),
    "agouti":        ((0x8A, 0x6B, 0x3F), (0x40, 0x30, 0x1C)),
    "himalayan":     ((0xEE, 0xE8, 0xDE), (0x3A, 0x2E, 0x2A)),
    "brindle":       ((0x9A, 0x5E, 0x2E), (0x40, 0x28, 0x16)),
}

PATTERN = {
    "white": "solid", "cream": "solid", "ginger": "solid",
    "chocolate": "solid", "black": "solid", "grey": "solid",
    "dutch_belt": "belt", "tortoiseshell": "patches", "roan": "roan",
    "agouti": "agouti", "himalayan": "points", "brindle": "brindle",
}

EYE_DARK = (0x14, 0x10, 0x10)
EYE_SHINE = (0xF2, 0xF0, 0xEC)
NOSE = (0xD9, 0x9A, 0x9A)
INNER_EAR = (0xC9, 0x8C, 0x8C)


def rng(seed):
    """Deterministic LCG so reruns are byte-identical."""
    state = seed & 0xFFFFFFFF

    def nxt():
        nonlocal state
        state = (1103515245 * state + 12345) & 0x7FFFFFFF
        return state / 0x7FFFFFFF
    return nxt


def seed_of(name):
    return sum((i + 1) * ord(c) for i, c in enumerate(name)) * 7919


def shade(colour, factor):
    return tuple(max(0, min(255, int(c * factor))) for c in colour)


def put(px, x, y, colour):
    if 0 <= y < HEIGHT and 0 <= x < WIDTH:
        px[y][x] = tuple(colour[:3]) + (255,)


def fill(px, rect, colour):
    x, y, w, h = rect
    for j in range(y, y + h):
        for i in range(x, x + w):
            put(px, i, j, colour)


# --- pattern painters: (px, part, face, rect, base, alt, rand) ---------------

def solid(px, part, face, rect, base, alt, rand):
    x, y, w, h = rect
    # Top faces catch light, undersides sit in shadow.
    lit = {"top": 1.06, "bottom": 0.86}.get(face, 1.0)
    for j in range(y, y + h):
        for i in range(x, x + w):
            put(px, i, j, shade(base, lit - 0.05 * ((j - y) / max(1, h - 1))))


def belt(px, part, face, rect, base, alt, rand):
    """Dutch marking: a pale band around the middle of the body."""
    solid(px, part, face, rect, base, alt, rand)
    if part != "body":
        return
    x, y, w, h = rect
    if face in ("east", "west"):
        # width runs along the body's length (z): band is a vertical stripe.
        for j in range(y, y + h):
            for i in range(x + int(w * 0.40), x + int(w * 0.62)):
                put(px, i, j, shade(alt, 1.0 - 0.05 * ((j - y) / max(1, h - 1))))
    elif face in ("top", "bottom"):
        # height runs along the body's length (z): band is a horizontal stripe.
        for j in range(y + int(h * 0.40), y + int(h * 0.62)):
            for i in range(x, x + w):
                put(px, i, j, alt)


def patches(px, part, face, rect, base, alt, rand):
    """Tortoiseshell: irregular blocks of the second colour."""
    solid(px, part, face, rect, base, alt, rand)
    x, y, w, h = rect
    for _ in range(max(1, (w * h) // 12)):
        bw = 1 + int(rand() * 3)
        bh = 1 + int(rand() * 3)
        bx = x + int(rand() * max(1, w - bw))
        by = y + int(rand() * max(1, h - bh))
        for j in range(by, min(by + bh, y + h)):
            for i in range(bx, min(bx + bw, x + w)):
                put(px, i, j, alt)


def roan(px, part, face, rect, base, alt, rand):
    """Roan: white hairs mixed evenly through a dark coat."""
    x, y, w, h = rect
    for j in range(y, y + h):
        for i in range(x, x + w):
            put(px, i, j, alt if rand() < 0.40 else shade(base, 0.95 + 0.1 * rand()))


def agouti(px, part, face, rect, base, alt, rand):
    """Agouti: banded hairs, darker along the spine."""
    x, y, w, h = rect
    for j in range(y, y + h):
        for i in range(x, x + w):
            t = rand()
            spine = face == "top" and abs((i - x) - (w - 1) / 2) < 1.2
            c = alt if (spine or ((i + j) % 3 == 0 and t < 0.65)) else base
            put(px, i, j, shade(c, 0.95 + 0.1 * t))


def points(px, part, face, rect, base, alt, rand):
    """Himalayan: pale body, dark head, ears and feet."""
    solid(px, part, face, rect, alt if part in EXTREMITIES else base, base, rand)


def brindle(px, part, face, rect, base, alt, rand):
    """Brindle: irregular striping along the body."""
    x, y, w, h = rect
    across = face in ("top", "bottom")
    for k in range(w if not across else h):
        striped = rand() < 0.34
        if across:
            for i in range(x, x + w):
                put(px, i, y + k, alt if striped else shade(base, 0.96 + 0.08 * rand()))
        else:
            for j in range(y, y + h):
                put(px, x + k, j, alt if striped else shade(base, 0.96 + 0.08 * rand()))


PAINTER = {"solid": solid, "belt": belt, "patches": patches,
           "roan": roan, "agouti": agouti, "points": points, "brindle": brindle}


def add_features(px):
    """Eyes, nose and inner ears. Drawn last so no pattern covers them."""
    hf = faces(*BOXES["head"])

    # Eyes sit on the sides of the head, mirrored so both look forward.
    ex, ey, ew, eh = hf["east"]
    put(px, ex + 1, ey + 1, EYE_DARK)
    put(px, ex + 1, ey + 2, EYE_DARK)
    put(px, ex + 2, ey + 1, EYE_SHINE)

    wx, wy, ww, wh = hf["west"]
    put(px, wx + ww - 2, wy + 1, EYE_DARK)
    put(px, wx + ww - 2, wy + 2, EYE_DARK)
    put(px, wx + ww - 3, wy + 1, EYE_SHINE)

    # Nose and mouth on the front face.
    nx, ny, nw, nh = hf["north"]
    put(px, nx + nw // 2, ny + 2, NOSE)
    put(px, nx + nw // 2 - 1, ny + 3, shade(NOSE, 0.7))
    put(px, nx + nw // 2 + 1, ny + 3, shade(NOSE, 0.7))

    # Inner ears.
    for ear in ("ear_l", "ear_r"):
        ef = faces(*BOXES[ear])
        bx, by, bw, bh = ef["north"]
        for j in range(by, by + bh):
            for i in range(bx, bx + bw):
                put(px, i, j, INNER_EAR)


def build(coat):
    base, alt = PALETTE[coat]
    painter = PAINTER[PATTERN[coat]]
    rand = rng(seed_of(coat))
    px = [[(0, 0, 0, 0)] * WIDTH for _ in range(HEIGHT)]
    for part, box in BOXES.items():
        for face, rect in faces(*box).items():
            painter(px, part, face, rect, base, alt, rand)
    add_features(px)
    return px


def write_png(path, px):
    raw = bytearray()
    for row in px:
        raw.append(0)
        for pixel in row:
            raw += bytes(pixel) if len(pixel) == 4 else bytes(pixel) + b"\xff"

    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", WIDTH, HEIGHT, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(bytes(raw), 9))
    png += chunk(b"IEND", b"")
    pathlib.Path(path).write_bytes(png)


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
