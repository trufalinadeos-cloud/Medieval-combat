# Directional attack animation and longsword model

## Animation pass

- Added a short 12-tick attack animation state, triggered by mouse attacks and the four virtual-touch attack mappings.
- First-person rendering applies a direction-dependent pose to the main hand while the longsword is held.
- Third-person rendering applies a matching arm pose to the local player.
- The animation has a pullback, strike and recovery arc. It layers over vanilla rendering and does not replace the player model.

## Longsword model

- Replaced the flat handheld icon with a simple 3D item model.
- The silhouette uses a tapered double-edged blade, crossguard, leather grip and pommel.
- The palette is steel grey with muted bronze fittings and a dark leather handle.

## Limitations

- This is an initial procedural pose, not a full skeletal animation system.
- Other players do not yet receive synchronized custom animation state; remote-player poses remain vanilla.
- The first-person pose is local to the client.
- The model and texture need visual inspection in Minecraft at normal hand scale and in the inventory.
- No scabbard, alternate grips, weapon-specific combos or animation cancel windows yet.
