# Hoja de ruta — Medieval Combat

## Objetivo técnico
- Minecraft Java 1.20.1
- Forge 47.4.28
- Java 17
- Mod independiente; integración con Epic Fight solo opcional.

## Estado
- [x] Repositorio y estructura inicial de Forge.
- [x] Compilación automática mediante GitHub Actions.
- [x] Modelo lógico inicial para tipos de daño, direcciones, estados, armadura y resolución de daño.
- [ ] Integrar el motor con eventos reales de combate de Minecraft.
- [ ] Incorporar espada larga de prueba y controles direccionales.
- [ ] Ejecutar pruebas automatizadas y validar dentro del juego.

## Hitos

### 0.1 — Motor básico de combate
- [x] Estructura Forge compilable.
- [x] Registro del mod y configuración inicial.
- [x] Modelo inicial de estados de ataque y guardia.
- [x] Direcciones de ataque.
- [x] Tipos de daño cortante, contundente y perforante.
- [x] Perfil de armadura con respuestas diferenciadas.
- [x] Resolución lógica de daño y guardia direccional simplificada.
- [x] Espada larga registrada como objeto de prueba (todavía usa daño vanilla).
- [ ] Detección de impactos integrada con Minecraft.
- [ ] Controles direccionales reales.
- [ ] Pruebas dentro del juego.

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
- [ ] Bloqueo direccional.
- [ ] Colisiones y transferencia de energía.

### 0.5 — Armas a distancia
- [ ] Arcos con fuerzas de tensado distintas.
- [ ] Ballestas.
- [ ] Proyectiles y penetración según material y geometría.

### 0.6 — Presentación
- [ ] Animaciones de combate.
- [ ] Perspectiva en primera persona.
- [ ] Sincronización cliente-servidor.

### 0.7 — Inteligencia artificial
- [ ] Oponentes humanoides con guardias y ataques.
- [ ] Comportamiento animal diferenciado.

### 1.0 — Integración
- [ ] Pruebas de compatibilidad.
- [ ] Balance y rendimiento.
- [ ] Documentación y publicación.

## Principios de simulación
Implementar la física por aproximaciones verificables. La masa, el centro de masa, la inercia, las colisiones, el torque, la geometría de contacto y la transferencia de energía deben incorporarse gradualmente, evitando simulaciones costosas o afirmaciones de realismo que el código todavía no respalde.

## Criterio de finalización
Un hito solo se marca como completado cuando sus funciones están implementadas, integradas y probadas. La mera existencia de clases, configuraciones o recursos no cuenta como funcionalidad terminada.
