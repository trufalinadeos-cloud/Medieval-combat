# Controles de combate — Medieval Combat

## Ataques direccionales con mouse
1. Equipar la espada larga y apuntar a una entidad dentro del alcance.
2. Mantener el clic izquierdo.
3. Mover el mouse en la dirección del ataque.
4. Soltar el clic para ejecutar el golpe.

- Flick hacia la izquierda: corte desde la izquierda.
- Flick hacia la derecha: corte desde la derecha.
- Flick hacia arriba: golpe descendente.
- Flick hacia abajo: estocada perforante.
- Clic sin desplazamiento: ataque frontal básico.

El HUD cambia a «ATAQUE» mientras se mantiene el clic y muestra la dirección detectada. El servidor sigue validando arma equipada, objetivo y alcance antes de aplicar daño.

## Controles táctiles
El botón de ataque de Minecraft/Zalith ejecuta un ataque frontal básico. La dirección táctil todavía no está implementada: el sistema no debe asumir que un gesto de pantalla puede distinguirse del clic normal en todas las configuraciones de Zalith.

## Guardia direccional con mouse
1. Mantener presionado el clic derecho.
2. Mover el mouse hacia la dirección que se quiere cubrir.
3. Soltar el clic derecho para establecer esa guardia.

- Flick hacia la izquierda: guardia izquierda.
- Flick hacia la derecha: guardia derecha.
- Flick hacia arriba: guardia alta.
- Flick hacia abajo: guardia frontal.
- Clic derecho sin movimiento: despeja la guardia actual.

La guardia elegida permanece activa hasta que se seleccione otra o se despeje. En esta etapa, la guardia es una reducción direccional simplificada contra jugadores, no una colisión física de armas y escudos.

## Menú de estado
- J: abrir el estado del combatiente.
- ESC: cerrar el menú.
