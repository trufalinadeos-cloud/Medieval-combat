# Attack timing — 0.2

The longsword attack is now resolved on the server in three stages:

1. **Windup:** 4 server ticks (about 0.2 seconds at 20 TPS). The attack is committed but has not dealt damage yet.
2. **Impact:** the server checks the held longsword, traces the target within 3.75 blocks, resolves the anatomical region, guard, armor and damage, then applies the result.
3. **Recovery:** 8 server ticks (about 0.4 seconds). A new attack from the same player is rejected until recovery ends.

The total minimum cycle is approximately 0.6 seconds at a stable 20 TPS. The timing is server-authoritative, so repeatedly sending attack packets cannot bypass recovery.

## Current limitations

- The client still uses Minecraft's native arm swing; there are no custom directional body animations yet.
- The impact target is checked at the end of windup, not tracked along a swept weapon path.
- Windup and recovery are fixed values for every direction and weapon.
- No dedicated HUD countdown or synchronized pose animation is included in this milestone.
- These timings require in-game validation and balancing.
