"""Render the guinea pig's side profile from the model's own box definitions,
sampling the real texture. Verifies UV rects land on the right faces."""
import sys, zlib, struct, pathlib
sys.path.insert(0, str(pathlib.Path(__file__).parent))
import generate_textures as G

# (name, texOffs u,v, size w,h,d, origin x,y,z from addBox, pose offset x,y,z)
PARTS = [
    ("body",  0,  0, 6,5,10, -3,-5,-5,   0, 21, 0),
    ("head", 32,  0, 5,5,5,  -2.5,-3.5,-5, 0, 19.5, -5),
    ("ear_l",52,  0, 2,2,1,   0.5,-5.5,-2, 0, 19.5, -5),
    ("leg_fl",0, 16, 2,3,2,  -1,0,-1,     2, 21, -3),
    ("leg_fr",10,16, 2,3,2,  -1,0,-1,    -2, 21, -3),
    ("leg_bl",20,16, 2,3,2,  -1,0,-1,     2, 21,  3),
    ("leg_br",30,16, 2,3,2,  -1,0,-1,    -2, 21,  3),
]

def west_face_uv(u, v, w, h, d):
    """Minecraft box unwrap: west (-X) face sits at (u+d+w, v+d), size (d,h)."""
    return (u + d + w, v + d, d, h)

def render(coat, scale=14):
    px = G.build(coat)
    zmin, zmax, ymin, ymax = -11, 6, 13, 25
    W = (zmax - zmin) * scale
    H = (ymax - ymin) * scale
    canvas = [[(26, 26, 30, 255)] * W for _ in range(H)]

    # Draw far legs first, then body, then head/ears.
    order = ["leg_bl", "leg_fl", "body", "leg_br", "leg_fr", "head", "ear_l"]
    for name in order:
        p = next(x for x in PARTS if x[0] == name)
        _, u, v, w, h, d, ox, oy, oz, px_, py_, pz_ = p
        fu, fv, fw, fh = west_face_uv(u, v, w, h, d)
        z0 = pz_ + oz          # world z start
        y0 = py_ + oy          # world y start (model space, y grows downward)
        for j in range(int(fh * scale)):
            for i in range(int(fw * scale)):
                su, sv = fu + i // scale, fv + j // scale
                if sv >= G.HEIGHT or su >= G.WIDTH:
                    continue
                col = px[sv][su]
                if len(col) == 4 and col[3] == 0:
                    continue
                cx = int((z0 - zmin) * scale) + i
                cy = int((y0 - ymin) * scale) + j
                if 0 <= cx < W and 0 <= cy < H:
                    canvas[cy][cx] = tuple(col[:3]) + (255,)
    return canvas, W, H

def write_png(path, canvas, W, H):
    raw = bytearray()
    for row in canvas:
        raw.append(0)
        for p in row:
            raw += bytes(p)
    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)
    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", W, H, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(bytes(raw), 9))
    png += chunk(b"IEND", b"")
    pathlib.Path(path).write_bytes(png)

coats = ["ginger", "himalayan", "dutch_belt", "tortoiseshell"]
tiles = [render(c) for c in coats]
W, H = tiles[0][1], tiles[0][2]
GW, GH = W * 2, H * 2
grid = [[(18, 18, 22, 255)] * GW for _ in range(GH)]
for idx, (canvas, w, h) in enumerate(tiles):
    ox, oy = (idx % 2) * W, (idx // 2) * H
    for j in range(h):
        for i in range(w):
            grid[oy + j][ox + i] = canvas[j][i]
write_png('model-preview.png', grid, GW, GH)
print("rendered:", ", ".join(coats))
