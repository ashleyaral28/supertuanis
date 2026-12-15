package com.supertuanis.service;

import com.supertuanis.domain.Pedido;
import com.supertuanis.repository.PedidoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PedidoAdminService {

    private final PedidoRepository pedidoRepository;

    // Listar todos los pedidos del supermercado
    @Transactional(readOnly = true)
    public List<Pedido> listarPedidos() {
        return pedidoRepository.findAllByOrderByFechaDesc();
    }

    // Obtener un pedido con todos sus datos
    @Transactional(readOnly = true)
    public Pedido obtenerPedidoCompleto(Integer idPedido) {

        return pedidoRepository.buscarPedidoCompleto(idPedido)
                .orElseThrow(() -> new RuntimeException(
                        "No se encontró el pedido."
                ));
    }

    // Actualizar el estado del pedido
    @Transactional
    public void actualizarEstado(Integer idPedido, String estado) {

        List<String> estadosPermitidos = List.of(
                "Pendiente",
                "En preparación",
                "Enviado",
                "Entregado"
        );

        if (estado == null || !estadosPermitidos.contains(estado)) {
            throw new IllegalArgumentException(
                    "El estado seleccionado no es válido."
            );
        }

        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new RuntimeException(
                        "No se encontró el pedido."
                ));

        pedido.setEstado(estado);

        pedidoRepository.save(pedido);
    }
}
