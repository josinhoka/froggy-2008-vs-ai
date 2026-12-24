package frogger.vista;

import frogger.datos.TablaRecords;
import frogger.modelo.Estadisticas;
import frogger.modelo.Juego;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Pantallas superpuestas: inicio, pausa, nivel superado y fin de partida. */
final class Pantallas {
    private static final int ANCHO = Renderizador.ANCHO;
    private static final double CENTRO = ANCHO / 2.0;
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yy");
    private static final Color[] LETRAS_TITULO = {
        Paleta.VERDE, Paleta.AMARILLO, Paleta.MAGENTA, Paleta.CIAN, Paleta.VERDE, Paleta.AMARILLO,
    };

    private Pantallas() {
    }

    static void inicio(Graphics2D g, TablaRecords tabla, double reloj) {
        velo(g, 0.62);
        String titulo = "FROGGY";
        double punto = 10;
        double x = CENTRO - FuentePixel.ancho(titulo, punto) / 2;
        for (int i = 0; i < titulo.length(); i++) {
            double y = 84 + Math.sin(reloj * 3 + i * 0.7) * 6;
            FuentePixel.escribir(g, titulo.substring(i, i + 1), x + i * 6 * punto, y, punto, LETRAS_TITULO[i]);
        }
        if (reloj % 1 < 0.65) {
            FuentePixel.centrado(g, "PULSA ENTER PARA JUGAR", CENTRO, 186, 2.5, Paleta.BLANCO);
        }

        marco(g, 60, 222, ANCHO - 120, 168, Paleta.AMARILLO);
        FuentePixel.centrado(g, "MEJORES PUNTUACIONES", CENTRO, 238, 2.5, Paleta.AMARILLO);
        records(g, tabla, 270);

        marco(g, 60, 404, ANCHO - 120, 152, Paleta.CIAN);
        FuentePixel.centrado(g, "CONTROLES", CENTRO, 418, 2.5, Paleta.CIAN);
        control(g, "FLECHAS / WASD", "SALTAR", 448);
        control(g, "P / ESC", "PAUSA", 474);
        control(g, "M", "SONIDO SÍ / NO", 500);
        control(g, "Q", "SALIR AL INICIO", 526);
    }

    private static void records(Graphics2D g, TablaRecords tabla, double y) {
        List<TablaRecords.Marca> marcas = tabla.marcas();
        for (int i = 0; i < TablaRecords.PUESTOS; i++) {
            double fila = y + i * 22;
            Color color = i == 0 ? Paleta.VERDE : Paleta.BLANCO;
            FuentePixel.escribir(g, (i + 1) + ".", 84, fila, 2, Paleta.GRIS);
            if (i < marcas.size()) {
                TablaRecords.Marca marca = marcas.get(i);
                FuentePixel.escribir(g, "%06d".formatted(marca.puntos()), 124, fila, 2, color);
                FuentePixel.escribir(g, "NIVEL " + (marca.nivel() > 0 ? marca.nivel() : "-"), 226, fila, 2, color);
                FuentePixel.aLaDerecha(g, FECHA.format(marca.fecha()), ANCHO - 84, fila, 2, Paleta.GRIS);
            } else {
                FuentePixel.escribir(g, "------", 124, fila, 2, Paleta.GRIS);
            }
        }
    }

    private static void control(Graphics2D g, String tecla, String accion, double y) {
        double ancho = FuentePixel.ancho(tecla, 1.5) + 14;
        g.setColor(Paleta.NOCHE_CLARA);
        g.fill(new RoundRectangle2D.Double(84, y - 5, ancho, 21, 6, 6));
        g.setColor(Paleta.GRIS);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new RoundRectangle2D.Double(84, y - 5, ancho, 21, 6, 6));
        FuentePixel.escribir(g, tecla, 91, y, 1.5, Paleta.BLANCO);
        FuentePixel.escribir(g, accion, 250, y - 2, 2, Paleta.BLANCO);
    }

    static void pausa(Graphics2D g) {
        velo(g, 0.5);
        marco(g, 90, 210, ANCHO - 180, 190, Paleta.CIAN);
        FuentePixel.centrado(g, "PAUSA", CENTRO, 236, 8, Paleta.CIAN);
        FuentePixel.centrado(g, "ENTER  CONTINUAR", CENTRO, 322, 2.5, Paleta.BLANCO);
        FuentePixel.centrado(g, "Q  SALIR AL INICIO", CENTRO, 358, 2, Paleta.GRIS);
    }

    static void nivelSuperado(Graphics2D g, Juego juego) {
        int numero = juego.nivel().numero();
        marco(g, 40, 236, ANCHO - 80, 132, Paleta.VERDE);
        FuentePixel.centrado(g, "¡NIVEL " + numero + " SUPERADO!", CENTRO, 258, 4, Paleta.VERDE);
        FuentePixel.centrado(g, "PREMIO +" + Juego.PUNTOS_POR_NIVEL * numero, CENTRO, 304, 3, Paleta.AMARILLO);
        FuentePixel.centrado(g, "PREPÁRATE PARA EL NIVEL " + (numero + 1), CENTRO, 342, 2, Paleta.BLANCO);
    }

    static void fin(Graphics2D g, Juego juego, TablaRecords tabla, double reloj) {
        velo(g, 0.66);
        Estadisticas resumen = juego.estadisticas();
        FuentePixel.centrado(g, "GAME OVER", CENTRO, 88, 8, Paleta.ROJO);
        FuentePixel.centrado(g, "MIRA ANTES DE CRUZAR...", CENTRO, 158, 2, Paleta.GRIS);

        FuentePixel.centrado(g, resumen.puntos() + " PUNTOS", CENTRO, 194, 5, Paleta.BLANCO);
        int puesto = tabla.ultimoPuesto();
        if (puesto > 0) {
            String premio = puesto == 1 ? "¡NUEVO RÉCORD!" : "PUESTO " + puesto + " EN LA TABLA";
            Color color = reloj % 0.6 < 0.3 ? Paleta.AMARILLO : Paleta.MAGENTA;
            FuentePixel.centrado(g, premio, CENTRO, 244, 3, color);
        }

        marco(g, 80, 284, ANCHO - 160, 210, Paleta.MAGENTA);
        FuentePixel.centrado(g, "RESUMEN DE LA PARTIDA", CENTRO, 300, 2.5, Paleta.MAGENTA);
        dato(g, "NIVEL ALCANZADO", Integer.toString(resumen.nivel()), 336);
        dato(g, "CRUCES", Integer.toString(resumen.cruces()), 362);
        dato(g, "SALTOS", Integer.toString(resumen.saltos()), 388);
        dato(g, "MEJOR COMBO", resumen.mejorCombo() > 0 ? "X" + resumen.mejorCombo() : "-", 414);
        dato(g, "RELOJES", Integer.toString(resumen.relojes()), 440);
        dato(g, "TIEMPO JUGADO",
                "%d:%02d".formatted(resumen.segundos() / 60, resumen.segundos() % 60), 466);

        FuentePixel.centrado(g, "ENTER  JUGAR OTRA VEZ", CENTRO, 514, 2.5, Paleta.BLANCO);
        FuentePixel.centrado(g, "Q  SALIR AL INICIO", CENTRO, 545, 2, Paleta.GRIS);
    }

    private static void dato(Graphics2D g, String nombre, String valor, double y) {
        FuentePixel.escribir(g, nombre, 108, y, 2, Paleta.GRIS);
        FuentePixel.aLaDerecha(g, valor, ANCHO - 108, y, 2, Paleta.BLANCO);
    }

    /** Oscurece el tablero y le superpone las líneas de un monitor antiguo. */
    private static void velo(Graphics2D g, double alfa) {
        int arriba = Marcador.ALTO_CABECERA;
        int abajo = Renderizador.ALTO - Marcador.ALTO_PIE;
        g.setColor(Paleta.conAlfa(Paleta.NOCHE, alfa));
        g.fillRect(0, arriba, ANCHO, abajo - arriba);
        g.setColor(new Color(0, 0, 0, 45));
        for (int y = arriba; y < abajo; y += 4) {
            g.fillRect(0, y, ANCHO, 2);
        }
    }

    private static void marco(Graphics2D g, double x, double y, double ancho, double alto, Color color) {
        g.setColor(Paleta.conAlfa(Paleta.NOCHE, 0.82));
        g.fill(new Rectangle2D.Double(x, y, ancho, alto));
        g.setStroke(new BasicStroke(2));
        g.setColor(color);
        g.draw(new Rectangle2D.Double(x, y, ancho, alto));
        g.setColor(Paleta.conAlfa(color, 0.35));
        g.draw(new Rectangle2D.Double(x + 4, y + 4, ancho - 8, alto - 8));
    }
}
