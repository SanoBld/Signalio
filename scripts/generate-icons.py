# Régénère assets/logo + icônes desktop/Android/fastlane.
# Style Google Workspace 2026 : glyphe seul (sans tuile), aplats francs bleu / vert / jaune,
# fondus doux lavande / ciel / rose aux extrémités, bouts arrondis, pas d'ombre.
# Dépendances : pip install cairosvg pillow
# Usage : python3 scripts/generate-icons.py   (depuis la racine du dépôt)
import io, os
import cairosvg
from PIL import Image

BLUE, LAV = "#3086FF", "#A9A6FF"
GREEN, SKY = "#10B75B", "#7CC8FF"
AMBER, YELLOW, PINK = "#F7A400", "#FFD010", "#FFB3D6"

def grad(i, x0, y0, x1, y1, stops):
    s = "".join(f'<stop offset="{o}" stop-color="{c}"/>' for o, c in stops)
    return f'<linearGradient id="{i}" gradientUnits="userSpaceOnUse" x1="{x0}" y1="{y0}" x2="{x1}" y2="{y1}">{s}</linearGradient>'

SVG = f'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108">
<defs>
{grad("b", 25, 60, 83, 38, [(0, BLUE), (0.5, BLUE), (1, LAV)])}
{grad("g", 36, 70, 72, 52, [(0, GREEN), (0.55, GREEN), (1, SKY)])}
{grad("y", 46, 82, 62, 64, [(0, AMBER), (0.45, YELLOW), (1, PINK)])}
</defs>
<path d="M25.01,49.01 A41,41 0 0 1 82.99,49.01" fill="none" stroke="url(#b)" stroke-width="11" stroke-linecap="round"/>
<path d="M35.62,59.62 A26,26 0 0 1 72.38,59.62" fill="none" stroke="url(#g)" stroke-width="11" stroke-linecap="round"/>
<path d="M54,78 L45.16,69.16 A12.5,12.5 0 0 1 62.84,69.16 Z" fill="url(#y)" stroke="url(#y)" stroke-width="6" stroke-linejoin="round"/>
</svg>'''

BIG = 4320  # 40 px / unité
def render():
    return Image.open(io.BytesIO(cairosvg.svg2png(bytestring=SVG.encode(), output_width=BIG, output_height=BIG))).convert("RGBA")

def fit(glyph, size, fill=0.78):
    """Glyphe recadré, centré, occupant `fill` de la largeur du canevas."""
    g = glyph.crop(glyph.getbbox())
    k = fill * size / max(g.size)
    g = g.resize((max(1, round(g.width * k)), max(1, round(g.height * k))), Image.LANCZOS)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.alpha_composite(g, ((size - g.width) // 2, (size - g.height) // 2))
    return out

def save(img, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)

glyph = render()
save(fit(glyph, 1024, 0.80), "assets/logo/signalio-logo.png")
save(fit(glyph, 1024, 0.80), "fastlane/metadata/android/en-US/images/icon.png")
save(fit(glyph, 512, 0.84), "desktopApp/src/jvmMain/resources/icons/signalio.png")
big = fit(glyph, 1024, 0.84)
big.save("desktopApp/src/jvmMain/resources/icons/signalio.ico", sizes=[(16, 16), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)])
big.save("desktopApp/src/jvmMain/resources/icons/signalio.icns")
for d, px in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
    for n in ("ic_launcher", "ic_launcher_round"):
        save(fit(glyph, px, 0.84), f"androidApp/src/main/res/mipmap-{d}/{n}.png")
print("ok")
