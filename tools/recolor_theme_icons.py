"""Recolor the NadiaRecipes pot icon for the five current themes.

Generates splash and launcher icons from the base (spice/terracotta) splash
icon, shifting the colored areas to each theme's palette while keeping the
cream pot untouched. Run by CI before building the APK.
"""
import colorsys
from pathlib import Path

from PIL import Image

RES = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "res"
BASE = RES / "drawable-nodpi" / "splash_icon_terracotta.png"

# Resource suffix -> (primary hue, steam hue, value scale, saturation scale)
THEMES = {
    "terracotta": (22, 42, 1.00, 1.05),    # Spice Market
    "sage": (192, 12, 1.02, 0.92),         # Alexandria Balcony
    "espresso": (262, 42, 0.52, 1.05),     # Rooftop Lantern
    "lavender": (335, 95, 1.07, 0.72),     # Morning Jasmine
    "emerald": (222, 178, 0.98, 1.05),     # Fayoum Blue Pottery
}
LAUNCHER_SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}


def recolor(base, primary, secondary, value_scale, saturation_scale):
    im = base.copy()
    px = im.load()
    width, height = im.size
    for y in range(height):
        for x in range(width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            hue, sat, val = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if sat < 0.16:
                continue  # keep the cream pot and whites
            is_steam = 0.075 <= hue <= 0.17 and val > 0.75
            target = (secondary if is_steam else primary) / 360
            new_hue = (target + (hue - 0.05) * 0.18) % 1.0
            new_sat = min(1.0, sat * saturation_scale)
            new_val = val if is_steam else min(1.0, val * value_scale)
            nr, ng, nb = colorsys.hsv_to_rgb(new_hue, new_sat, new_val)
            px[x, y] = (round(nr * 255), round(ng * 255), round(nb * 255), a)
    return im


def main():
    base = Image.open(BASE).convert("RGBA")
    for name, (primary, secondary, value_scale, saturation_scale) in THEMES.items():
        icon = recolor(base, primary, secondary, value_scale, saturation_scale)
        icon.save(RES / "drawable-nodpi" / f"splash_icon_{name}.png")
        for dpi, size in LAUNCHER_SIZES.items():
            icon.resize((size, size), Image.LANCZOS).save(
                RES / f"mipmap-{dpi}" / f"ic_launcher_{name}.png"
            )
        print(f"recolored {name}")


if __name__ == "__main__":
    main()
