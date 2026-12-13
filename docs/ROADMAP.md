# Hoja de ruta — Medieval Combat

## Objetivo técnico
- Minecraft Java 1.20.1
- Forge 47.4.28
- Java 17
- Mod independiente; integración con Epic Fight solo opcional.

## Estado
- [x] Estructura inicial de Forge y compilación automática.
- [x] Modelo lógico de daño, direcciones, estados y perfil de armadura.
- [x] Espada larga registrada.
- [x] Primer enlace cliente-servidor para ataques direccionales y guardias.
- [x] Controles de ataque y guardia mediante gestos del mouse.
- [ ] Pruebas automatizadas y validación dentro del juego.

## Hitos

### 0.1 — Motor básico de combate
- [x] Tipos de daño cortante, contundente y perforante.
- [x] Resolución lógica de daño y guardia direccional.
- [x] Espada larga de prueba.
- [x] Ataques con clic izquierdo + gesto direccional.
- [x] Guardias con clic derecho + gesto direccional.
- [x] Solicitudes procesadas por el servidor.
- [ ] Pruebas dentro del juego y balance.

### 0.2 — Colisiones y anatomía
- [ ] Regiones anatómicas diferenciadas.
- [ ] Geometría de contacto y detección de colisiones.
- [ ] Masa efectiva e impulso iniciales.
- [ ] Daño funcional básico.

### 0.3 — Armaduras y materiales
- [ ] Protección por región y capas.
- [ ] Malla, acolchado y placas con propiedades distintas.
- [ ] Diferenciar corte, perforación e impacto contundente.
- [ ] Transmisión de energía e impactos residuales.

### 0.4 — Escudos
- [ ] Masa, material y cobertura.
- [ ] Bloqueo direccional y transferencia de energía.

### 0.5 — Armas a distancia
- [ ] Arcos con fuerzas de tensado distintas.
- [ ] Ballestas y proyectiles.

### 0.6 — Presentación
- [ ] Animaciones de combate.
- [ ] Perspectiva en primera persona.
- [ ] Sincronización visual cliente-servidor.

### 0.7 — Inteligencia artificial
- [ ] Oponentes humanoides con guardias y ataques.
- [ ] Comportamiento animal diferenciado.

### 1.0 — Integración
- [ ] Pruebas de compatibilidad.
- [ ] Balance y rendimiento.
- [ ] Documentación y publicación.

## Principios de simulación
Implementar la física por aproximaciones verificables. La masa, el centro de masa, la inercia, las colisiones, el torque, la geometría de contacto y la transferencia de energía se incorporarán gradualmente.

Un hito solo se marca como completado cuando sus funciones están implementadas, integradas y probadas.
