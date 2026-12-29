# Sistema de Vidas (Minecraft 1.12.2 / Forge)

Mod de servidor para Minecraft 1.12.2 que añade un sistema de vidas
multijugador, tal como lo definimos en la conversación.

## Importante: esto NO está compilado ni probado

Escribí todo el código fuente, pero mi entorno no tiene acceso a los
servidores de Minecraft Forge ni de Mojang (está en una red restringida),
así que no pude descargar el Forge MDK ni el jar de Minecraft para
compilarlo ni ejecutarlo. Es exactamente el mismo motivo por el que no
pude probar el datapack de la selva o el de TFC-BiomeGen en el juego.

El código usa las APIs reales de Forge 1.12.2 tal como las recuerdo, pero
hay 1-2 puntos marcados con comentarios "NOTA DE COMPILACIÓN" donde el
nombre exacto de un método puede variar ligeramente entre builds de
Forge. Si al compilar sale un error, pégamelo tal cual (igual que me
pasabas el `latest.log`) y te doy la línea corregida.

## Opción A: compilarlo en GitHub (sin instalar nada)

Esta carpeta ya incluye `.github/workflows/build.yml`, así que GitHub
puede compilarlo por ti:

1. Crea un repositorio en GitHub (puede ser privado) y sube todo el
   contenido de esta carpeta tal cual (incluida la carpeta `.github`).
2. Entra a la pestaña **Actions** del repositorio. Debería aparecer un
   workflow llamado "Compilar mod" ejecutándose solo (se dispara con
   cada push). Si no arrancó solo, ábrelo y pulsa **Run workflow**.
3. Espera a que termine (unos minutos; descarga el Forge MDK y el jar
   de Minecraft la primera vez).
4. Si termina en verde, abre esa ejecución y baja hasta **Artifacts**:
   ahí está `lifesystem-jar`, un .zip con el `.jar` ya compilado dentro.
5. Si termina en rojo (falló), abre el paso "Compilar..." y copia el
   error tal cual; pégamelo y te doy la corrección.

Esto funciona porque los servidores de GitHub sí tienen acceso a los
servidores de Forge y Mojang, al contrario que mi propio entorno.

## Opción B: compilarlo en tu propio PC

1. Necesitas Java 8 instalado.
2. Abre una terminal dentro de esta carpeta.
3. Ejecuta:
   - Windows: `gradlew.bat build`
   - Linux/Mac: `./gradlew build`
4. La primera vez, Gradle descarga el Forge MDK y el jar de Minecraft
   desde internet.
5. El `.jar` compilado queda en `build/libs/lifesystem-1.0.0.jar`.

## Cómo instalarlo

- Cópialo en la carpeta `mods` del **servidor** (o, en singleplayer, en
  la carpeta `mods` de tu instancia, ya que tu propio juego hace de
  servidor interno).
- **No hace falta instalarlo en el cliente de los demás jugadores.**
  Siguen necesitando Forge 1.12.2 (la misma versión que el servidor),
  pero no este jar en concreto.
- Funciona igual en modo offline/no premium: las vidas se guardan por el
  identificador (UUID) que Minecraft ya le da a cada nombre de jugador,
  sea offline o premium.

## Cómo funciona (resumen de las reglas acordadas)

- Todo jugador nuevo empieza con 10 vidas (configurable).
- Morir no resta vida al instante; se resta **al respawnear**.
- Puedes llegar a 0 vidas y seguir jugando con normalidad.
- Si mueres estando en 0, respawneas en modo espectador, con -1.
- Para volver a jugar, necesitas que alguien te regale 1 vida o más; en
  ese momento se te cambia a modo supervivencia automáticamente, estés
  donde estés.
- El número de vidas se ve en la lista de Tab, como un corazón rojo
  junto al nombre de cada jugador. Es la única forma de verlo.
- Los mensajes de chat son globales (los ve todo el servidor) y usan
  colores llamativos; se vuelven más graves en 1 vida, en 0 vidas, al
  morir definitivamente y al revivir.

## Comandos

- `/regalarvidas <jugador> <cantidad>` — cualquier jugador. Resta de tus
  propias vidas y se las suma al jugador indicado. No puedes regalar más
  de lo que tienes, ni 0 o negativos, ni regalarte a ti mismo.
- `/vidasadmin defecto <cantidad>` — operador. Cambia las vidas iniciales
  para jugadores nuevos (no afecta a los que ya existen).
- `/vidasadmin agregar <jugador> <cantidad>` — operador. Suma vidas.
- `/vidasadmin quitar <jugador> <cantidad>` — operador. Resta vidas.
- `/vidasadmin fijar <jugador> <cantidad>` — operador. Fija las vidas
  exactas de un jugador.
- `/vidasadmin fijartodos <cantidad>` — operador. Fija las vidas de
  todos los jugadores conectados en ese momento (no afecta a quien se
  conecte después).

## Limitación conocida (ya hablada y aceptada)

`fijartodos` solo afecta a los jugadores conectados en el momento de
ejecutarlo. Quien se conecte más tarde conserva el valor que tuviera
guardado de antes.
