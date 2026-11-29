package com.pos.ui;

import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.scene.transform.Scale;

/**
 * Adapta el programa a cualquier pantalla: la ventana se diseña para 1280 x 720 y, si la pantalla (o la ventana)
 * es más pequeña, todo se reduce en proporción para que se vea completo. En pantallas grandes no cambia nada.
 */
public class Escala extends Region {

    private static final double ANCHO = 1280;
    private static final double ALTO = 720;
    private static final double MINIMA = 0.5;   // no se reduce por debajo de la mitad (se volvería ilegible)

    private final Node contenido;
    private final Scale escala = new Scale(1, 1, 0, 0);

    public Escala(Node contenido) {
        this.contenido = contenido;
        contenido.getTransforms().add(escala);
        getChildren().add(contenido);
    }

    @Override
    protected void layoutChildren() {
        double w = getWidth();
        double h = getHeight();
        double s = Math.max(MINIMA, Math.min(1, Math.min(w / ANCHO, h / ALTO)));
        escala.setX(s);
        escala.setY(s);
        // El contenido se estira para ocupar toda la ventana una vez reducido.
        contenido.resizeRelocate(0, 0, w / s, h / s);
    }
}
