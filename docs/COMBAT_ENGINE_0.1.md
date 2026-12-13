# Motor de combate 0.1 — primera integración

## Incluido
- Categorías de daño cortante, contundente y perforante.
- Direcciones de ataque y estados básicos del combate.
- Perfil de protección configurable por tipo de daño.
- Resolución determinista de daño con guardia direccional simplificada.
- Espada larga registrada en Creativo > Combate.
- Controles configurables para cuatro direcciones de ataque y cuatro guardias.
- Envío de órdenes cliente-servidor; el servidor valida la espada, busca el objetivo y aplica el daño resuelto.

## Alcance de la integración
Los ataques son solicitudes explícitas del cliente procesadas por el servidor. El primer prototipo usa una selección de objetivo de 3,75 bloques y un daño base fijo de 6 puntos. Las guardias se almacenan por jugador durante la sesión y reducen el daño según la dirección.

## Límites actuales
Todavía no hay ventanas de preparación/recuperación, animaciones, hitboxes anatómicas, armadura regional, cálculo de masa/inercia, escudos ni pruebas de juego multijugador. La guardia es una reducción direccional simplificada, no una colisión física. El daño usa la fuente de daño de jugador de Minecraft, por lo que las defensas vanilla siguen interviniendo después del cálculo del mod.

## Controles
Consultar [CONTROLS.md](CONTROLS.md). Los controles se pueden reasignar en el menú de Minecraft.
