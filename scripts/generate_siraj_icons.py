"""Generate Obsidian Eclipse Zill (ظل) icon assets across all Android & Web targets.

Design: Brushed-platinum lunar crescent casting a precision obsidian eclipse shadow,
accented by a pinpoint Spectral Teal (#2DD4BF) beacon glint on #07090D Obsidian.
All foreground geometry sits strictly inside the Android 66% adaptive safe zone.
"""

from __future__ import annotations

from pathlib import Path
from PIL import Image, ImageChops, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
APP_RES = ROOT / "app" / "src" / "main" / "res"
CORE_UI_RES = ROOT / "core" / "ui" / "src" / "main" / "res"
WEB_ASSETS = ROOT / "website" / "assets"

S = 2048  # 2x supersampled master canvas -> downsampled via LANCZOS

BG_TOP = (18, 25, 38)           # #121926
BG_BOTTOM = (7, 9, 13)          # #07090D
PLATINUM_TOP = (248, 250, 252)  # #F8FAFC
PLATINUM_BOT = (203, 213, 225)  # #CBD5E1
SPECTRAL_TEAL = (45, 212, 191, 255)  # #2DD4BF


def make_vertical_gradient(size: int, top_rgb: tuple[int, int, int], bot_rgb: tuple[int, int, int]) -> Image.Image:
    grad = Image.new("RGBA", (1, size))
    px = grad.load()
    for y in range(size):
        t = y / max(1, size - 1)
        r = int(top_rgb[0] + (bot_rgb[0] - top_rgb[0]) * t)
        g = int(top_rgb[1] + (bot_rgb[1] - top_rgb[1]) * t)
        b = int(top_rgb[2] + (bot_rgb[2] - top_rgb[2]) * t)
        px[0, y] = (r, g, b, 255)
    return grad.resize((size, size), Image.Resampling.BILINEAR)


def make_background(size: int) -> Image.Image:
    """Deep layered Obsidian Eclipse backdrop with soft upper-right teal atmospheric whisper."""
    img = make_vertical_gradient(size, BG_TOP, BG_BOTTOM)
    glow = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(glow)
    gx, gy = int(size * 0.62), int(size * 0.36)
    gr = int(size * 0.34)
    d.ellipse([gx - gr, gy - gr, gx + gr, gy + gr], fill=(45, 212, 191, 46))
    glow = glow.filter(ImageFilter.GaussianBlur(radius=size * 0.14))
    img = Image.alpha_composite(img, glow)
    return img


def draw_eclipse_mark(size: int, scale: float = 1.0, monochrome: bool = False) -> Image.Image:
    """Render the Obsidian Eclipse crescent + Spectral Teal beacon on a transparent canvas."""
    cx = size * 0.50
    cy = size * 0.50
    r = size * 0.255 * scale

    outer_box = [cx - r, cy - r, cx + r, cy + r]
    cut_cx = cx + r * 0.36
    cut_cy = cy - r * 0.17
    cut_r = r * 0.85
    cut_box = [cut_cx - cut_r, cut_cy - cut_r, cut_cx + cut_r, cut_cy + cut_r]

    dot_cx = cx + r * 0.56
    dot_cy = cy - r * 0.38
    dot_r = r * 0.205
    dot_box = [dot_cx - dot_r, dot_cy - dot_r, dot_cx + dot_r, dot_cy + dot_r]

    # Crescent mask = outer circle minus offset eclipse disc
    outer_m = Image.new("L", (size, size), 0)
    ImageDraw.Draw(outer_m).ellipse(outer_box, fill=255)
    cut_m = Image.new("L", (size, size), 0)
    ImageDraw.Draw(cut_m).ellipse(cut_box, fill=255)
    crescent_m = ImageChops.subtract(outer_m, cut_m)

    if monochrome:
        m = crescent_m.copy()
        ImageDraw.Draw(m).ellipse(dot_box, fill=255)
        out = Image.new("RGBA", (size, size), (255, 255, 255, 0))
        out.putalpha(m)
        return out

    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))

    # Subtle teal corona glow behind the beacon
    corona = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    cr = dot_r * 3.4
    ImageDraw.Draw(corona).ellipse(
        [dot_cx - cr, dot_cy - cr, dot_cx + cr, dot_cy + cr],
        fill=(45, 212, 191, 92),
    )
    corona = corona.filter(ImageFilter.GaussianBlur(radius=dot_r * 1.4))
    canvas = Image.alpha_composite(canvas, corona)

    # Brushed-platinum vertical gradient clipped to crescent mask
    platinum_fill = make_vertical_gradient(size, PLATINUM_TOP, PLATINUM_BOT)
    crescent_layer = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    crescent_layer.paste(platinum_fill, (0, 0), crescent_m)
    canvas = Image.alpha_composite(canvas, crescent_layer)

    # Pinpoint Spectral Teal E2EE starlight beacon
    dot_layer = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    ImageDraw.Draw(dot_layer).ellipse(dot_box, fill=SPECTRAL_TEAL)
    canvas = Image.alpha_composite(canvas, dot_layer)

    return canvas


def make_circle_mask(size: int) -> Image.Image:
    m = Image.new("L", (size, size), 0)
    ImageDraw.Draw(m).ellipse([0, 0, size - 1, size - 1], fill=255)
    return m


def make_rounded_mask(size: int, radius: int) -> Image.Image:
    m = Image.new("L", (size, size), 0)
    ImageDraw.Draw(m).rounded_rectangle([0, 0, size - 1, size - 1], radius=radius, fill=255)
    return m


def main() -> None:
    WEB_ASSETS.mkdir(parents=True, exist_ok=True)
    nodpi_app = APP_RES / "drawable-nodpi"
    nodpi_ui = CORE_UI_RES / "drawable-nodpi"
    nodpi_app.mkdir(parents=True, exist_ok=True)
    nodpi_ui.mkdir(parents=True, exist_ok=True)

    bg_hi = make_background(S)
    fg_adaptive_hi = draw_eclipse_mark(S, scale=0.92, monochrome=False)
    fg_full_hi = draw_eclipse_mark(S, scale=1.22, monochrome=False)
    icon_full_hi = Image.alpha_composite(bg_hi, fg_full_hi)
    mono_hi = draw_eclipse_mark(S, scale=0.92, monochrome=True)

    # 1. Android adaptive layers (432px nodpi)
    bg_hi.resize((432, 432), Image.Resampling.LANCZOS).convert("RGB").save(
        nodpi_app / "ic_launcher_background.png", "PNG", optimize=True
    )
    fg_adaptive_hi.resize((432, 432), Image.Resampling.LANCZOS).save(
        nodpi_app / "ic_launcher_foreground.png", "PNG", optimize=True
    )
    mono_hi.resize((432, 432), Image.Resampling.LANCZOS).save(
        nodpi_app / "ic_launcher_monochrome.png", "PNG", optimize=True
    )

    # 2. Brand & Splash icons (512px)
    brand_512 = icon_full_hi.resize((512, 512), Image.Resampling.LANCZOS)
    brand_rounded = Image.new("RGBA", (512, 512), (0, 0, 0, 0))
    brand_rounded.paste(brand_512, (0, 0), make_rounded_mask(512, 118))
    brand_rounded.save(nodpi_app / "siraj_brand_icon.png", "PNG", optimize=True)
    brand_rounded.save(nodpi_ui / "siraj_brand_icon.png", "PNG", optimize=True)
    brand_rounded.save(WEB_ASSETS / "icon.png", "PNG", optimize=True)

    fg_full_hi.resize((512, 512), Image.Resampling.LANCZOS).save(
        nodpi_app / "splash_icon.png", "PNG", optimize=True
    )

    # 3. Legacy Android mipmap densities (square + round)
    densities = {
        "mipmap-mdpi": 48,
        "mipmap-hdpi": 72,
        "mipmap-xhdpi": 96,
        "mipmap-xxhdpi": 144,
        "mipmap-xxxhdpi": 192,
    }
    for folder, px in densities.items():
        d = APP_RES / folder
        d.mkdir(parents=True, exist_ok=True)
        sq = icon_full_hi.resize((px, px), Image.Resampling.LANCZOS)
        sq_out = Image.new("RGBA", (px, px), (0, 0, 0, 0))
        sq_out.paste(sq, (0, 0), make_rounded_mask(px, max(8, int(px * 0.22))))
        sq_out.save(d / "ic_launcher.png", "PNG", optimize=True)

        rd_out = Image.new("RGBA", (px, px), (0, 0, 0, 0))
        rd_out.paste(sq, (0, 0), make_circle_mask(px))
        rd_out.save(d / "ic_launcher_round.png", "PNG", optimize=True)

    print("Generated all Obsidian Eclipse Zill (ظل) Android & Web icons successfully!")


if __name__ == "__main__":
    main()
