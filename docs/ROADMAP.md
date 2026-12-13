# Hoja de ruta — Medieval Combat

## Objetivo técnico
- Minecraft Java 1.20.1
- Forge 47.4.28
- Java 17
- Mod independiente; integración con Epic Fight y Visceral solo opcional.

## Estado
- [x] Estructura inicial de Forge y compilación automática.
- [x] Modelo lógico de daño, direcciones, estados y perfil de armadura.
- [x] Espada larga registrada.
- [x] Primer enlace cliente-servidor para ataques direccionales y guardias.
- [x] Controles de ataque y guardia mediante gestos del mouse.
- [x] Ataques direccionales mediante asignaciones de teclas compatibles con botones virtuales táctiles (Z/X/C/V); falta validar en Zalith.
- [x] Clasificación anatómica aproximada por punto de impacto.
- [x] Daño inicial diferenciado entre corte y estocada perforante.
- [x] Señal visual de ataque mediante animación nativa de brazo.
- [x] Investigación preliminar de compatibilidad con Visceral: Ragdoll & Gore 1.1.2.
- [ ] Pruebas conjuntas dentro del juego con Visceral; compatibilidad aún no confirmada.
- [ ] Pruebas dentro del juego, hitboxes reales y balance.\n- [x] Ventana inicial de preparación e intervalo de recuperación autoritativos en servidor (valores provisionales; falta balancear).
- [x] Primera pantalla de estado del combatiente (tecla J).

## Hitos
### 0.1 — Motor básico de combate
- [x] Tipos de daño cortante, contundente y perforante en el modelo.
- [x] Resolución lógica de daño y guardia direccional.
- [x] Espada larga y ataques/guardias direccionales.
- [x] Daño conectado al servidor.
- [ ] Pruebas dentro del juego.

### 0.2 — Colisiones y anatomía
- [x] Clasificación inicial de cabeza, cuello, torso, brazos, manos y piernas.
- [ ] Hitboxes anatómicas independientes y geometría de contacto real.
- [ ] Masa efectiva, impulso y colisiones.
- [x] Efectos funcionales temporales iniciales en piernas, brazos y manos.
- [ ] Lesiones persistentes y recuperación.
- [ ] Incapacitación y pérdida de extremidades con reglas persistentes.

### 0.3 — Armaduras y materiales
- [ ] Protección por región y capas.
- [ ] Malla, acolchado y placas con propiedades distintas.
- [ ] Diferenciar corte, perforación e impacto contundente.
- [ ] Transmisión de energía e impactos residuales.

### 0.4 — Escudos
- [ ] Masa, material, cobertura y transferencia de energía.

### 0.5 — Armas a distancia
- [ ] Arcos con fuerzas de tensado distintas.
- [ ] Ballestas y proyectiles.

### 0.6 — Animaciones
- [x] Primera señal visual con swing nativo de Minecraft.\n- [x] Primera animación direccional procedural de preparación, golpe y recuperación (solo jugador local).
- [ ] Animaciones direccionales personalizadas.
- [ ] Sincronización visual para otros jugadores.
- [ ] Primera persona y animaciones de guardia.

### 0.7 — Inteligencia artificial
- [ ] Oponentes humanoides con guardias y ataques.
- [ ] Comportamiento animal diferenciado.

### 1.0 — Integración
- [ ] Pruebas de compatibilidad con Visceral: Ragdoll & Gore.
- [ ] Pruebas de compatibilidad con otros mods de combate.
- [ ] Balance, rendimiento y documentación.

## Principios
Implementar la física por aproximaciones verificables. La masa, centro de masa, inercia, colisiones, torque, geometría de contacto y transferencia de energía se incorporarán gradualmente. Un hito solo se completa cuando está integrado y probado. Las integraciones con otros mods deben ser opcionales y no pueden romper el funcionamiento independiente de Medieval Combat.


## Regional armor — initial implementation

- Added server-side armor lookup by anatomical hit region.
- Added provisional material profiles for leather, gold, chainmail, iron, diamond, netherite, and turtle shell armor.
- Combined protection from multiple equipped pieces and preserved blunt-force transmission.
- Coverage remains approximate; custom armor APIs and physical armor layers remain future work.
- See `docs/REGIONAL_ARMOR.md` for the current rules and limitations.


## Directional combat HUD — initial pass

- Added an in-game directional guard indicator while holding the longsword.
- Mouse guard flick previews the selected direction on the HUD and highlights the active guard after release.
- Added four configurable directional attack key mappings intended for virtual touch buttons in Android launchers (Z/X/C/V defaults).
- The HUD displays the four shortcuts. Actual button mapping and behavior still require in-game validation in Zalith; native swipe recognition is not claimed.
- See `docs/DIRECTIONAL_HUD.md`.


## Combatant status — first pass

- Added a non-pausing status screen opened with J.
- Displays health, armor, absorption, held weapon, and active effects.
- This is a UI foundation only; persistent injuries and amputations are not implemented yet.
- See `docs/COMBATANT_STATUS.md`.
\n\n## Directional animations and longsword model — initial pass\n\n- Added a 12-tick directional pose for first-person hand rendering and the local player's third-person arms.\n- Replaced the flat sword icon with a 3D longsword silhouette and a new steel/bronze/leather pixel texture.\n- Remote-player animation synchronization and in-game visual verification remain pending.\n- See `docs/DIRECTIONAL_ANIMATIONS_AND_SWORD.md`.\n

## 0.4 — Physics foundation (first pass)
- [x] Estimate effective mass, impact energy, impulse and torque.
- [x] Scale damage within safe bounds from estimated impact energy.
- [x] Apply a small server-side knockback impulse after successful hits.
- [ ] Weapon-specific mass, balance, reach and attack profiles.
- [ ] Real collision geometry and blade trajectory sampling.
- [ ] Use torque to drive physical reactions.
- [ ] Validate coefficients in-game and on Android.



## 0.6 — Weapon profiles, layered armor and guard controls
- [x] Add mass, balance, reach, speed and damage profiles for longsword and warhammer.
- [x] Add a dedicated blunt warhammer item and 3D model.
- [x] Make server hit detection use each weapon's reach and impact profile.
- [x] Resolve vanilla armor as combinations of padding, mail, light plate, iron plate and hard plate layers.
- [x] Add touch-mappable directional guard buttons and release control.
- [ ] Add individually equippable gambeson, mail and plate layers.
- [ ] Add a swept blade collision and contact-point geometry.
- [ ] Add bow draw-strength profiles and projectile energy.
- [ ] Validate all controls and balance in-game.


## 0.7 — Persistent regional injuries
- [x] Store regional injury severity and recovery timers in entity persistent NBT.
- [x] Increase severity and recovery time after repeated hits.
- [x] Apply temporary movement penalties for leg injuries.
- [x] Apply temporary weakness for arm and hand injuries.
- [ ] Add medical items and active treatment/recovery choices.
- [ ] Add internal injury mechanics and more detailed head/torso consequences.
- [ ] Validate save/reload and multiplayer behavior in-game.


## 0.8 — Ranged weapons first pass
- [x] Register a dedicated longbow with a draw-force profile.
- [x] Scale arrow velocity and damage from longbow draw fraction.
- [x] Register a crossbow using vanilla loading and firing mechanics.
- [ ] Add custom arrowheads, armor penetration and projectile energy transfer.
- [ ] Add distinct draw/release animations and validate multiplayer timing.
- [ ] Test longbow and crossbow behavior in Minecraft and on Android.


## 0.9 — Medical treatment first pass
- [x] Add bandage item to reduce the most severe injury.
- [x] Add splint item to treat leg injuries.
- [x] Consume treatment items only when an injury is successfully treated.
- [ ] Add bleeding, internal injury, infection and treatment animations.
- [ ] Add more detailed treatment options and recovery balance.
- [ ] Validate treatment and saved injuries in-game.


## 1.0 — Basic creature combat reactions
- [x] Hostile humanoid monsters retaliate against the entity that hurt them.
- [x] Passive animals attempt to flee after being hit.
- [x] Tamed animals do not flee from their owner.
- [ ] Add tactical guard, weapon selection, stamina and attack timing for humanoid AI.
- [ ] Add predator/prey distinctions, pack behavior and species-specific animal reactions.
- [ ] Validate navigation and behavior across vanilla entity types.


## 1.1 — Directional blade contact approximation
- [x] Replace single-ray melee detection with multiple directional samples.
- [x] Sample horizontal arcs for side cuts and vertical arcs for overhead attacks.
- [x] Clip each sample against solid blocks and select the nearest living target.
- [ ] Use animated weapon geometry and continuous collision detection.
- [ ] Include edge orientation, contact angle and armor deformation.
- [ ] Tune attack arc widths and verify hit registration in-game.


## 1.2 — Ranged weapons and animation pass
- [x] Add custom pixel textures for the warhammer, longbow and crossbow through generated resources.
- [x] Add procedural first-person draw/aim poses for bows and crossbows.
- [x] Add third-person ranged poses using synchronized item-use state.
- [x] Differentiate longbow draw scaling from crossbow stored-energy scaling.
- [x] Add server-authoritative stamina costs for attacks and passive regeneration.
- [x] Synchronize stamina to the client HUD.
- [x] Require active shield blocking before applying shield protection.
- [ ] Validate animations, projectile behavior, stamina and shields in-game and in multiplayer.


## 1.3 — Hemorragias y tratamiento básico
- [x] Los impactos cortantes y perforantes suficientemente graves pueden causar hemorragia.
- [x] La hemorragia persiste al guardar y cargar la entidad.
- [x] La pérdida de sangre causa daño periódico y escala con la gravedad.
- [x] Las vendas priorizan detener/reducir una hemorragia antes de tratar lesiones regionales.
- [ ] Añadir tratamiento de heridas profundas, infección y recuperación asistida.
- [ ] Añadir indicación visual sincronizada de hemorragia en el HUD/estado.
- [ ] Validar el balance de hemorragia y tratamiento dentro del juego.


## 1.3 — Combat feedback and damage integration
- [x] Add server-authoritative stamina costs and regeneration.
- [x] Synchronize stamina and bleeding severity to the HUD/status screen.
- [x] Add persistent external bleeding for severe cutting and piercing hits.
- [x] Make bandages reduce bleeding before treating regional injuries.
- [x] Require active shield use before applying shield protection.
- [x] Compensate for Minecraft's vanilla armor pass after regional armor resolution to avoid applying armor twice.
- [ ] Tune stamina, bleeding, armor and shield values in real gameplay.
- [ ] Validate multiplayer synchronization and save/reload behavior.


## 1.4 — Weapon roster and improved contact sampling
- [x] Add battleaxe with high cutting damage, heavier mass and slower recovery profile.
- [x] Add mace with blunt-force damage and high impact profile.
- [x] Add spear with extended reach and piercing damage.
- [x] Add dagger with short reach, low mass and fast swing profile.
- [x] Add distinct item registrations, creative-tab entries and Spanish/English names.
- [x] Improve coarse anatomy classification using target-local lateral position and normalized height.
- [x] Increase directional multi-ray sampling for side cuts and overhead strikes.
- [ ] Add dedicated weapon textures and unique attack animations for every weapon.
- [ ] Replace ray fan with animated blade/shaft geometry and continuous collision detection.
- [ ] Add weapon-specific armor interaction and tune in-game.


## 1.4 — Expanded melee roster and injury feedback
- [x] Add battleaxe, mace, spear and dagger as separate registered melee weapons.
- [x] Give every weapon a distinct mass, reach, swing-speed, balance and damage profile.
- [x] Scale server windup and recovery from weapon mass.
- [x] Scale procedural swing pose amplitude from weapon mass.
- [x] Ensure all custom melee weapons use the server-authoritative directional pipeline without duplicate vanilla hits.
- [x] Use each weapon's default damage type; thrusts remain piercing and front pommel/butt strikes remain blunt.
- [x] Improve target-local hit-region estimation for arms, hands and legs.
- [x] Expand ray fan sampling for side cuts and overhead attacks.
- [x] Apply durability wear to armor covering the struck region.
- [x] Apply durability wear to actively blocking shields.
- [x] Synchronize injury count and highest severity to the client.
- [x] Show injury status in HUD and combatant status screen.
- [x] Add temporary concussion effects for severe head/neck injuries and weakness for severe torso injuries.
- [ ] Add custom weapon textures and bespoke attack animations.
- [ ] Implement actual moving weapon geometry and continuous collision detection.
- [ ] Add independent armor layer equipment and physical shield collision.
- [ ] Validate every weapon, armor wear and treatment in Minecraft and multiplayer.
