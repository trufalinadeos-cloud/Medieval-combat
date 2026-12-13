# Damage types — 0.5.0 first pass

The longsword now has three basic attack outcomes:

- Thrust (V / downward mouse flick): piercing.
- Side and overhead cuts: cutting.
- Frontal neutral attack: blunt pommel/guard bash.

This makes all three damage categories reachable in the current prototype without adding another weapon model yet. The frontal bash is intentionally a simple placeholder; a dedicated mace/war hammer and explicit attack-mode selector are planned.

Armor resolution already treats blunt transmission separately, so mail and rigid armor do not fully erase blunt impact. Exact padded layers, plate deformation and internal injury simulation remain future work.
