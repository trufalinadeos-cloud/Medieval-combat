# Shield defense — first pass

- Detects a vanilla shield in either hand of a defending player.
- Uses the existing guard-direction input as the shield's facing/coverage direction.
- Front and lateral blocks have higher coverage than overhead blocks; thrust coverage is intermediate.
- Cutting and piercing attacks are reduced strongly when covered.
- Blunt attacks retain more transmitted damage.
- Shield mass and coverage are represented by a profile for later impact calculations.

Limitations:
- No custom shield item or shield-raising animation yet.
- Guard direction still comes from the existing mouse gesture; dedicated touch shield controls are pending.
- Shield durability is not consumed by this first pass.
- Coverage is directional gameplay logic, not a geometric shield hitbox.
- Only the vanilla shield is recognized; modded shield APIs are not integrated.
