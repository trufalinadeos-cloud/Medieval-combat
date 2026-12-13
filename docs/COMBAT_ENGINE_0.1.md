# Motor de combate 0.1 — prototipo lógico

## Incluido
- Categorías de daño cortante, contundente y perforante.
- Direcciones de ataque y estados básicos del combate.
- Perfil de protección configurable por tipo de daño.
- Resolución determinista de daño con guardia direccional simplificada.
- La protección contundente reduce el golpe directo, pero transmite una fracción configurable de energía.

## Objeto de prueba
Se registra una espada larga de hierro en la pestaña Creativo > Combate, con modelo y textura provisional de 16×16 píxeles. Sus estadísticas son las de un objeto inicial de prueba; todavía usa el sistema de combate vanilla.

## Límites actuales
Este paquete todavía no está conectado a eventos de Minecraft. No añade armas, controles, animaciones, hitboxes, daño por regiones anatómicas ni sincronización multijugador. Los valores son parámetros iniciales de diseño, no una simulación física validada.

## Próxima integración
1. Añadir una espada larga de prueba.
2. Conectar el resolver a un evento de impacto del servidor.
3. Incorporar selección de dirección mediante entrada del jugador y sincronización cliente-servidor.
4. Añadir pruebas automatizadas para las fórmulas antes de ampliar el sistema.
