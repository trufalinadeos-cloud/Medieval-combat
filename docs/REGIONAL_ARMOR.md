# Regional armor resolution (initial pass)

The combat resolver now reads equipped armor on the server and selects a profile for the anatomical region that was hit.

## Initial material profiles

- Leather: light protection, with substantial blunt-force transmission.
- Gold: low overall protection.
- Chainmail: strong against cuts, weak against blunt impacts, and limited against thrusts.
- Iron: stronger general protection, with some blunt-force mitigation.
- Diamond and netherite: strongest first-pass protection values.
- Turtle shell: a basic protective profile.
- Unknown modded armor materials: conservative fallback profile; no claim of exact material simulation.

## Approximate coverage

- Head: helmet slot.
- Neck: helmet and chest slots.
- Torso: chest slot.
- Arms: chest slot.
- Legs: leggings and boots slots.
- Hands: no vanilla armor coverage in this pass.
- Unknown region: no armor profile.

## Damage behavior

Cutting and piercing resistance from multiple covering pieces are combined multiplicatively. Blunt protection is treated separately: the profile preserves a configurable fraction of impact transmission, so armor does not make blunt attacks disappear.

## Limitations

This is not a physical armor simulation. Coverage is coarse, material values are provisional design parameters, and armor durability, gaps, padding layers, plate geometry, projectile penetration, and mod-specific armor APIs are not modeled yet. The profiles are applied only to Medieval Combat's custom attack resolver; ordinary Minecraft damage sources remain unchanged.
