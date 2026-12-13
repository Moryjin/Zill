"""Generate Matte Stealth geometric Zill (ظل) icon assets across all Android & Web targets.

Design: Two overlapping matte geometric monoliths casting a protective eclipse shadow
with a crisp Spectral Teal (#2DD4BF) signal accent on #080A0E Obsidian.
All foreground geometry sits strictly inside the Android 66% adaptive safe zone.
"""

from __future__ import annotations

from pathlib import Path
from PIL import Image, ImageChops, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
APP_RES = ROOT / "app" / "src" / "main" / "res"
CORE_UI_RES = ROOT / "core" / "ui" / "src" / "main" / "res"
WEB_ASSETS = ROOT / "website" / "assets"

S = 2048  # 2x supersampled master canvas -> downsampled via LANCZOS

BG_OBSIDIAN = (8, 10, 14, 255)          # #080A0E
SHADOW_MONOLITH = (28, 36, 52, 255)     # #1C2434
PLATINUM_FRONT = (243, 244, 246, 255)   # #F3F4F6
SPECTRAL_TEAL = (45, 212, 191, 255)     # #2DD4BF
RIM_HAIRLINE = (255, 255, 255, 22)


def make_background(size: int) -> Image.Image:
    """Pure matte obsidian background (#080A0E) with ultra-subtle radial depth."""
    img = Image.new("RGBA", (size, size), BG_OBSIDIAN)
    draw = ImageDraw.Draw(img)
    # Subtle geometric concentric framing ring
    r = int(size * 0.41)
    cx = cy = size // 2
    draw.ellipse([cx - r, cy - r, cx + r, cy + r], outline=(255, 255, 255, 10), width=max(2, size // 512))
    return img


def draw_zill_geometry(size: int, scale: float = 1.0, monochrome: bool = False) -> Image.Image:
    """Render the geometric Zill eclipse-monolith emblem on a transparent canvas."""
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    cx = size * 0.5
    cy = size * 0.5
    u = size * 0.001 * scale  # 1u = 0.1% of canvas

    # Back shadow monolith (shifted bottom-left to cast a crisp eclipse shadow)
    back_box = [
        cx - 245 * u,
        cy - 170 * u,
        cx + 125 * u,
        cy + 200 * u,
    ]
    back_r = int(round(88 * u))

    # Front platinum speech-shield monolith (shifted top-right)
    front_box = [
        cx - 125 * u,
        cy - 235 * u,
        cx + 245 * u,
        cy + 135 * u,
    ]
    front_r = int(round(88 * u))

    # Inner circular eclipse cutout centered inside front monolith
    cut_cx = cx + 52 * u
    cut_cy = cy - 52 * u
    cut_r = 108 * u
    cut_box = [cut_cx - cut_r, cut_cy - cut_r, cut_cx + cut_r, cut_cy + cut_r]

    # Spectral Teal signal beacon dot tucked cleanly in the lower-right corner
    dot_cx = cx + 178 * u
    dot_cy = cy + 178 * u
    dot_r = 46 * u
    dot_box = [dot_cx - dot_r, dot_cy - dot_r, dot_cx + dot_r, dot_cy + dot_r]

    if monochrome:
        m = Image.new("L", (size, size), 0)
        d = ImageDraw.Draw(m)
        # Back silhouette outline + solid front monolith minus cutout + beacon dot
        d.rounded_rectangle(back_box, radius=back_r, outline=255, width=int(round(34 * u)))
        d.rounded_rectangle(front_box, radius=front_r, fill=255)
        cut_m = Image.new("L", (size, size), 0)
        ImageDraw.Draw(cut_m).ellipse(cut_box, fill=255)
        m = ImageChops.subtract(m, cut_m)
        ImageDraw.Draw(m).ellipse(dot_box, fill=255)
        out = Image.new("RGBA", (size, size), (255, 255, 255, 0))
        out.putalpha(m)
        return out

    # Full-color matte composition
    d = ImageDraw.Draw(canvas)
    d.rounded_rectangle(back_box, radius=back_r, fill=SHADOW_MONOLITH, outline=RIM_HAIRLINE, width=max(2, int(round(4 * u))))

    # Render front monolith with transparent eclipse cutout
    front_mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(front_mask).rounded_rectangle(front_box, radius=front_r, fill=255)
    cut_mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(cut_mask).ellipse(cut_box, fill=255)
    front_final_mask = ImageChops.subtract(front_mask, cut_mask)

    front_layer = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    front_fill = Image.new("RGBA", (size, size), PLATINUM_FRONT)
    front_layer.paste(front_fill, (0, 0), front_final_mask)
    canvas = Image.alpha_composite(canvas, front_layer)

    # Dark obsidian eclipse core inside the cutout for crisp depth over back monolith
    core_layer = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    ImageDraw.Draw(core_layer).ellipse(cut_box, fill=BG_OBSIDIAN)
    canvas = Image.alpha_composite(canvas, core_layer)

    # Spectral Teal signal beacon dot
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
    # Adaptive foreground strictly inside Android 66% safe zone
    fg_adaptive_hi = draw_zill_geometry(S, scale=0.88, monochrome=False)
    # Full square / web icon uses bolder 1.18 scale
    fg_full_hi = draw_zill_geometry(S, scale=1.18, monochrome=False)
    icon_full_hi = Image.alpha_composite(bg_hi, fg_full_hi)
    mono_hi = draw_zill_geometry(S, scale=0.88, monochrome=True)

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
    brand_rounded.paste(brand_512, (0, 0), make_rounded_mask(512, 116))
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

    print("Generated all Zill (ظل) Android adaptive, mipmap, splash, and web icons successfully!")


if __name__ == "__main__":
    main()
