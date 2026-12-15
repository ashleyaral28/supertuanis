package com.supertuanis.repository;

import com.supertuanis.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    // Listado administrativo con los datos del usuario
    @EntityGraph(attributePaths = {"usuario"})
    List<Pedido> findAllByOrderByFechaDesc();

    // Pedidos de un cliente específico
    List<Pedido> findByUsuarioCorreoOrderByFechaDesc(String correo);

    // Buscar un pedido completo con usuario, detalles y productos
    @Query("""
        SELECT DISTINCT p
        FROM Pedido p
        LEFT JOIN FETCH p.usuario
        LEFT JOIN FETCH p.detalles d
        LEFT JOIN FETCH d.producto
        WHERE p.idPedido = :id
    """)
    Optional<Pedido> buscarPedidoCompleto(@Param("id") Integer id);
}
