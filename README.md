# Medieval-combat
Realistic Medieval Combat Mod for Minecraft 1.20.1 


## Current development snapshot — 1.4.0 alpha

The current development branch includes:
- Longsword, warhammer, battleaxe, mace, spear and dagger with separate mass/reach/speed/damage profiles.
- Longbow and crossbow with separate projectile profiles and procedural draw poses.
- Directional attacks and guards, stamina, regional injuries, bleeding, bandages and splints.
- Regional armor resolution, shield blocking, and durability wear for armor and active shields.
- A combat status screen and HUD indicators for stamina, bleeding and injuries.

The implementation is still an alpha. Anatomical regions are estimated from entity bounds, blade contact uses directional ray sampling rather than continuous physical geometry, armor layers are simulated from vanilla armor pieces, and full tactical AI / Visceral compatibility are not yet verified. See `docs/ROADMAP.md` for completed and pending work.
