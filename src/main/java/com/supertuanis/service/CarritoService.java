package com.supertuanis.service;

import com.supertuanis.domain.CarritoItem;
import com.supertuanis.domain.Producto;
import com.supertuanis.repository.CarritoItemRepository;
import com.supertuanis.repository.ProductoRepository;
import com.supertuanis.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoItemRepository carritoItemRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<CarritoItem> getItems(String correo) {
        return carritoItemRepository.findByUsuarioCorreoOrderByIdItemAsc(correo);
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotal(String correo) {
        return getItems(correo).stream()
                .map(CarritoItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Agrega 1 unidad (o crea el renglón si no existe)
    @Transactional
    public void agregarProducto(String correo, Integer idProducto) {
        Producto producto = productoRepository.findById(idProducto)
                .filter(Producto::isActivo)
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));

        CarritoItem item = carritoItemRepository
                .findByUsuarioCorreoAndProductoIdProducto(correo, idProducto)
                .orElse(null);

        int nueva = (item == null ? 0 : item.getCantidad()) + 1;

        if (nueva > producto.getExistencias()) {
            throw new IllegalStateException(
                    "No hay más existencias de «" + producto.getDescripcion() + "».");
        }

        if (item == null) {
            item = new CarritoItem();
            item.setUsuario(usuarioRepository.findByCorreo(correo)
                    .orElseThrow(() -> new IllegalStateException("Usuario no encontrado.")));
            item.setProducto(producto);
        }

        item.setCantidad(nueva);
        carritoItemRepository.save(item);
    }

    // HU-05: modificar cantidad
    @Transactional
    public void modificarCantidad(String correo, Integer idProducto, Integer cantidad) {
        if (cantidad == null || cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1.");
        }

        CarritoItem item = carritoItemRepository
                .findByUsuarioCorreoAndProductoIdProducto(correo, idProducto)
                .orElseThrow(() -> new IllegalArgumentException("El producto no está en el carrito."));

        int disponibles = item.getProducto().getExistencias();

        if (cantidad > disponibles) {
            throw new IllegalStateException(
                    "Solo hay " + disponibles + " unidades disponibles.");
        }

        item.setCantidad(cantidad);
        carritoItemRepository.save(item);
    }

    @Transactional
    public void eliminarProducto(String correo, Integer idProducto) {
        carritoItemRepository
                .findByUsuarioCorreoAndProductoIdProducto(correo, idProducto)
                .ifPresent(carritoItemRepository::delete);
    }

    @Transactional
    public void limpiar(String correo) {
        carritoItemRepository.deleteByUsuarioCorreo(correo);
    }
}
