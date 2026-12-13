# Daño funcional inicial

## Estado
La primera implementación aplica consecuencias temporales cuando un golpe confirmado supera el umbral de daño.

- Piernas: efecto de lentitud.
- Brazos y manos: efecto de debilidad.
- Cabeza, cuello y torso: todavía no generan efectos funcionales.
- Los efectos se aplican en el servidor después de que Minecraft confirma que el daño fue aplicado.
- La duración escala con el daño final, con un mínimo de 1.5 puntos y un máximo de 100 ticks.

## Alcance y limitaciones
- Son efectos temporales basados en efectos vanilla, no lesiones persistentes.
- La clasificación corporal sigue usando una aproximación basada en el bounding box y el punto de la mira.
- La armadura aún se resuelve con ArmorProfile.NONE en los ataques reales; el sistema de equipo/armadura regional no está conectado.
- Los valores son provisionales y requieren balance en juego.
- No hay efectos especiales de cabeza, cuello o torso ni pérdida permanente de capacidades.

## Pruebas necesarias
1. Golpear una entidad en las piernas y comprobar que recibe lentitud.
2. Golpear brazos/manos y comprobar debilidad.
3. Golpear torso/cabeza y comprobar que no se aplican esos efectos.
4. Confirmar que un golpe que no aplica daño no genera lesión funcional.
5. Comprobar comportamiento con Visceral instalado y sin él.
