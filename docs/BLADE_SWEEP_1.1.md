# Directional blade contact — 1.1.0

- Replaces the single center-ray melee query with multiple server-side samples.
- Side cuts sample a horizontal arc; overhead attacks sample a vertical arc; thrusts remain narrow; neutral strikes use a small frontal fan.
- Each sample is clipped against solid blocks so a target behind a wall is not selected.
- The nearest valid living target among the samples is selected for the existing regional damage resolver.

Limitations:
- This is a ray-fan approximation of blade sweep, not a true moving blade mesh or continuous collision solver.
- It does not yet use animation-frame weapon geometry, blade edge orientation, armor contact angle or material deformation.
- Sample angles and widths are provisional and need in-game tuning.
