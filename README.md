# EaglerModern1212

Plugin con contenido inspirado en Minecraft 1.21.2, recreado para Paper/Spigot 1.12.2 y Java 8. No convierte el servidor en Minecraft 1.21.2: utiliza entidades y materiales que ya existen en 1.12.2.

## Requisitos
- Paper o Spigot 1.12.2
- Java 8
- Maven para compilar

## Compilar
En la carpeta del proyecto ejecuta `mvn clean package`. El JAR esperado estará en `target/EaglerModern1212.jar`.

## Comandos
- `/em1212` — mostrar ayuda
- `/em1212 give espada|martillo|arco` — obtener objetos especiales
- `/em1212 spawn guardian|bruto|caballero` — invocar criatura
- `/em1212 boss guardian|caballero` — invocar un jefe
- `/em1212 arena setspawn` — guardar el punto de entrada de la arena
- `/em1212 arena join` — teletransportarse a la arena
- `/em1212 reload` — recargar config.yml

Los comandos de administración requieren el permiso `eaglermodern.admin`, asignado por defecto a operadores.

## Jefes de esta etapa
- **Guardián Ancestral:** gólem de hierro con nombre y vida aumentada.
- **Caballero Oscuro:** esqueleto wither equipado con espada de diamante y casco de hierro.
- Al derrotar un jefe, el jugador que lo mate recibe 5 diamantes y experiencia adicional.

## Estado
Funciones iniciales y comandos en desarrollo. Los archivos YAML documentan configuraciones; algunos valores aún están definidos directamente en Java. El proyecto todavía debe compilarse y probarse en un servidor Paper 1.12.2 antes de instalarlo en producción.