package com.pos.modelo;

import java.math.BigDecimal;
import java.util.function.BiFunction;

public class DetalleVenta implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    //crear con clase private id, idVenta, idProducto, nombreProducto, cantidad, precioUnit, costoUnit los dos ultimo con BigDecimal
    private int id;
    private int idVenta;
    private int idProducto;
    private String nombreProducto;
    private BigDecimal cantidad = BigDecimal.ONE;
    private String unidad = "UND";   // unidad en que se vende este producto (UND, G, LB)
    private BigDecimal precioUnit;
    private BigDecimal costoUnit;
    private BigDecimal precioOriginal;   // el precio normal del producto (precioUnit puede bajarse al cobrar, nunca subirse)
    private Integer idCategoria;   // solo para calcular promociones del carrito

    public DetalleVenta(){
    }

    // El subtotal NO se guarda en el objeto: se calcula siempre a partir de precio y cantidad.
    // Así nunca puede quedar desactualizado si cambia la cantidad.

    public BigDecimal getSubtotal() {
        // BigDecimal.valueOf(int) convierte la cantidad para poder multiplicar.
        return precioUnit.multiply(cantidad);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad == null || unidad.isBlank() ? "UND" : unidad; }

    public BigDecimal getPrecioUnit() {
        return precioUnit;
    }

    public void setPrecioUnit(BigDecimal precioUnit) {
        this.precioUnit = precioUnit;
    }

    public BigDecimal getPrecioOriginal() { return precioOriginal == null ? precioUnit : precioOriginal; }
    public void setPrecioOriginal(BigDecimal p) { this.precioOriginal = p; }

    public BigDecimal getCostoUnit() {
        return costoUnit;
    }

    public void setCostoUnit(BigDecimal costoUnit) {
        this.costoUnit = costoUnit;
    }

    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }

    @Override
    public String toString(){
        return Unidad.formatear(cantidad, unidad) + " x " + nombreProducto + " = " + getSubtotal();
    }
}
