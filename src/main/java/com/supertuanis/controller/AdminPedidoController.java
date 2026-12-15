package com.supertuanis.controller;

import com.supertuanis.service.PedidoAdminService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/pedidos")
@RequiredArgsConstructor
public class AdminPedidoController {

    private final PedidoAdminService pedidoAdminService;

    private static final List<String> ESTADOS = List.of(
            "Pendiente",
            "En preparación",
            "Enviado",
            "Entregado"
    );

    // Listado de pedidos
    @GetMapping("/listado")
    public String listado(Model model) {

        model.addAttribute(
                "pedidos",
                pedidoAdminService.listarPedidos()
        );

        model.addAttribute("estados", ESTADOS);

        return "admin/pedido/listado";
    }

    // Ver detalle de un pedido
    @GetMapping("/{idPedido}/detalle")
    public String detalle(
            @PathVariable Integer idPedido,
            Model model) {

        model.addAttribute(
                "pedido",
                pedidoAdminService.obtenerPedidoCompleto(idPedido)
        );

        return "admin/pedido/detalle";
    }

    // Actualizar estado
    @PostMapping("/{idPedido}/estado")
    public String actualizarEstado(
            @PathVariable Integer idPedido,
            @RequestParam String estado) {

        pedidoAdminService.actualizarEstado(idPedido, estado);

        return "redirect:/admin/pedidos/listado";
    }
}
