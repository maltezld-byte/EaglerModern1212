# EaglerModern1212

Plugin de contenido inspirado en Minecraft 1.21.2, recreado para servidores Paper/Spigot 1.12.2 y Java 8. No convierte el servidor en Minecraft 1.21.2 ni agrega entidades nativas nuevas: utiliza entidades y materiales disponibles en 1.12.2.

## Requisitos
- Paper o Spigot 1.12.2
- Java 8
- Maven para compilar

## Compilar
En la carpeta del proyecto ejecuta:

```bash
mvn clean package
```

El JAR esperado se genera en `target/EaglerModern1212.jar`.

## Comandos
- `/em1212` — ayuda
- `/em1212 give espada`
- `/em1212 give martillo`
- `/em1212 give arco`
- `/em1212 spawn guardian`
- `/em1212 spawn bruto`
- `/em1212 arena setspawn` — guarda la entrada de la arena
- `/em1212 arena join` — teletransporta al punto guardado
- `/em1212 reload` — recarga config.yml

Los comandos de administración requieren `eaglermodern.admin` (por defecto, operadores).

## Estado actual
Base inicial en desarrollo. Los tres objetos y las dos criaturas se crean desde la clase Java. La arena guarda y utiliza un punto de entrada sencillo. Los archivos YAML de objetos y criaturas documentan las definiciones iniciales, pero todavía no controlan dinámicamente las características del juego.

Aún falta compilar y probar en un servidor Paper 1.12.2 real antes de instalarlo en producción.