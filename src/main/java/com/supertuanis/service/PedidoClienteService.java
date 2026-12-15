package com.supertuanis.service;

import com.supertuanis.domain.Pedido;
import com.supertuanis.repository.PedidoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PedidoClienteService {

    private final PedidoRepository pedidoRepository;

    @Transactional(readOnly = true)
    public List<Pedido> listarPedidosCliente(String correo) {
        return pedidoRepository.findByUsuarioCorreoOrderByFechaDesc(correo);
    }
}
