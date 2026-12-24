package frogger;

/**
 * Clase principal, desde la cual se introducir�n los coches en el juego, la rana...
 * @author Jose Carlos
 */
public class Main {

    /**
     * @param args
     */
    public static void main(String[] args) {
        int ancho = 540;
        int alto = 390;

        Juego j = new Juego(ancho, alto);
        Coche c = new Coche(50, 65, -10, ancho);
        Coche c2 = new Coche(80, 100, 8, ancho);
        Coche c3 = new Coche(0, 150, -3, ancho);
        Coche c4 = new Coche(200, 200, 10, ancho);
        Coche c5 = new Coche(150, 250, -7, ancho);


        j.addCoches(c);
        j.addCoches(c2);
        j.addCoches(c3);
        j.addCoches(c4);
        j.addCoches(c5);

        Rana rana = new Rana(205, 302);
        j.setRana(rana);
        j.empezar();

    }
}
