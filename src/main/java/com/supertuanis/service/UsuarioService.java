package com.supertuanis.service;

import com.supertuanis.domain.RegistroForm;
import com.supertuanis.domain.Usuario;
import com.supertuanis.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // HU-01: registro de cliente
    @Transactional
    public Usuario registrar(RegistroForm form) {
        String correo = form.getCorreo().trim().toLowerCase();

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalStateException("Ya existe una cuenta con ese correo.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(form.getNombre().trim());
        usuario.setApellidos(form.getApellidos().trim());
        usuario.setCorreo(correo);
        usuario.setTelefono(form.getTelefono() == null || form.getTelefono().isBlank()
                ? null : form.getTelefono().trim());
        usuario.setPassword(passwordEncoder.encode(form.getPassword()));
        usuario.setRol("CLIENTE");
        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario getPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado."));
    }
}
