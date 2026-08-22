"""Render guinea pig side + front views from the model's own box definitions,
sampling the real texture. Verifies UVs land on the right faces."""
import sys, zlib, struct, pathlib
sys.path.insert(0, str(pathlib.Path(__file__).parent))
import generate_textures as G

# part -> (pose offset x,y,z) and addBox origin, mirroring GuineaPigModel.
PLACEMENT = {
    "body":   ((0, 21, 0),      (-3, -5, -5)),
    "head":   ((0, 19.5, -5),   (-2.5, -3.5, -5)),
    "ear_l":  ((0, 19.5, -5),   (2.5, -3.2, -2.5)),
    "ear_r":  ((0, 19.5, -5),   (-3.5, -3.2, -2.5)),
    "leg_fl": ((2, 21, -3),     (-1, 0, -1)),
    "leg_fr": ((-2, 21, -3),    (-1, 0, -1)),
    "leg_bl": ((2, 21, 3),      (-1, 0, -1)),
    "leg_br": ((-2, 21, 3),     (-1, 0, -1)),
}
ORDER = ["leg_bl", "leg_fl", "body", "leg_br", "leg_fr", "ear_r", "head", "ear_l"]

def render(coat, view="side", scale=14):
    px = G.build(coat)
    if view == "side":
        amin, amax, ymin, ymax, axis, face = -11, 6, 13, 25, 2, "west"
    else:
        amin, amax, ymin, ymax, axis, face = -5, 5, 13, 25, 0, "north"
    W, H = (amax - amin) * scale, (ymax - ymin) * scale
    canvas = [[(26, 26, 30, 255)] * W for _ in range(H)]
    for name in ORDER:
        (pxo, pyo, pzo), (ox, oy, oz) = PLACEMENT[name]
        u, v, w, h, d = G.BOXES[name]
        fx, fy, fw, fh = G.faces(u, v, w, h, d)[face]
        a0 = (pzo + oz) if axis == 2 else (pxo + ox)
        y0 = pyo + oy
        for j in range(int(fh * scale)):
            for i in range(int(fw * scale)):
                col = px[fy + j // scale][fx + i // scale]
                if len(col) == 4 and col[3] == 0:
                    continue
                cx = int((a0 - amin) * scale) + i
                cy = int((y0 - ymin) * scale) + j
                if 0 <= cx < W and 0 <= cy < H:
                    canvas[cy][cx] = tuple(col[:3]) + (255,)
    return canvas, W, H

def write_png(path, canvas, W, H):
    raw = bytearray()
    for row in canvas:
        raw.append(0)
        for p in row: raw += bytes(p)
    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag+data) & 0xFFFFFFFF)
    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", W, H, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(bytes(raw), 9))
    png += chunk(b"IEND", b"")
    pathlib.Path(path).write_bytes(png)

if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "model-preview.png"
    coats = ["ginger", "himalayan", "dutch_belt", "tortoiseshell", "agouti", "roan"]
    side = [render(c, "side") for c in coats]
    front = [render(c, "front") for c in coats[:3]]
    SW, SH = side[0][1], side[0][2]
    FW = front[0][1]
    GW, GH = SW * 3, SH * 2 + front[0][2]
    grid = [[(18, 18, 22, 255)] * GW for _ in range(GH)]
    for idx, (c, w, h) in enumerate(side):
        ox, oy = (idx % 3) * SW, (idx // 3) * SH
        for j in range(h):
            for i in range(w): grid[oy+j][ox+i] = c[j][i]
    for idx, (c, w, h) in enumerate(front):
        ox, oy = idx * FW, SH * 2
        for j in range(h):
            for i in range(w):
                if ox+i < GW: grid[oy+j][ox+i] = c[j][i]
    write_png(out, grid, GW, GH)
    print("side:", ", ".join(coats), "| front:", ", ".join(coats[:3]))
