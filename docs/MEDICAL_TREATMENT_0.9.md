# Medical treatment — 0.9.0 first pass

- Adds stackable Bandage and Splint items.
- Right-clicking a bandage treats the most severe stored injury, lowering severity by one and shortening its recovery timer.
- Right-clicking a splint treats only a leg injury, lowering severity by one and shortening its recovery timer by a larger amount.
- Items are consumed only when a matching injury is successfully treated.
- Treatment runs on the server and updates the persistent entity injury record.

Limitations:
- These are simplified self-treatment actions, not a full medical simulation.
- No bleeding, infection, fracture-specific diagnosis, treatment animation or multiplayer trade interaction.
- Head, neck and torso injuries can be recorded but do not yet have specialized treatment effects.
- Treatment balance and item usability need in-game testing.
