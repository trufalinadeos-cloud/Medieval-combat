# Directional combat HUD

When the longsword is held, the client draws a compact directional guard indicator near the lower center of the screen. It shows left, overhead, right, and front guard directions.

With a mouse, hold right click and move the mouse to preview a direction. Release to select that guard direction. The highlighted indicator follows the preview and remains highlighted as the selected guard after release. The server still owns the authoritative guard state and combat resolution.

The overlay is hidden when the player is not holding the longsword or the HUD is hidden.

## Current limitations

- This first HUD is a directional indicator, not a full For Honor-style animated lock-on reticle.
- The existing touch attack path still sends a front attack. Touch-based directional selection is not implemented yet.
- The indicator reflects the locally selected guard; it does not yet receive authoritative guard state from the server.
- Attack direction is not yet selected independently from guard direction.
