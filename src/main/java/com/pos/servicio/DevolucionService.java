package com.pos.servicio;

import com.pos.dao.DevolucionDAO;
import com.pos.modelo.Caja;
import com.pos.modelo.DetalleVenta;
import com.pos.modelo.Usuario;
import com.pos.modelo.Venta;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Devolver productos de una venta: se reembolsa lo proporcional al descuento que tuvo la venta. */
public class DevolucionService {

    // Una línea de la venta y cuántas unidades todavía se pueden devolver.
    public record Linea(int idProducto, String nombre, BigDecimal precioUnit, BigDecimal vendidas, BigDecimal yaDevueltas, String unidad) {
        public BigDecimal disponibles() {
            return vendidas.subtract(yaDevueltas);
        }
    }

    private final DevolucionDAO dao = new DevolucionDAO();
    private final CajaService cajaService = new CajaService();

    public List<Linea> lineas(Venta v) throws SQLException {
        Map<Integer, BigDecimal> hechas = dao.yaDevueltas(v.getId());
        List<Linea> lista = new ArrayList<>();
        for (DetalleVenta d : v.getDetalles()) {
            lista.add(new Linea(d.getIdProducto(), d.getNombreProducto(), d.getPrecioUnit(), d.getCantidad(),
                    hechas.getOrDefault(d.getIdProducto(), BigDecimal.ZERO), d.getUnidad()));
        }
        return lista;
    }

    // reembolso = round( Σ precio x cantidad x (total / subtotal) )  → respeta promociones y descuentos de la venta.
    public BigDecimal reembolso(Venta v, List<Linea> lineas, Map<Integer, BigDecimal> cantidades) {
        if (v.getSubtotal().signum() == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal suma = BigDecimal.ZERO;
        for (Linea l : lineas) {
            BigDecimal c = cantidades.getOrDefault(l.idProducto(), BigDecimal.ZERO);
            suma = suma.add(l.precioUnit().multiply(c));
        }
        return suma.multiply(v.getTotal()).divide(v.getSubtotal(), 0, RoundingMode.HALF_UP);
    }

    public BigDecimal devolver(Usuario usuario, Venta v, Map<Integer, BigDecimal> cantidades, String metodo) throws SQLException {
        if (!usuario.puedeAnularVentas()) {
            throw new IllegalStateException("No tienes permiso para hacer devoluciones.");
        }

        if ("ANULADA".equals(v.getEstado())) {
            throw new IllegalStateException("La venta está anulada; no se puede devolver nada de ella.");
        }
        List<Linea> lineas = lineas(v);
        BigDecimal total = BigDecimal.ZERO;
        for (Linea l : lineas) {
            BigDecimal c = cantidades.getOrDefault(l.idProducto(), BigDecimal.ZERO);
            if (c.signum() < 0 || c.compareTo(l.disponibles()) > 0) {
                throw new IllegalArgumentException("De " + l.nombre() + " solo se pueden devolver "
                        + com.pos.modelo.Unidad.formatear(l.disponibles(), l.unidad()) + ".");
            }
            total = total.add(c);
        }
        if (total.signum() == 0) {
            throw new IllegalArgumentException("Elige al menos una cantidad para devolver.");
        }
        if ("FIADO".equals(metodo) && v.getIdCliente() == null) {
            throw new IllegalArgumentException("La venta no tiene cliente para descontar de su deuda.");
        }
        BigDecimal monto = reembolso(v, lineas, cantidades);
        Integer idCaja = null;
        if ("EFECTIVO".equals(metodo)) {   // el efectivo sale de la caja de quien devuelve
            Caja caja = cajaService.cajaAbierta(usuario);
            if (caja == null) {
                throw new IllegalStateException("Abre tu caja para devolver en efectivo.");
            }
            idCaja = caja.getId();
        }
        dao.guardar(v.getId(), usuario.getId(), idCaja, metodo, monto, cantidades);
        AuditoriaService.registrar(usuario, "Devolución de venta", v.getNumero() + " · " + monto.toPlainString() + " en " + metodo);
        return monto;
    }
}
