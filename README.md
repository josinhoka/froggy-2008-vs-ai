# Froggy: 2008 vs IA

El clásico juego de la rana que cruza la carretera, en tres etapas: mi práctica universitaria de 2008 y dos evoluciones hechas con un agente de IA (Claude Code).

| 2008 | Modernización | Salto audiovisual |
|:---:|:---:|:---:|
| [`main`](../../tree/main) | [`modernizacion-ia`](../../tree/modernizacion-ia) | `modernizacion-ia-audiovisual` |
| ![Versión de 2008](docs/version-2008.png) | ![Versión modernizada](docs/version-2026.png) | ![Versión audiovisual](docs/audiovisual-juego.png) |

En esta rama no hay ningún recurso externo: los gráficos, la tipografía y el sonido se generan por código.

| Inicio | Fin de partida |
|:---:|:---:|
| ![Pantalla de inicio](docs/audiovisual-inicio.png) | ![Fin de partida](docs/audiovisual-fin.png) |

## Jugar

Solo necesitas un JDK 21 o posterior. La primera vez se descarga Maven automáticamente.

| Sistema | Comando |
|---------|---------|
| Windows | `jugar.cmd` |
| Linux / macOS | `./jugar.sh` |

| Tecla | Acción |
|-------|--------|
| Flechas o WASD | Saltar |
| Enter o Espacio | Empezar o continuar |
| P o Esc | Pausa |
| M | Activar o silenciar el sonido |
| Q | Volver al inicio, desde la pausa o el final |

### Puntuación

| Acción | Puntos |
|--------|--------|
| Avanzar a una fila nueva | 10 |
| Combo: 3 o más avances seguidos | De 10 en adelante, 5 más por cada avance |
| Recoger un reloj | 50, y 5 segundos extra |
| Cruzar | 100, más 5 por segundo restante |
| Superar un nivel (3 cruces) | 250 por el número de nivel |

## Comparativa

### Juego

| | 2008 | Modernización | Audiovisual |
|---|---|---|---|
| Objetivo | Cruzar una vez | Niveles y récord | Niveles, combos y tabla de récords |
| Dificultad | 5 coches fijos | De 4 a 8 carriles, cada vez más rápidos | Igual, con vehículos de distinta longitud |
| Vidas | 1 | 3 | 3 |
| Récords | No | La mejor puntuación | Las 5 mejores, con nivel y fecha |
| Tiempo extra | No | No | Relojes en el tablero |
| Fin de partida | Un cartel | Puntos y opción de repetir | Resumen con estadísticas |

### Imagen y sonido

| | 2008 | Modernización | Audiovisual |
|---|---|---|---|
| Vehículos | 2 GIF | Los mismos GIF | Deportivos, berlinas, taxis y camiones vectoriales, con faros y luces de freno |
| Escenario | 1 GIF | Recortes del mismo GIF | Asfalto con textura, bordillos con relieve y estanque animado |
| Efectos | No | Salto animado | Partículas, sacudida de pantalla y textos flotantes |
| Tipografía | Del sistema | Del sistema | De puntos, definida en código |
| Sonido | 5 WAV | Los mismos WAV | Sintetizador de 8 bits en tiempo real |
| Archivos de imagen y sonido | 12 | 12 | 0 |

### Código

| | 2008 | Modernización | Audiovisual |
|---|---|---|---|
| Java | 1.6 | 21 | 21, con interfaces selladas y patrones de registro |
| Arquitectura | `Juego` lo reúne casi todo | Modelo separado de vista, entrada, sonido y datos | La misma, ampliada |
| Coches | Un hilo por coche | Datos que avanza un único bucle | Igual |
| Velocidad | Depende de `sleep(40)` | Paso fijo de 1/120 s | Igual |
| Dibujo | `paint(getGraphics())` | `paintComponent` con doble búfer | Igual, con el fondo guardado a la resolución de la pantalla |
| Eventos | `PosicionXEvent` y `PosicionXListener` | Un enum | Registros con puntos y posición |
| Pruebas | Ninguna | 29 | 41 |

## Cómo funciona

```
frogger
├── Main, Aplicacion   arranque y conexión de las piezas
├── BucleJuego         bucle de paso fijo
├── modelo             reglas, niveles, rana y vehículos (sin Swing)
├── vista              dibujo, partículas, textos y pantallas
├── entrada            teclado
├── sonido             sintetizador y partituras
└── datos              tabla de récords
```

El modelo no sabe nada de la vista ni del audio: emite eventos como `Combo` o `VidaPerdida`, y cada parte reacciona a su manera. Un atropello, por ejemplo, lanza a la vez partículas, un texto y un sonido.

- **Gráficos:** el suelo se pinta una vez por nivel; los vehículos, la rana y el agua se redibujan en cada fotograma. En el equipo de desarrollo se midieron unos 63 FPS en la ventana real.
- **Sonido:** cada efecto es una partitura de ondas cuadradas, triangulares o ruido (`Efecto.java`). Un hilo propio mezcla las voces en bloques de 10 ms. Sin tarjeta de sonido, el juego sigue en silencio.
- **Récords:** se guardan en `~/.froggy/records.txt`. Si existe el récord de la versión anterior, se incorpora a la tabla.

## Desarrollo

```
./mvnw verify
```

En Windows, `mvnw.cmd verify`. Si la descarga falla con un error `PKIX`, probablemente un antivirus inspecciona el tráfico HTTPS; define antes `MAVEN_OPTS=-Djavax.net.ssl.trustStoreType=Windows-ROOT`, como hace `jugar.cmd`.

El código original está intacto en `main`, y el historial muestra la transformación paso a paso.
