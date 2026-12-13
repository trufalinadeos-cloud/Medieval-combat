# Ranged weapons — 0.8.0 first pass

## Longbow
- Adds a separate Longbow item using Minecraft's native bow charging, arrows and enchantments.
- Defines a provisional draw-force profile (95 lbf), weapon mass, projectile velocity multiplier and damage multiplier.
- Captures the charge fraction on release and applies an additional velocity/damage scale to the spawned arrow.
- Uses the native bow pull-state model as a visual placeholder.

## Crossbow
- Adds a separate Crossbow item using Minecraft's native loading, bolt/arrow and firing behavior.
- Uses the vanilla crossbow model and loading states.

## Limitations
- The longbow's force value is a gameplay profile, not a calibrated physical draw curve.
- Arrow scaling is applied after vanilla projectile creation; arrow type, enchantments and vanilla charge mechanics remain in use.
- No custom arrowheads, penetration simulation, armor deformation, bow limb animation or dedicated crossbow bolt physics yet.
- The model currently reuses vanilla bow/crossbow visuals.
- All ranged behavior requires in-game testing, especially draw/release ordering and multiplayer synchronization.
