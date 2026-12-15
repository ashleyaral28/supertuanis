package com.supertuanis.controller;

import com.supertuanis.service.PedidoClienteService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/mis-pedidos")
@RequiredArgsConstructor
public class PedidoClienteController {

    private final PedidoClienteService pedidoClienteService;

    @GetMapping
    public String listarPedidos(Principal principal, Model model) {

        if (principal == null) {
            return "redirect:/login";
        }

        String correo = principal.getName();

        model.addAttribute(
                "pedidos",
                pedidoClienteService.listarPedidosCliente(correo)
        );

        return "clientes/pedidos";
    }
}
