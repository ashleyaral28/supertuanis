package com.supertuanis.repository;

import com.supertuanis.domain.CarritoItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarritoItemRepository
        extends JpaRepository<CarritoItem, Integer> {

    List<CarritoItem> findByUsuarioCorreoOrderByIdItemAsc(String correo);

    Optional<CarritoItem> findByUsuarioCorreoAndProductoIdProducto(
            String correo, Integer idProducto);

    void deleteByUsuarioCorreo(String correo);
}
