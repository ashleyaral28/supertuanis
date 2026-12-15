package com.supertuanis.controller;

import com.supertuanis.domain.Pedido;
import com.supertuanis.domain.PedidoDetalle;
import com.supertuanis.service.CarritoService;
import com.supertuanis.service.CompraService;
import com.supertuanis.service.UsuarioService;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/compra")
@RequiredArgsConstructor
public class CompraController {

    private final CompraService compraService;
    private final CarritoService carritoService;
    private final UsuarioService usuarioService;

    @PostMapping("/confirmar")
    public String confirmarCompra(
            @RequestParam("metodoEntrega") String metodoEntrega,
            @RequestParam("metodoPago") String metodoPago,
            @RequestParam(value = "direccion", required = false) String direccion,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        String correo = principal.getName();

        // Validar método de entrega
        if (!"DOMICILIO".equals(metodoEntrega)
                && !"RETIRO".equals(metodoEntrega)) {

            redirectAttributes.addFlashAttribute(
                    "error", "El método de entrega seleccionado no es válido.");

            return "redirect:/carrito/listado";
        }

        // Validar método de pago
        if (!"SINPE".equals(metodoPago)
                && !"TARJETA".equals(metodoPago)
                && !"EFECTIVO".equals(metodoPago)) {

            redirectAttributes.addFlashAttribute(
                    "error", "El método de pago seleccionado no es válido.");

            return "redirect:/carrito/listado";
        }

        // Validar dirección cuando es entrega a domicilio
        if ("DOMICILIO".equals(metodoEntrega)) {

            if (direccion == null || direccion.isBlank()) {

                redirectAttributes.addFlashAttribute(
                        "error", "Debe ingresar una dirección de entrega.");

                return "redirect:/carrito/listado";
            }

            direccion = direccion.trim();

            if (direccion.length() > 255) {

                redirectAttributes.addFlashAttribute(
                        "error", "La dirección no puede superar los 255 caracteres.");

                return "redirect:/carrito/listado";
            }

        } else {
            // Para retiro en supermercado no se necesita dirección
            direccion = null;
        }

        var items = carritoService.getItems(correo);

        if (items.isEmpty()) {
            return "redirect:/carrito/listado";
        }

        BigDecimal total = carritoService.getTotal(correo);

        Pedido pedido = new Pedido();

        pedido.setUsuario(usuarioService.getPorCorreo(correo));
        pedido.setFecha(LocalDateTime.now());
        pedido.setMetodoEntrega(metodoEntrega);
        pedido.setMetodoPago(metodoPago);
        pedido.setDireccion(direccion);
        pedido.setSubtotal(total);
        pedido.setEnvio(BigDecimal.ZERO);
        pedido.setTotal(total);

        var detalles = new ArrayList<PedidoDetalle>();

        for (var item : items) {

            var detalle = new PedidoDetalle();

            detalle.setProducto(item.getProducto());
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecio(item.getProducto().getPrecio());

            detalles.add(detalle);
        }

        try {

            compraService.confirmarCompra(pedido, detalles);

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());

            return "redirect:/carrito/listado";
        }

        carritoService.limpiar(correo);

        redirectAttributes.addFlashAttribute("pedido", pedido);
        redirectAttributes.addFlashAttribute("detalles", detalles);

        return "redirect:/compra/comprobante";
    }

    @GetMapping("/comprobante")
    public String comprobante(Model model) {

        if (!model.containsAttribute("pedido")
                || !model.containsAttribute("detalles")) {

            return "redirect:/";
        }

        return "compra/comprobante";
    }
}
