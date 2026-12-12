# Compilación automática

El repositorio usa GitHub Actions para compilar el mod en un entorno Linux con Java 17 y Gradle 8.8.

## Cómo obtener el JAR
1. Abrir la pestaña Actions del repositorio.
2. Entrar en Build Medieval Combat.
3. Seleccionar la ejecución más reciente que haya terminado correctamente.
4. En Artifacts, descargar el ZIP llamado MedievalCombat seguido del identificador del commit.
5. Extraer el archivo JAR y copiarlo a la carpeta mods de una instalación compatible de Minecraft 1.20.1 con Forge 47.4.28.

El proyecto todavía es una estructura inicial: el mod solo registra su clase principal. No incluye todavía armas, animaciones ni mecánicas de combate.
