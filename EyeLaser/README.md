# EyeLaser

EyeLaser is a Java 8 plugin for Paper/Spigot 1.12.2 servers, including EaglercraftX servers using that backend.

## Features
- Large, bright red beam with a fiery glow, continuously emitted from the player's eyes in the direction they look.
- Beam remains active until the player turns it off.
- Maximum range: 30 blocks; the beam stops at solid blocks.
- Deals 6 damage (3 hearts) to a living target at most once per second while the beam hits it, and briefly sets it on fire.
- Toggleable by command; no client mod or resource pack required.

## Commands
- `/laser on`: turn on the continuous beam.
- `/laser off`: turn it off.
- `/laser` or `/laser toggle`: switch the beam on/off.
- `/laser help`: show help.

Permission: `eyelaser.use` (enabled for all players by default).

## Build
Run `mvn clean package` with Java 8. The output is `target/EyeLaser.jar`.

Note: The beam is made with 1.12.2 particles, not a custom 3D laser texture.
