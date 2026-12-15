package com.supertuanis.controller;

import com.supertuanis.domain.RegistroForm;
import com.supertuanis.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AccesoController {

    private final UsuarioService usuarioService;

    // HU-02
    @GetMapping("/login")
    public String login() {
        return "/acceso/login";
    }

    // HU-01
    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("registro", new RegistroForm());
        return "/acceso/registro";
    }

    @PostMapping("/registro")
    public String guardar(@Valid @ModelAttribute("registro") RegistroForm registro,
            BindingResult result, RedirectAttributes redirectAttributes) {

        if (registro.getPassword() != null
                && !registro.getPassword().equals(registro.getConfirmar())) {
            result.rejectValue("confirmar", "noCoincide", "Las contraseñas no coinciden.");
        }

        if (result.hasErrors()) {
            return "/acceso/registro";
        }

        try {
            usuarioService.registrar(registro);
        } catch (IllegalStateException e) {
            result.rejectValue("correo", "duplicado", e.getMessage());
            return "/acceso/registro";
        }

        redirectAttributes.addFlashAttribute("todoOk",
                "Cuenta creada. Ya puede iniciar sesión.");
        return "redirect:/login";
    }
}
