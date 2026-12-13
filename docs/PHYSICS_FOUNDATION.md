# Physics foundation — 0.4.0

This milestone introduces the first server-side impact approximation.

## Implemented

- Effective mass from weapon mass and target mass.
- Impact energy from effective mass and estimated swing speed.
- Linear impulse and a simple torque estimate from contact offset.
- Damage scaling bounded between 0.70x and 1.45x.
- A small knockback impulse after a successful hit.
- Player horizontal movement contributes modestly to swing speed.
- Contact offset varies by anatomical region.

## Current assumptions and limitations

- The longsword is currently assigned a provisional mass of 1.45 kg.
- Swing speed is estimated, not measured from the animated blade.
- Target mass is estimated from entity dimensions and clamped to a broad range.
- Contact offset is selected by body region; exact contact geometry is not yet available.
- Armor is still represented by material resistance coefficients. Layer-by-layer padding, plate deformation and edge geometry are not implemented.
- Torque is calculated and exposed by the model but is not yet used to rotate entities or limbs.
- The model is a gameplay approximation, not a physically validated simulation.

## Next steps

1. Give each weapon its own mass, balance point, reach and damage profile.
2. Add a real blunt attack mode and a basic shield profile.
3. Improve collision sampling and contact geometry.
4. Add layered armor with separate mail, padding and plate behavior.
5. Tune all coefficients through in-game tests, including Android touch controls.
