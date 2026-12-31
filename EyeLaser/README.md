# EyeLaser

EyeLaser is a Java 8 plugin for Paper/Spigot 1.12.2 servers, including EaglercraftX servers using that backend.

## Features
- Fires a red particle beam from the player's eye direction.
- Maximum range: 30 blocks; the beam stops at solid blocks.
- Deals 6 damage (3 hearts) to each living target hit and briefly sets it on fire.
- Plays laser/blaze sound effects.
- Two-second cooldown.
- No client mod or resource pack required.

## Commands
- `/laser` or `/laser fire`: shoot.
- `/laser help`: show help.

Permission: `eyelaser.use` (enabled for all players by default).

## Build
Run `mvn clean package` with Java 8. The output is `target/EyeLaser.jar`.

Note: The beam is made with 1.12.2 particles, not a custom 3D laser texture.
