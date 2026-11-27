package com.pos.ui;

import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Módulo Clientes (incluye el fiado y los abonos). */
public class ClientesView extends VBox {

    public ClientesView() {
        ClientesPanel panel = new ClientesPanel();
        VBox.setVgrow(panel, Priority.ALWAYS);
        getChildren().add(panel);
    }
}
