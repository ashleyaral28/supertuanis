package com.supertuanis.controller;

import com.supertuanis.service.CarritoService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;

    @GetMapping("/listado")
    public String listado(Model model, Principal principal) {
        String correo = principal.getName();

        model.addAttribute("activa", "carrito");
        model.addAttribute("items", carritoService.getItems(correo));
        model.addAttribute("total", carritoService.getTotal(correo));

        return "/carrito/listado";
    }

    @PostMapping("/agregar/{idProducto}")
    public String agregar(@PathVariable Integer idProducto,
            Principal principal, RedirectAttributes redirectAttributes) {
        try {
            carritoService.agregarProducto(principal.getName(), idProducto);
            redirectAttributes.addFlashAttribute("todoOk", "Producto agregado al carrito.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito/listado";
    }

    @PostMapping("/modificar/{idProducto}")
    public String modificar(@PathVariable Integer idProducto,
            @RequestParam("cantidad") Integer cantidad,
            Principal principal, RedirectAttributes redirectAttributes) {
        try {
            carritoService.modificarCantidad(principal.getName(), idProducto, cantidad);
            redirectAttributes.addFlashAttribute("todoOk", "Cantidad actualizada.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito/listado";
    }

    @PostMapping("/eliminar/{idProducto}")
    public String eliminar(@PathVariable Integer idProducto, Principal principal) {
        carritoService.eliminarProducto(principal.getName(), idProducto);
        return "redirect:/carrito/listado";
    }
}
