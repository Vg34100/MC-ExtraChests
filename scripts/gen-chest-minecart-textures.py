#!/usr/bin/env python3
"""Generate the chest minecart item icons (wood chests + ender chest).

Usage: python scripts/gen-chest-minecart-textures.py <vanilla-textures-dir>

<vanilla-textures-dir> is assets/minecraft/textures extracted from a vanilla client
jar (needs item/chest_minecart.png, entity/chest/normal.png and entity/chest/ender.png).

Each icon is vanilla's chest minecart icon with only the chest pixels recoloured.
Every oak chest colour in the icon is looked up in vanilla's oak chest texture
(normal.png); the colour found at the same texels of the target chest texture (this
mod's entity/chest/<wood>.png, or vanilla's ender.png) replaces it. The cart and the
grey latch pixels stay vanilla.
"""
import sys
from collections import Counter
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / 'common/src/main/resources/assets/extrachests/textures'
WOODS = ['spruce', 'birch', 'jungle', 'acacia', 'dark_oak', 'mangrove', 'cherry',
         'pale_oak', 'bamboo', 'crimson', 'warped']


def is_chest_pixel(rgb):
    """Oak chest pixels are brown/orange; the cart and the latch are neutral grey."""
    r, g, b = rgb
    return r - b >= 14


def nearest(colour, candidates):
    return min(candidates, key=lambda c: sum((a - b) ** 2 for a, b in zip(colour, c)))


def palette_map(icon, oak, target):
    """Map each oak colour used by the icon to the target texture's colour at the same texels."""
    texels = {}
    for y in range(oak.height):
        for x in range(oak.width):
            r, g, b, a = oak.getpixel((x, y))
            if a:
                texels.setdefault((r, g, b), []).append((x, y))
    mapping = {}
    for colour in {p[:3] for p in icon.getdata() if p[3] and is_chest_pixel(p[:3])}:
        source = colour if colour in texels else nearest(colour, texels)
        votes = Counter(target.getpixel(xy)[:3] for xy in texels[source] if target.getpixel(xy)[3])
        replacement = votes.most_common(1)[0][0]
        if source != colour:
            # Keep the icon's own shading offset from the closest oak texture colour.
            replacement = tuple(max(0, min(255, c + (o - s)))
                                for c, o, s in zip(replacement, colour, source))
        mapping[colour] = replacement
    return mapping


def recolour(icon, mapping):
    out = icon.copy()
    for y in range(icon.height):
        for x in range(icon.width):
            r, g, b, a = icon.getpixel((x, y))
            if a and (r, g, b) in mapping:
                out.putpixel((x, y), mapping[(r, g, b)] + (a,))
    return out


def main():
    if len(sys.argv) != 2:
        raise SystemExit(__doc__)
    vanilla = Path(sys.argv[1])
    icon = Image.open(vanilla / 'item/chest_minecart.png').convert('RGBA')
    oak = Image.open(vanilla / 'entity/chest/normal.png').convert('RGBA')
    targets = {f'{wood}_chest_minecart': TEX / f'entity/chest/{wood}.png' for wood in WOODS}
    targets['ender_chest_minecart'] = vanilla / 'entity/chest/ender.png'
    for item_id, path in targets.items():
        target = Image.open(path).convert('RGBA')
        recolour(icon, palette_map(icon, oak, target)).save(TEX / f'item/{item_id}.png')
        print('wrote', item_id)


if __name__ == '__main__':
    main()
