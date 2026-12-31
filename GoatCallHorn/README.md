# GoatCallHorn

Plugin independiente que recrea el **Goat Call Horn** inspirado en Minecraft 1.21.2 para servidores **Paper/Spigot 1.12.2**, Java 8 y EaglercraftX.

## Compatibilidad y limitaciones
Minecraft 1.12.2 no incluye cabras, cuernos de cabra ni los sonidos originales de los cuernos. Para mantener compatibilidad, el objeto se representa con una vara de blaze renombrada y marcada con lore. Al usarlo reproduce sonidos existentes en 1.12.2, genera partículas y anuncia la llamada a jugadores cercanos. No añade un objeto nativo de 1.21.2 ni requiere modificaciones del cliente Eaglercraft.

## Requisitos
- Paper o Spigot 1.12.2
- Java 8
- EaglercraftX puede conectarse al servidor sin instalar nada en el cliente.

## Compilar
Desde la carpeta `GoatCallHorn`:
```bash
mvn clean package
```
El archivo resultante será `target/GoatCallHorn.jar`.

## Instalar
1. Copia `GoatCallHorn.jar` a la carpeta `plugins` del servidor.
2. Reinicia el servidor.
3. Ejecuta `/callhorn give` como operador.
4. Haz clic derecho con el cuerno en la mano.

## Comandos y permisos
- `/callhorn give` — entrega el cuerno. Permiso: `goatcallhorn.give` (por defecto OP).
- `/callhorn reload` — recarga la configuración. Permiso: `goatcallhorn.give`.
- `goatcallhorn.use` — permite utilizar el cuerno (por defecto todos).

Configura `cooldown-seconds` y `sound-radius` en `plugins/GoatCallHorn/config.yml`.

El código apunta a la API 1.12.2 y usa Java 8. Debe compilarse y probarse en tu servidor antes de considerarlo listo para producción.