package com.supertuanis.controller;

import com.supertuanis.domain.Producto;
import com.supertuanis.service.CategoriaService;
import com.supertuanis.service.ProductoService;

import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/catalogo")
public class CatalogoController {

    private static final BigDecimal PRECIO_MINIMO = BigDecimal.ZERO;
    private static final BigDecimal PRECIO_MAXIMO =
            new BigDecimal("99999999");

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    public CatalogoController(
            ProductoService productoService,
            CategoriaService categoriaService) {

        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/listado")
    public String listado(

            @RequestParam(name = "texto", defaultValue = "")
            String texto,

            @RequestParam(name = "idCategoria", defaultValue = "0")
            Integer idCategoria,

            @RequestParam(name = "marca", defaultValue = "")
            String marca,

            @RequestParam(name = "precio", defaultValue = "")
            String precio,

            Model model,

            HttpServletRequest request) {

        // =====================================================
        // Inicializar el token CSRF antes de renderizar la vista
        // =====================================================

        CsrfToken csrfToken =
                (CsrfToken) request.getAttribute(CsrfToken.class.getName());

        if (csrfToken != null) {

            // Fuerza la generación del token antes de que
            // Thymeleaf comience a procesar los formularios.
            csrfToken.getToken();

        }

        // =====================================================
        // HU-06: Búsqueda y filtrado de productos
        // =====================================================

        BigDecimal precioMin = PRECIO_MINIMO;
        BigDecimal precioMax = PRECIO_MAXIMO;

        // El rango llega como "min-max".
        // Ejemplo: 1000-2500.

        if (!precio.isBlank()) {

            try {

                String[] rango = precio.split("-");

                precioMin = new BigDecimal(rango[0]);
                precioMax = new BigDecimal(rango[1]);

            } catch (RuntimeException e) {

                precioMin = PRECIO_MINIMO;
                precioMax = PRECIO_MAXIMO;

            }
        }

        // =====================================================
        // Consultar productos
        // =====================================================

        List<Producto> productos = productoService.buscar(
                texto.trim(),
                idCategoria,
                marca,
                precioMin,
                precioMax
        );

        // =====================================================
        // Enviar información a Thymeleaf
        // =====================================================

        model.addAttribute("activa", "productos");

        model.addAttribute("productos", productos);

        model.addAttribute("totalProductos", productos.size());

        model.addAttribute(
                "categorias",
                categoriaService.getCategorias(true)
        );

        model.addAttribute(
                "marcas",
                productoService.getMarcas()
        );

        // =====================================================
        // Conservar los filtros seleccionados
        // =====================================================

        model.addAttribute("texto", texto);

        model.addAttribute("idCategoria", idCategoria);

        model.addAttribute("marca", marca);

        model.addAttribute("precio", precio);

        // =====================================================
        // Mostrar catálogo
        // =====================================================

        return "/catalogo/listado";
    }
}