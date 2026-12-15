package com.supertuanis.service;

import com.supertuanis.domain.Pedido;
import com.supertuanis.domain.PedidoDetalle;
import com.supertuanis.domain.Producto;
import com.supertuanis.repository.PedidoDetalleRepository;
import com.supertuanis.repository.PedidoRepository;
import com.supertuanis.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompraService {

    private final PedidoRepository pedidoRepository;
    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final ProductoRepository productoRepository;

    @Transactional
    public void confirmarCompra(Pedido pedido, List<PedidoDetalle> detalles) {

        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido no contiene productos.");
        }

        BigDecimal subtotal = BigDecimal.ZERO;

        for (PedidoDetalle detalle : detalles) {

            if (detalle.getCantidad() == null
                    || detalle.getCantidad() < 1) {
                throw new IllegalArgumentException(
                        "Cantidad de producto no válida.");
            }

            Producto producto = productoRepository
                    .findById(detalle.getProducto().getIdProducto())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Producto no encontrado."));

            if (!producto.isActivo()) {
                throw new IllegalStateException(
                        "El producto " + producto.getDescripcion()
                        + " ya no está disponible.");
            }

            if (producto.getExistencias() < detalle.getCantidad()) {
                throw new IllegalStateException(
                        "Inventario insuficiente para "
                        + producto.getDescripcion());
            }

            BigDecimal precio = producto.getPrecio();

            if (precio == null || precio.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalStateException(
                        "El precio del producto no es válido.");
            }

            detalle.setProducto(producto);
            detalle.setPrecio(precio);

            BigDecimal importe = precio.multiply(
                    BigDecimal.valueOf(detalle.getCantidad()));

            subtotal = subtotal.add(importe);

            producto.setExistencias(
                    producto.getExistencias() - detalle.getCantidad());

            productoRepository.save(producto);
        }

        pedido.setSubtotal(subtotal);

        if (pedido.getEnvio() == null) {
            pedido.setEnvio(BigDecimal.ZERO);
        }

        pedido.setTotal(subtotal.add(pedido.getEnvio()));

        pedidoRepository.save(pedido);

        for (PedidoDetalle detalle : detalles) {
            detalle.setPedido(pedido);
            pedidoDetalleRepository.save(detalle);
        }
    }
}
