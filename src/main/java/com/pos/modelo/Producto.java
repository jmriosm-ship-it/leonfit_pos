package com.pos.modelo;

import java.math.BigDecimal;

/**
 * MODELO = una clase que representa UNA FILA de una tabla.
 * Producto <-> tabla "productos". Cada objeto Producto es un producto real
 * de la tienda (ej: "Cargador USB-C").
 *
 * Regla de oro: el modelo SOLO guarda datos. No habla con la base de datos
 * (eso lo hace el DAO) ni con la pantalla (eso lo hace el controlador).
 */
public class Producto implements java.io.Serializable {
    private static final long serialVersionUID = 1L;


    // Un atributo por cada columna de la tabla "productos".
    // private = nadie de afuera los toca directo, solo con getters/setters.
    private int id;
    private String codigo;            // código de barras o interno
    private String nombre;
    private Integer idCategoria;      // Integer (y no int) porque puede ser null = sin categoría
    private Integer idProveedor;
    private BigDecimal precioCompra;  // BigDecimal para dinero: double da errores de decimales
    private BigDecimal precioVenta;
    private BigDecimal stock = BigDecimal.ZERO;         // en la unidad del producto (puede tener decimales: 0,5 lb)
    private BigDecimal stockMinimo = BigDecimal.ZERO;
    private String unidad = "UND";                        // UND, G (gramo) o LB (libra)
    private boolean activo;
    private String marca;
    private String capacidad;             // tamaño / presentación del envase, ej: 300 g, 2 lb
    private String sabor;                 // ej: Vainilla, Chocolate
    private java.time.LocalDate fechaVencimiento;   // opcional

    // Constructor vacío: lo usa el DAO para crear el objeto y llenarlo con los setters.
    public Producto() {
    }

    // Método de ayuda: true si el stock ya está en el mínimo o por debajo (alerta de reposición).
    public boolean tieneStockBajo() {
        return stock.compareTo(stockMinimo) <= 0;
    }

    // ----- Getters y setters -----
    // get = leer el valor, set = cambiarlo.
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }

    public Integer getIdProveedor() { return idProveedor; }
    public void setIdProveedor(Integer idProveedor) { this.idProveedor = idProveedor; }

    public BigDecimal getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(BigDecimal precioCompra) { this.precioCompra = precioCompra; }

    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }

    public BigDecimal getStock() { return stock; }
    public void setStock(BigDecimal stock) { this.stock = stock; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad == null || unidad.isBlank() ? "UND" : unidad; }
    // Texto corto para mostrar junto a las cantidades: "und", "g" o "lb".
    public String getUnidadCorta() { return Unidad.corta(unidad); }

    public BigDecimal getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(BigDecimal stockMinimo) { this.stockMinimo = stockMinimo; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getCapacidad() { return capacidad; }
    public void setCapacidad(String capacidad) { this.capacidad = capacidad; }

    public String getSabor() { return sabor; }
    public void setSabor(String sabor) { this.sabor = sabor; }

    public java.time.LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(java.time.LocalDate f) { this.fechaVencimiento = f; }

    // Atajos para las pantallas: el estado del stock y los textos con su unidad ("2,5 lb").
    public boolean isAgotado() { return stock.signum() <= 0; }
    public boolean isBajo() { return stock.signum() > 0 && tieneStockBajo(); }
    public String getStockTexto() { return Unidad.formatear(stock, unidad); }
    public String getMinimoTexto() { return Unidad.formatear(stockMinimo, unidad); }

    // El nombre con su presentación y sabor: "proteina power 5 lb · Vainilla".
    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder(nombre == null ? "" : nombre);
        if (capacidad != null && !capacidad.isBlank()) {
            sb.append(' ').append(capacidad.trim());
        }
        if (sabor != null && !sabor.isBlank()) {
            sb.append(" · ").append(sabor.trim());
        }
        return sb.toString();
    }

    // toString: cómo se muestra el objeto cuando lo imprimes o está en una lista.
    @Override
    public String toString() {
        return codigo + " - " + getNombreCompleto();
    }
}
