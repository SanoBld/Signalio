# Régénère assets/logo + icônes desktop/Android/fastlane (Pillow).
# Style : aplats Google Workspace (dégradés doux bleu / vert / jaune), pas d'ombre.
# Usage : python3 scripts/generate-icons.py   (depuis la racine du dépôt)
import math, os
from PIL import Image, ImageDraw, ImageChops

S = 4096                     # canevas de travail (sur-échantillonné)
BG = (246, 249, 254, 255)    # fond de la tuile
BLUE = ((66, 133, 244), (138, 180, 248))
GREEN = ((52, 168, 83), (129, 201, 149))
YELLOW = ((251, 188, 4), (253, 214, 99))
CX, CY = 54 / 108, 78 / 108  # centre des arcs (repère 108 du vecteur Android)
K = S / 108 * (108 / 108)

def gradient(c0, c1, box):
    x0, y0, x1, y1 = box
    g = Image.new("RGBA", (S, S))
    px = g.load()
    dx, dy = x1 - x0, y1 - y0
    d2 = dx * dx + dy * dy
    for y in range(0, S, 4):
        for x in range(0, S, 4):
            t = max(0, min(1, ((x - x0) * dx + (y - y0) * dy) / d2))
            col = tuple(int(c0[i] + (c1[i] - c0[i]) * t) for i in range(3)) + (255,)
            for yy in range(y, y + 4):
                for xx in range(x, x + 4):
                    px[xx, yy] = col
    return g

def pt(r, a):
    return (CX * S + r * K * math.cos(math.radians(a)), CY * S - r * K * math.sin(math.radians(a)))

def band_mask(r, w):
    """Arc de 90° (45°→135°) d'épaisseur w centré sur le rayon r, bouts ronds."""
    m = Image.new("L", (S, S), 0)
    d = ImageDraw.Draw(m)
    ro, ri = r + w / 2, r - w / 2
    pts = [pt(ro, a / 4) for a in range(180, 541)]
    pts = [pt(ro, a / 4) for a in range(45 * 4, 135 * 4 + 1)]
    pts += [pt(ri, a / 4) for a in range(135 * 4, 45 * 4 - 1, -1)]
    d.polygon(pts, fill=255)
    rr = w * K / 2
    for a in (45, 135):
        x, y = pt(r, a)
        d.ellipse((x - rr, y - rr, x + rr, y + rr), fill=255)
    return m

def tip_mask():
    """Secteur 90° pointe en bas, coins arrondis (rayon 3)."""
    m = Image.new("L", (S, S), 0)
    d = ImageDraw.Draw(m)
    j = 3.0
    R = 10.6 - j
    ax, ay = CX * S, (78 - j * math.sqrt(2)) / 108 * S
    pts = [(ax, ay)]
    for a in range(45 * 4, 135 * 4 + 1):
        t = math.radians(a / 4)
        pts.append((ax + R * K * math.cos(t), ay - R * K * math.sin(t)))
    d.polygon(pts, fill=255)
    rr = j * K
    for i in range(len(pts)):
        x0, y0 = pts[i]; x1, y1 = pts[(i + 1) % len(pts)]
        n = max(1, int(math.hypot(x1 - x0, y1 - y0) / (rr / 3)))
        for k in range(n + 1):
            x, y = x0 + (x1 - x0) * k / n, y0 + (y1 - y0) * k / n
            d.ellipse((x - rr, y - rr, x + rr, y + rr), fill=255)
    return m

def glyph():
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    for (c0, c1), r, w in ((BLUE, 40, 10), (GREEN, 26, 10)):
        box = (CX * S - r * K, CY * S - r * K, CX * S + r * K, CY * S)
        img.paste(gradient(c0, c1, (box[0], box[3], box[2], box[1])), (0, 0), band_mask(r, w))
    box = (CX * S - 10 * K, CY * S + 2 * K, CX * S + 10 * K, CY * S - 10 * K)
    img.paste(gradient(*YELLOW, box), (0, 0), tip_mask())
    return img

def squircle(size, radius_ratio=0.225):
    m = Image.new("L", (S, S), 0)
    ImageDraw.Draw(m).rounded_rectangle((0, 0, S - 1, S - 1), radius=int(S * radius_ratio), fill=255)
    return m

def tile(glyph_img, shape="square"):
    base = Image.new("RGBA", (S, S), BG)
    # le glyphe occupe ~58 % de la tuile : on le recadre/centre
    bbox = glyph_img.getbbox()
    g = glyph_img.crop(bbox)
    scale = 0.60 * S / max(g.size)
    g = g.resize((int(g.width * scale), int(g.height * scale)), Image.LANCZOS)
    base.alpha_composite(g, ((S - g.width) // 2, (S - g.height) // 2))
    if shape == "round":
        m = Image.new("L", (S, S), 0); ImageDraw.Draw(m).ellipse((0, 0, S - 1, S - 1), fill=255)
    else:
        m = squircle(S)
    out = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    out.paste(base, (0, 0), m)
    return out

def save(img, path, size):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.resize((size, size), Image.LANCZOS).save(path)

g = glyph()
sq, rd = tile(g), tile(g, "round")
save(sq, "assets/logo/signalio-logo.png", 1024)
save(sq, "fastlane/metadata/android/en-US/images/icon.png", 1024)
save(sq, "desktopApp/src/jvmMain/resources/icons/signalio.png", 512)
big = sq.resize((1024, 1024), Image.LANCZOS)
big.save("desktopApp/src/jvmMain/resources/icons/signalio.ico", sizes=[(16, 16), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)])
big.save("desktopApp/src/jvmMain/resources/icons/signalio.icns")
for d, px in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
    save(sq, f"androidApp/src/main/res/mipmap-{d}/ic_launcher.png", px)
    save(rd, f"androidApp/src/main/res/mipmap-{d}/ic_launcher_round.png", px)
print("ok")
