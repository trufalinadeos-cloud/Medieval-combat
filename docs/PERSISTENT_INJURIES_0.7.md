# Persistent regional injuries — 0.7.0

- Successful regional hits above a minimum threshold create a save-backed injury record in the entity's Forge persistent data.
- Each injury stores severity and a recovery timer.
- Repeated hits increase severity up to three levels and extend the recovery timer up to a bounded maximum.
- Leg injuries periodically refresh movement slowdown.
- Arm and hand injuries periodically refresh weakness.
- Head, neck and torso injuries are recorded but do not yet apply crude status-effect penalties.
- Injury records survive entity save/load because they use persistent entity NBT.
- The existing status screen displays the resulting active effects through Minecraft's synchronized effect system.

Limitations:
- This is not permanent limb loss, internal bleeding or detailed anatomy.
- Recovery is time-based and does not yet use bandages, splints, rest or medical items.
- The effect is coarse and applies to all living entities; species-specific anatomy is not implemented.
- Multiplayer persistence and reload behavior still require in-game testing.
