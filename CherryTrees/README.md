# CherryTrees
Plugin decorativo de arboles de cerezo para Paper/Spigot 1.12.2, Java 8 y servidores Eaglercraft compatibles.

## Comandos
- `/cherry create`: crea un arbol en el bloque donde estas parado.
- `/cherry grove [cantidad]`: crea un pequeño bosquecillo (por defecto 6; maximo configurable).
- `/cherry help`: muestra ayuda.

## Compatibilidad visual
Minecraft 1.12.2 no contiene los bloques ni el bioma de cerezo de versiones modernas. Para mantener compatibilidad con Eaglercraft 1.12.2, este plugin construye arboles decorativos usando troncos, hojas y lana rosa. No añade un bloque nativo nuevo ni cambia el cliente. Con `only-air: true` evita sobrescribir bloques existentes en el espacio de construccion.

## Instalacion
Compilar con Java 8 y Maven: `mvn clean package`. Copiar `target/CherryTrees.jar` a `plugins/` y reiniciar.
