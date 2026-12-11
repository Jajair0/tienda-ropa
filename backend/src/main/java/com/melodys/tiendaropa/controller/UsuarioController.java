package com.melodys.tiendaropa.controller;

import com.melodys.tiendaropa.dto.LoginRequest;
import com.melodys.tiendaropa.dto.RegistroRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final JdbcTemplate jdbc;

    public UsuarioController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping("/registro")
    public ResponseEntity<Map<String, Object>> registrar(@RequestBody RegistroRequest request) {
        if (isBlank(request.nombre()) || isBlank(request.apellido())
                || isBlank(request.correo()) || isBlank(request.password())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Todos los campos son obligatorios");
        }

        try {
            Map<String, Object> usuario = jdbc.queryForMap("""
                    INSERT INTO usuarios (nombre, apellido, correo, password, rol)
                    VALUES (?, ?, ?, ?, 'CLIENTE')
                    RETURNING id_usuario, nombre, apellido, correo, rol
                    """, request.nombre(), request.apellido(), request.correo(), request.password());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("mensaje", "Usuario registrado correctamente", "usuario", usuario));
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo ya está registrado");
        }
    }

    @PostMapping("/login")
    public Map<String, Object> iniciarSesion(@RequestBody LoginRequest request) {
        if (isBlank(request.correo()) || isBlank(request.password())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Correo y contraseña son obligatorios");
        }

        var usuarios = jdbc.queryForList("""
                SELECT id_usuario, nombre, apellido, correo, password, rol
                FROM usuarios
                WHERE correo = ?
                """, request.correo());
        if (usuarios.isEmpty() || !request.password().equals(usuarios.get(0).get("password"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }

        Map<String, Object> usuario = new LinkedHashMap<>(usuarios.get(0));
        usuario.remove("password");
        return Map.of("mensaje", "Inicio de sesión correcto", "usuario", usuario);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
