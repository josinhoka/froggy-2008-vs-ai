# Froggy: 2008 vs IA

El clásico juego de la rana que cruza la carretera, en dos versiones: mi práctica universitaria de 2008 y su modernización con un agente de IA (Claude Code). Los sprites y los sonidos son los mismos en ambas.

| 2008 (`main`) | 2026 (`modernizacion-ia`) |
|:---:|:---:|
| ![Versión de 2008](docs/version-2008.png) | ![Versión de 2026](docs/version-2026.png) |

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
| M | Silenciar |
| Q | Volver al inicio, desde la pausa o el final |

Para subir de nivel hay que cruzar 3 veces. Cada fila nueva da 10 puntos, cada cruce 100 más 5 por segundo sobrante, y cada nivel 250 multiplicados por su número.

## Comparativa

### Juego

| | 2008 | 2026 |
|---|---|---|
| Objetivo | Cruzar una vez | Superar niveles y batir el récord |
| Dificultad | 5 coches fijos | De 4 a 8 carriles, con más velocidad, más coches y menos tiempo en cada nivel |
| Vidas | 1 | 3 |
| Puntuación | No | Sí, con récord guardado en `~/.froggy/record.txt` |
| Pantallas | Empieza directamente; para repetir hay que reabrirlo | Inicio, pausa, nivel superado y fin, con opción de repetir |
| Pausa | No | Manual y automática al cambiar de ventana |
| Información en pantalla | Tiempo | Puntos, nivel, récord, vidas, tiempo y cruces |
| Movimiento | La rana cambia de posición de golpe | Salto animado y sprite orientado |
| Ventana | Tamaño fijo | Escalable |

### Código

| | 2008 | 2026 |
|---|---|---|
| Java | 1.6 | 21 (records, enums, `switch` con flechas) |
| Arquitectura | `Juego` reúne ventana, teclado, reglas, dibujo y audio | Modelo sin Swing, separado de vista, entrada, sonido y datos |
| Coches | Un hilo por coche | Datos que avanza un único bucle |
| Concurrencia | Los hilos de los coches y el de Swing comparten posiciones sin sincronizar | Juego y dibujo en el hilo de Swing; el audio, en el suyo |
| Colisiones | Las detecta cada coche mediante eventos y pueden repetirse en un mismo atropello | Se comprueban una vez por paso y cuestan una sola vida |
| Velocidad | Depende de la precisión de `sleep(40)` | Paso fijo de 1/120 s según el tiempo real |
| Dibujo | `paint(getGraphics())`, fuera del repintado de Swing | `paintComponent` con el doble búfer de Swing |
| Audio | `java.applet.AudioClip`, eliminado en Java 26 | `javax.sound.sampled` |
| Eventos | `PosicionXEvent` y `PosicionXListener` | Un enum `Evento` y un `Consumer` |
| Compilación | Manual | Maven Wrapper |
| Pruebas | Ninguna | 29 con JUnit 5; una comprueba que los niveles se pueden superar |

## Arquitectura

```
frogger
├── Main, Aplicacion   arranque y conexión de las piezas
├── BucleJuego         bucle de paso fijo
├── modelo             reglas, niveles, rana y coches (sin Swing)
├── vista              sprites, escenario y dibujo
├── entrada            teclado
├── sonido             reproducción de los WAV
└── datos              récord en disco
```

El teclado da órdenes al modelo, el bucle lo hace avanzar y la vista lo lee para dibujarlo. El modelo solo se comunica hacia fuera emitiendo eventos, por eso se puede probar sin abrir una ventana.

## Desarrollo

```
./mvnw verify
```

En Windows, `mvnw.cmd verify`. Si la descarga falla con un error `PKIX`, probablemente un antivirus inspecciona el tráfico HTTPS; define antes `MAVEN_OPTS=-Djavax.net.ssl.trustStoreType=Windows-ROOT`, como hace `jugar.cmd`.

El código original está intacto en la rama [`main`](../../tree/main), y el historial de esta rama muestra la transformación paso a paso.
