# Motor de combate 0.1 — integración de controles por mouse

## Incluido
- Categorías de daño cortante, contundente y perforante.
- Direcciones de ataque y estados básicos del combate.
- Perfil de protección configurable por tipo de daño.
- Resolución determinista de daño con guardia direccional simplificada.
- Espada larga registrada en Creativo > Combate.
- Ataques por gesto: mantener clic izquierdo, mover el mouse y soltar.
- Guardia por gesto: mantener clic derecho, mover el mouse y soltar.
- Envío de órdenes cliente-servidor; el servidor valida la espada, busca el objetivo y aplica el daño resuelto.

## Direcciones
Movimiento horizontal hacia la izquierda/derecha selecciona esos lados. Movimiento hacia arriba selecciona ataque descendente/guardia alta. Movimiento hacia abajo selecciona estocada con clic izquierdo y guardia frontal con clic derecho. Un clic derecho sin gesto direccional despeja la guardia. La guardia seleccionada permanece activa hasta cambiarla o despejarla.

## Límites actuales
El prototipo usa selección de objetivo por la mira a 3,75 bloques y daño base fijo de 6 puntos. La guardia es una reducción direccional simplificada, no una colisión física. No están implementadas todavía ventanas de preparación/recuperación, animaciones, hitboxes anatómicas, armadura regional, masa/inercia ni pruebas dentro del juego.
