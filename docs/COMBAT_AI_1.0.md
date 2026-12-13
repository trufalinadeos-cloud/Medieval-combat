# Basic creature combat AI — 1.0.0 first pass

- Hostile humanoid monsters immediately set the living attacker as their target when hurt.
- Passive animals attempt to path away from an attacker and receive a short speed boost.
- Tamed animals do not flee from their owner.
- Reactions are server-side and reuse vanilla navigation/targeting rather than replacing entity AI goals.

Limitations:
- This is a reaction layer, not a complete tactical combat brain.
- No directional guard selection, stamina, weapon choice, formations, morale, flanking or animal pack behavior.
- Some vanilla monsters already have target-selection behavior; this layer mainly ensures they retaliate against the immediate attacker.
- Pathfinding reactions vary by entity and terrain and require in-game testing.
