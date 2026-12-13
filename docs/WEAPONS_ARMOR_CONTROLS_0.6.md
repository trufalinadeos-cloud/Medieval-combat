# Weapons, armor layers and guard controls — 0.6.0

## Weapon profiles
The longsword and a new warhammer now have separate provisional profiles:
- Mass, base damage, reach, estimated swing speed, balance point and knockback scale.
- Longsword: cutting side/overhead attacks, piercing thrust and blunt pommel strike.
- Warhammer: blunt damage for every attack direction, shorter reach, higher mass and stronger knockback.
- Server-side attack validation resolves the held weapon profile instead of accepting only the longsword.

The warhammer is registered in the Combat creative tab and has a simple 3D model using vanilla block textures.

## Layered armor
Vanilla armor materials are represented as combinations of approximate layers:
- Leather: padded protection.
- Chainmail: padded underlayer plus mail.
- Iron: padding, mail and iron plate.
- Diamond/netherite: padding, mail and hard plate.
- Gold: padding plus light plate.
- Turtle shell: padding plus shell.

Each layer contributes separately to cutting, piercing and blunt-energy transmission. This is a material simulation approximation: vanilla armor still occupies one equipment slot, so separate removable gambeson/mail/plate pieces and actual deformation are not implemented yet.

## Directional guard controls
Touch-mappable keybindings were added:
- G: left guard.
- H: right guard.
- B: high guard.
- N: front guard.
- M: release guard.

Existing attack controls remain Z/X/C/V. The HUD now shows both sets. Android launchers must map their virtual buttons to these keyboard keys. Native touch gesture recognition is not claimed.

## Remaining limitations
- Weapon mass and balance are estimates, not measured animation physics.
- The current hit detection still samples one ray and does not sweep a moving blade.
- Guard and shield coverage remain directional abstractions, not physical collision meshes.
- Armors are layered in the calculation, but the player cannot equip individual armor layers separately.
- Bow draw strength, projectile energy, crossbows, persistent injuries, full-body animation and AI remain future milestones.
- This build must be tested inside Minecraft, including Android/Zalith controls.
