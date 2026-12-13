# Anatomía y daño regional — primera iteración

Esta iteración incorpora una clasificación geométrica aproximada del punto de impacto:
- cabeza y cuello;
- torso;
- brazos y manos;
- piernas.

Cada región aplica un multiplicador inicial de daño. Las estocadas se clasifican como perforantes; los demás gestos de espada larga siguen siendo cortantes. El cálculo continúa siendo autoritativo en el servidor.

## Límites conocidos
- Las regiones se estiman con la caja delimitadora de la entidad y el punto de contacto de la mira; todavía no existen hitboxes esqueléticas independientes.
- Los multiplicadores son valores provisionales de balance.
- Los campos de penalización funcional de las regiones son datos preparatorios: todavía no aplican efectos de movilidad o agarre.
- No hay armaduras regionales conectadas ni simulación de órganos, huesos o heridas persistentes.
- La guardia sigue siendo direccional y simplificada.

## Animación
Al confirmar un ataque, el cliente reproduce el movimiento de brazo nativo de Minecraft. Esto confirma visualmente el ataque, pero no es todavía un conjunto de animaciones direccionales personalizadas, ni sincroniza poses especiales para otros jugadores. La animación avanzada queda pendiente.
