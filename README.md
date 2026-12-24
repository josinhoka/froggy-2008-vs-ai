# Froggy: 2008 vs IA

El clásico juego de la rana que cruza la carretera, en dos versiones: mi práctica universitaria de 2008 y su evolución moderna con ayuda de IA.

| Rama | Contenido |
|------|-----------|
| `main` | La práctica original de 2008 (Java 1.6 / Swing), con el código intacto |
| `modernizacion-ia` | La evolución moderna desarrollada con IA |

## Ejecutar la versión de 2008

```
java -jar src/rana.jar
```

Mueve la rana con las flechas del teclado y cruza la carretera antes de que se agoten los 30 segundos.

El código usa `java.applet`, una API obsoleta que se eliminó en Java 26, así que necesita Java 25 o anterior. Probado con Java 21.

## Estructura

- `src/frogger/`: código fuente original, imágenes y sonidos
- `src/rana.jar`: ejecutable original, compilado en 2008
