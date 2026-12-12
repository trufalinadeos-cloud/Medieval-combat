# Medieval Combat — instrucciones para agentes

## Objetivo
Desarrollar un mod independiente de combate medieval realista para Minecraft Java 1.20.1 con Forge 47.4.28 y Java 17.

## Reglas obligatorias
- Mantener Minecraft 1.20.1, Forge 47.4.28 y Java 17 salvo autorización explícita.
- No convertir Epic Fight en dependencia obligatoria. Cualquier integración debe ser opcional.
- Priorizar autoridad del servidor para daño, colisiones y estado del combate; sincronizar al cliente lo necesario para animaciones y efectos.
- No inventar clases, métodos ni APIs de Forge o de otras bibliotecas. Verificar las APIs contra las dependencias y el código disponibles.
- No afirmar que una mecánica funciona si solo existe como prototipo, marcador o dato sin integrar.
- Mantener cambios pequeños y organizados. Explicar qué archivos se crean o modifican y por qué.
- Ejecutar la compilación Gradle después de cambios de código cuando exista Gradle Wrapper y el entorno lo permita. Informar errores reales; nunca declarar una compilación exitosa sin haberla ejecutado.
- No cambiar versiones, agregar dependencias externas, borrar archivos, publicar releases ni fusionar pull requests sin aprobación del usuario.
- Si falta el proyecto base de Forge o el Gradle Wrapper, preparar primero una estructura mínima verificable y explicar el paso manual imprescindible.

## Diseño del combate
- Inspiración general: For Honor y Kingdom Come: Deliverance, sin copiar sus recursos.
- Desarrollar progresivamente combate direccional, guardias, ataques y ventanas de impacto.
- Modelar de forma incremental masa, centro de masa, inercia, colisiones, masa efectiva, torque, geometría de contacto y transferencia de energía.
- Diferenciar daño cortante, contundente y perforante.
- La protección depende del material, construcción, capas y región corporal. La cota de malla debe resistir cortes, pero no anular la transmisión de impactos contundentes.
- Diseñar armadura por regiones anatómicas y capas; incluir daño externo, interno y funcional cuando cada sistema esté implementado.
- Los escudos deben considerar masa, material, cobertura y respuesta física.
- Arcos y ballestas tendrán fuerzas de tensado diferenciadas.
- Diferenciar comportamiento de IA humanoide y animal.

## Proceso
1. Inspeccionar el repositorio antes de modificarlo.
2. Identificar el estado real del proyecto y las tareas pendientes.
3. Implementar una sola etapa coherente por vez.
4. Añadir o actualizar pruebas cuando sea posible.
5. Compilar y reportar el resultado.
6. Entregar un resumen de cambios, archivos afectados, limitaciones y siguiente intervención requerida al usuario.

## Hitos previstos
- 0.1: estructura del mod, motor inicial de combate, espada larga, ataques y guardias direccionales, hitboxes y tipos de daño básicos.
- 0.2: colisiones y anatomía por regiones.
- 0.3: armaduras, capas y materiales.
- 0.4: escudos.
- 0.5: arcos y ballestas.
- 0.6: animaciones y primera persona.
- 0.7: IA humanoide y animal.
- 1.0: integración y balance general.

Mantener actualizado el estado real de cada hito.