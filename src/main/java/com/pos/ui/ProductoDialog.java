package com.pos.ui;

import com.pos.dao.CategoriaDAO;
import com.pos.dao.ProveedorDAO;
import com.pos.modelo.Categoria;
import com.pos.modelo.Producto;
import com.pos.modelo.Proveedor;
import com.pos.servicio.ProductoService;
import com.pos.util.Dinero;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.sql.SQLException;

/** Formulario para crear o editar un producto. Devuelve true si se guardó. */
public class ProductoDialog {

    private ProductoDialog() {
    }
    
    public static Producto ultimoGuardado;   // el último producto guardado con este formulario

    public static boolean abrir(Producto original) {
        return abrir(original, null);
    }

    // textoInicial: lo que se buscó y no existía; se pone en el código o en el nombre.
    public static boolean abrir(Producto original, String textoInicial) {
        boolean nuevo = original == null;
        ProductoService servicio = new ProductoService();

        TextField codigo = new TextField();
        TextField nombre = new TextField();
        TextField compra = new TextField();
        TextField venta = new TextField();
        TextField stock = new TextField();
        TextField minimo = new TextField();
        TextField marca = new TextField();
        TextField tamano = new TextField();
        TextField sabor = new TextField();
        DatePicker vencimiento = new DatePicker();
        vencimiento.setMaxWidth(Double.MAX_VALUE);
        vencimiento.setPromptText("Opcional");
        marca.setPromptText("Ej: Optimum Nutrition");
        tamano.setPromptText("Ej: 500, 5");
        ComboBox<String> medida = new ComboBox<>();
        medida.getItems().setAll("g", "kg", "lb", "oz", "ml", "L");
        medida.setValue("g");
        medida.setPrefWidth(90);
        HBox contenido2 = new HBox(8, tamano, medida);
        HBox.setHgrow(tamano, Priority.ALWAYS);
        sabor.setPromptText("Ej: Vainilla");
        ComboBox<Categoria> categoria = new ComboBox<>();
        ComboBox<Proveedor> proveedor = new ComboBox<>();
        categoria.setPromptText("Sin categoría");
        proveedor.setPromptText("Sin proveedor");
        categoria.setMaxWidth(Double.MAX_VALUE);
        proveedor.setMaxWidth(Double.MAX_VALUE);
        try {
            categoria.getItems().setAll(new CategoriaDAO().listar());
            proveedor.getItems().setAll(new ProveedorDAO().listar());
        } catch (SQLException e) {
            Mensajes.error("No se pudieron cargar las categorías y proveedores.\n" + e.getMessage());
        }

        if (nuevo) {
            stock.setText("0");
            minimo.setText("0");
            if (textoInicial != null && !textoInicial.isBlank()) {
                if (textoInicial.contains(" ") || !textoInicial.matches(".*\\d.*")) {
                    nombre.setText(textoInicial);   // con espacios o sin números: es un nombre
                } else {
                    codigo.setText(textoInicial);   // sin espacios y con números: es un código
                }
            }
        } else {
            codigo.setText(original.getCodigo());
            nombre.setText(original.getNombre());
            compra.setText(Dinero.plano(original.getPrecioCompra()));
            venta.setText(Dinero.plano(original.getPrecioVenta()));
            stock.setText(com.pos.modelo.Unidad.numero(original.getStock()));
            minimo.setText(com.pos.modelo.Unidad.numero(original.getStockMinimo()));
            marca.setText(original.getMarca());
            String cap = original.getCapacidad() == null ? "" : original.getCapacidad().trim();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("^([0-9]+[.,]?[0-9]*)\\s*([A-Za-z]+)$").matcher(cap);
            String med = m.matches() ? medidaConocida(m.group(2)) : null;
            if (med != null) {
                tamano.setText(m.group(1));
                medida.setValue(med);
            } else {
                tamano.setText(cap);
            }
            sabor.setText(original.getSabor());
            vencimiento.setValue(original.getFechaVencimiento());
            for (Categoria c : categoria.getItems()) {
                if (original.getIdCategoria() != null && c.getId() == original.getIdCategoria()) {
                    categoria.setValue(c);
                }
            }
            for (Proveedor p : proveedor.getItems()) {
                if (original.getIdProveedor() != null && p.getId() == original.getIdProveedor()) {
                    proveedor.setValue(p);
                }
            }
            // El stock de un producto existente solo cambia con compras, ventas o ajustes de inventario.
            stock.setDisable(true);
        }

        GridPane formulario = new GridPane();
        formulario.setHgap(12);
        formulario.setVgap(10);
        formulario.setPadding(new Insets(6, 0, 0, 0));
        agregar(formulario, 0, "Código", codigo, "Nombre", nombre);
        agregar(formulario, 1, "Categoría", categoria, "Proveedor", proveedor);
        agregar(formulario, 2, "Precio de compra", compra, "Precio de venta", venta);
        agregar(formulario, 3, nuevo ? "Stock inicial" : "Stock actual", stock, "Stock mínimo", minimo);
        agregar(formulario, 4, "Marca", marca, "Contenido del envase (ej: 500 g, 5 lb)", contenido2);
        agregar(formulario, 5, "Sabor", sabor, "Fecha de vencimiento", vencimiento);

        Label error = new Label();
        error.getStyleClass().add("error-texto");
        error.setWrapText(true);
        VBox contenido = new VBox(10, formulario, error);
        contenido.setPrefWidth(520);

        ButtonType guardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle(Marca.PRODUCTO);
        dialogo.setHeaderText(nuevo ? "Nuevo producto" : "Editar producto");
        dialogo.getDialogPane().setContent(contenido);
        dialogo.getDialogPane().getStylesheets().add(Mensajes.CSS);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, guardar);

        boolean[] guardado = {false};
        // Al pulsar Guardar se valida; si hay un error se muestra y la ventana NO se cierra.
        dialogo.getDialogPane().lookupButton(guardar).addEventFilter(ActionEvent.ACTION, e -> {
            try {
                Producto p = new Producto();
                if (!nuevo) {
                    p.setId(original.getId());
                }
                p.setCodigo(codigo.getText());
                p.setNombre(nombre.getText());
                Categoria c = categoria.getValue();
                Proveedor pv = proveedor.getValue();
                p.setIdCategoria(c == null ? null : c.getId());
                p.setIdProveedor(pv == null ? null : pv.getId());
                p.setPrecioCompra(compra.getText().isBlank() ? BigDecimal.ZERO : Dinero.parsear(compra.getText()));
                p.setPrecioVenta(Dinero.parsear(venta.getText()));
                p.setUnidad(com.pos.modelo.Unidad.UND);   // siempre se vende por envase (pote, bolsa...)
                p.setStock(cantidad(stock.getText(), "El stock", p.getUnidad()));
                p.setStockMinimo(cantidad(minimo.getText(), "El stock mínimo", p.getUnidad()));
                p.setActivo(true);
                p.setMarca(marca.getText());
                String cont = tamano.getText() == null ? "" : tamano.getText().trim();
                p.setCapacidad(cont.isEmpty() ? null : cont + " " + medida.getValue());
                p.setSabor(sabor.getText());
                p.setFechaVencimiento(vencimiento.getValue());
                servicio.guardar(p);
                ultimoGuardado = p;
                guardado[0] = true;
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
                e.consume();
            } catch (SQLException ex) {
                error.setText("Error de base de datos: " + ex.getMessage());
                e.consume();
            }
        });

        dialogo.showAndWait();
        return guardado[0];
    }

    // "libras", "lb", "gr", "kilos"... -> la medida del desplegable (g, kg, lb, oz, ml, L); null si no se reconoce.
    private static String medidaConocida(String t) {
        String x = t.toLowerCase();
        if (x.startsWith("lib") || x.equals("lb") || x.equals("lbs")) return "lb";
        if (x.startsWith("kil") || x.equals("kg") || x.equals("kgs")) return "kg";
        if (x.equals("g") || x.startsWith("gr")) return "g";
        if (x.equals("oz") || x.startsWith("onz")) return "oz";
        if (x.equals("ml")) return "ml";
        if (x.equals("l") || x.startsWith("lit")) return "L";
        return null;
    }

    // Una fila del formulario con dos campos lado a lado, cada uno con su etiqueta encima.
    private static void agregar(GridPane g, int fila, String etiqueta1, javafx.scene.Node campo1,
                                String etiqueta2, javafx.scene.Node campo2) {
        g.add(conEtiqueta(etiqueta1, campo1), 0, fila);
        g.add(conEtiqueta(etiqueta2, campo2), 1, fila);
        GridPane.setHgrow(g.getChildren().get(g.getChildren().size() - 2), Priority.ALWAYS);
        GridPane.setHgrow(g.getChildren().get(g.getChildren().size() - 1), Priority.ALWAYS);
    }

    private static VBox conEtiqueta(String texto, javafx.scene.Node campo) {
        Label l = new Label(texto);
        l.getStyleClass().add("etiqueta-campo");
        VBox caja = new VBox(4, l, campo);
        caja.setPrefWidth(250);
        return caja;
    }

    // Una cantidad: entera si el producto se vende por unidad; con decimales (0,5) si es por gramo o libra.
    private static BigDecimal cantidad(String texto, String nombre, String unidad) {
        BigDecimal c = com.pos.modelo.Unidad.leer(texto);
        if (c == null) {
            throw new IllegalArgumentException(nombre + " debe ser un número.");
        }
        if (c.signum() < 0) {
            throw new IllegalArgumentException(nombre + " no puede ser negativo.");
        }
        if (com.pos.modelo.Unidad.decimales(unidad) == 0 && c.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException(nombre + " debe ser un número entero cuando se vende por unidad.");
        }
        return c.setScale(3, java.math.RoundingMode.HALF_UP);
    }
}
