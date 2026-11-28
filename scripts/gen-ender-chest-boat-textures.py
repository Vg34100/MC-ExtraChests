#!/usr/bin/env python3
"""Generate ender chest boat item and entity textures.

Usage: python scripts/gen-ender-chest-boat-textures.py <vanilla-textures-dir>

<vanilla-textures-dir> is assets/minecraft/textures extracted from a vanilla client
jar (needs item/*_boat.png, item/bamboo_raft.png, entity/chest_boat/*.png and
entity/chest/ender.png).

Items: vanilla boat + the mod's chest template pixel layout, recoloured with the
vanilla ender chest palette (same composition as the existing chest boat items).
Entities: vanilla chest boat texture with the chest cube faces repainted from the
vanilla ender chest texture.
"""
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / 'common/src/main/resources/assets/extrachests/textures'
BOATS = ['oak', 'spruce', 'birch', 'jungle', 'acacia', 'dark_oak', 'mangrove', 'cherry', 'pale_oak', 'bamboo']

# Spruce template colour -> ender chest palette colour (vanilla ender.png values).
ITEM_PALETTE = {
    0x373127: 0x192328,  # lid outline
    0x543e16: 0x34494b,  # lid shade / lid front edge
    0x614116: 0x3e524c,  # lid mid
    0x734f1e: 0x4b645c,  # lid light
    0x7e5620: 0x597163,  # lid highlight
    0x281e0b: 0x020e14,  # seams and dark outline
    0x45351a: 0x10232d,  # front body
    0x422f0b: 0x05151c,  # lower body outline
    0x473725: 0x082a2b,  # body detail
    0x684e1e: 0x74b76b,  # latch (green ender eye)
}
LATCH_LOWER = 0x3c6b60


def rgb(value):
    return (value >> 16) & 255, (value >> 8) & 255, value & 255


def ender_template(kind):
    src = Image.open(TEX / f'item/spruce_chest_{kind}_template.png').convert('RGBA')
    out = Image.new('RGBA', src.size, (0, 0, 0, 0))
    latch = None
    for y in range(src.height):
        for x in range(src.width):
            r, g, b, a = src.getpixel((x, y))
            if not a:
                continue
            key = (r << 16) | (g << 8) | b
            if key not in ITEM_PALETTE:
                raise SystemExit(f'unmapped template colour {key:06x} at {x},{y}')
            if key == 0x684e1e:
                latch = (x, y)
            out.putpixel((x, y), rgb(ITEM_PALETTE[key]) + (a,))
    if latch is None:
        raise SystemExit('template has no latch pixel')
    below = (latch[0], latch[1] + 1)
    if out.getpixel(below)[3]:
        out.putpixel(below, rgb(LATCH_LOWER) + (255,))
    return out


def resample(face, keep_x, keep_y):
    out = Image.new('RGBA', (len(keep_x), len(keep_y)))
    for ny, sy in enumerate(keep_y):
        for nx, sx in enumerate(keep_x):
            out.putpixel((nx, ny), face.getpixel((sx, sy)))
    return out


def drop(size, dropped):
    return [i for i in range(size) if i not in dropped]


def box_faces(u, v, w, h, d):
    """Cube UV rectangles (vanilla ModelPart.Cube layout)."""
    return {
        'down': (u + d, v, w, d), 'up': (u + d + w, v, w, d),
        'west': (u, v + d, d, h), 'north': (u + d, v + d, w, h),
        'east': (u + d + w, v + d, d, h), 'south': (u + d + w + d, v + d, w, h),
    }


def crop(img, rect):
    x, y, w, h = rect
    return img.crop((x, y, x + w, y + h))


# The chest block-entity model is y-up while the boat model is y-down (entity
# models are flipped), so top/bottom swap and side faces turn 180 degrees.
# The chest front (lock side) is +z (south) on the chest and -z (north) on the boat.
SIDE_MAP = {'south': 'north', 'north': 'south', 'east': 'east', 'west': 'west'}


def paint_box(dst, src, src_box, dst_box, keep_w, keep_h, keep_d):
    sf, df = box_faces(*src_box), box_faces(*dst_box)
    for s, d in SIDE_MAP.items():
        kx = keep_w if s in ('north', 'south') else keep_d
        face = resample(crop(src, sf[s]), kx, keep_h).rotate(180)
        dst.paste(face, df[d][:2])
    for s, d in (('up', 'down'), ('down', 'up')):
        face = resample(crop(src, sf[s]), keep_w, keep_d).rotate(180)
        dst.paste(face, df[d][:2])


def entity_texture(base, ender):
    out = base.copy()
    k14 = drop(14, {2, 11})
    # lid: 14x5x14 at (0,0) -> 12x4x12 at (0,59)
    paint_box(out, ender, (0, 0, 14, 5, 14), (0, 59, 12, 4, 12), k14, drop(5, {2}), k14)
    # body: 14x10x14 at (0,19) -> 12x8x12 at (0,76)
    paint_box(out, ender, (0, 19, 14, 10, 14), (0, 76, 12, 8, 12), k14, drop(10, {1, 8}), k14)
    # lock: 2x4x1 at (0,0) -> same size at (0,59)
    paint_box(out, ender, (0, 0, 2, 4, 1), (0, 59, 2, 4, 1), [0, 1], [0, 1, 2, 3], [0])
    return out


def main():
    if len(sys.argv) != 2:
        raise SystemExit(__doc__)
    vanilla = Path(sys.argv[1])
    ender = Image.open(vanilla / 'entity/chest/ender.png').convert('RGBA')
    templates = {'boat': ender_template('boat'), 'raft': ender_template('raft')}
    for boat in BOATS:
        raft = boat == 'bamboo'
        base = Image.open(vanilla / ('item/bamboo_raft.png' if raft else f'item/{boat}_boat.png')).convert('RGBA')
        base.alpha_composite(templates['raft' if raft else 'boat'])
        item_id = 'bamboo_raft_ender_chest' if raft else f'{boat}_ender_chest_boat'
        base.save(TEX / f'item/{item_id}.png')
        hull = Image.open(vanilla / f'entity/chest_boat/{boat}.png').convert('RGBA')
        entity_texture(hull, ender).save(TEX / f'entity/chest_boat/{boat}_ender.png')
        print('wrote', item_id)


if __name__ == '__main__':
    main()
