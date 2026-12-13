# Medieval Combat 2.0 — Professional Combat Overhaul

This branch begins a presentation and combat-feel overhaul while preserving the lightweight Forge 1.20.1 baseline.

## Implemented in this pass

- Full-body melee pose pass: torso rotation and lean, head counter-rotation, weapon-arm load/strike/recoil, off-hand bracing, and lower-body weight transfer.
- Weapon mass influences animation amplitude and the existing windup/recovery timing.
- Server-authoritative impact feedback at the confirmed contact point.
- Distinct impact presentation for cutting, blunt and piercing hits, with shield-block feedback.
- Hit particles and positional vanilla sound events are emitted by the server so nearby players receive consistent feedback.
- No mandatory animation or rendering dependency was added; this keeps the mod lightweight and avoids making mobile compatibility depend on GeckoLib or Player Animator.

## Important limits

This is not yet equivalent to Epic Fight. The current player model is still animated through Forge render-event pose adjustments; it is not a custom skeletal animation engine. Remote melee swing animation synchronization, per-bone keyframe clips, weapon trail geometry, camera motion, hit-stop, custom authored audio, and a full options screen remain future work.

The current blade sweep remains a sampled ray fan rather than continuous collision against a moving blade volume. Anatomy remains an approximation from entity bounds. Existing armor layers are simulated over vanilla armor pieces and are not independently wearable.

## Validation

GitHub Actions compilation is the first gate. A successful build does not prove that the animations, particles, sounds, touch layout, multiplayer behavior, or Zalith Launcher + MobileGlues compatibility work in-game. Those require client testing.
