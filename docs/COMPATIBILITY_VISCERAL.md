# Compatibilidad opcional: Visceral: Ragdoll & Gore

## Objetivo
Medieval Combat debe funcionar con o sin Visceral. No se agrega Visceral como dependencia obligatoria ni se distribuye su archivo JAR dentro de este repositorio.

## Versión de referencia
- Minecraft Java 1.20.1
- Forge
- Visceral 1.1.2 para Forge 1.20.1
- Archivo publicado: `visceral-1.20.1-forge-1.1.2.jar`

La página del proyecto indica que Visceral detecta armas modificadas automáticamente usando nombre, etiquetas, daño, velocidad, alcance y categorías de Better Combat/Epic Fight. También clasifica las armas en categorías como corte, tajo, estocada y contundente.

## Estrategia de compatibilidad
1. Mantener el cálculo de daño y la autoridad del servidor en Medieval Combat.
2. Permitir que Visceral detecte la espada larga por sus propiedades, sin acoplar el proyecto a clases internas no documentadas.
3. No duplicar daño, heridas, desmembramientos ni ragdolls. Visceral debe encargarse de sus propios efectos.
4. No agregar una dependencia de compilación ni un chequeo de modid hasta verificar una API pública y estable que justifique esa integración.
5. Si en pruebas se detectan golpes duplicados, categorías incorrectas o efectos incompatibles, investigar el evento/API público de Visceral antes de implementar un puente.

## Limitaciones conocidas
- La detección automática anunciada por Visceral no demuestra que su trayectoria de hoja coincida con las regiones anatómicas aproximadas calculadas por Medieval Combat.
- Medieval Combat actualmente selecciona el objetivo mediante la mira y aplica daño con el sistema de daño de Minecraft; todavía no transmite a Visceral una trayectoria física de arma.
- No se ha realizado una prueba conjunta dentro del juego. La compatibilidad es esperada por versión y detección automática, no confirmada.
- El modo cliente únicamente de Visceral tiene funciones reducidas; para el conjunto completo de funciones su autor recomienda instalarlo también en el servidor.

## Pruebas pendientes
- Instalar ambos mods en Forge 1.20.1.
- Confirmar en la pantalla de detección de armas de Visceral que la espada larga aparece y está clasificada correctamente.
- Probar cortes, estocadas y golpes contra mobs y jugadores.
- Comprobar que cada impacto aplica daño una sola vez y que las heridas/ragdolls no se duplican.
- Repetir las pruebas sin Visceral para confirmar que Medieval Combat sigue funcionando de forma independiente.

## Distribución
Visceral indica que puede incluirse en modpacks alojados en CurseForge o Modrinth, pero su licencia figura como All Rights Reserved y el autor pide no redistribuir el JAR por separado. Este repositorio no debe alojar ni reempaquetar ese archivo.
