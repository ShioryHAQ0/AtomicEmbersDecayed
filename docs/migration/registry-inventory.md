# Registry migration inventory

This inventory was recovered from the Atomic Embers 1.12.2 constructors and registration code.
It is a source-of-truth checklist, not an assertion that the listed content is already implemented.

## Compatibility rules

- Keep every legacy registry path unless a later design decision explicitly replaces it.
- No missing-mapping remaps and no legacy-world migration are provided.
- Fluid IDs are the old fluid names (`uranium`, `red_salt`, and so on), not their texture names.
- Design override: do not register the legacy `atomicembers:uranium` fluid family. Embers 1.4.7
  already owns `embers:molten_uranium`; all runtime properties and integrations must use it.
  During the recipe migration, add an explicit Melter recipe converting one Uraninite into 20 mB
  of `embers:molten_uranium`. Uraninite deliberately belongs only to `forge:raw_materials`, not
  `forge:raw_materials/uranium`, so Embers' generic uranium raw-material recipe does not match it.
- Each fluid block uses the same path as its fluid.
- `heat_dial` is registered by Atomic Embers only when Aetherworks is absent. With Aetherworks
  present, recipes and integration resolve the public Aetherworks heat dial instead.
- Block items use the same path as their corresponding block.
- `rtg_bottom` and `rtg_top` are BlockEntity type IDs; the placed block/item remains `rtg`.

The machine implementation should consume these constants from `ContentIds` rather than repeat
registry path literals.

## Counts recovered from 1.12.2

| Registry/content family | Count | Notes |
| --- | ---: | --- |
| Fluids | 8 | All had buckets and matching fluid blocks |
| Blocks | 23 | Includes 8 fluid blocks and conditional `heat_dial` |
| Standalone items | 33 | Excludes block items and fluid buckets |
| TileEntity IDs | 8 | To become BlockEntity types |
| Mob effects | 1 | `radiation_ward` |

The exact paths are encoded in `ContentIds.java`, where compilation and tests can consume them.

## 2.0 additions

The redesigned centrifuge adds these paths:

- Block and item: `centrifuge_core`
- BlockEntity type: `centrifuge_core`
- Recipe type and serializer: `centrifuging`

These are new IDs and do not alias the original Embers Mixer Centrifuge registrations.

## Registration implementation order

1. Plain materials and decorative blocks.
2. Fluid types, source/flowing fluids, liquid blocks, and buckets as one atomic registration unit.
3. Tags and material tiers, then tools and special items.
4. Machine blocks and BlockEntity types.
5. Mob effects, menus, recipe types, and serializers.
6. Creative tab population after all suppliers exist.
7. Data generation for models, block states, loot, tags, recipes, and language files.

Registering empty placeholder gameplay objects is intentionally avoided: special tools, radioactive
items, fluids, and machine blocks require their final class contracts and should not briefly behave
as generic `Item` or `Block` instances.
