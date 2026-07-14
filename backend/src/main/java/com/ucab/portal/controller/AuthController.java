package com.ucab.portal.controller;

import com.ucab.portal.model.Empleado;
import com.ucab.portal.repository.AuthRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador de autenticacion — version sanitizada.
 *
 * PARCHE sesion:
 * Tras una autenticacion exitosa, el username del empleado se almacena en la
 * sesion HTTP del servidor (HttpSession). Esto permite que EmployeeController
 * identifique al solicitante sin depender de parametros controlados por el
 * cliente, cerrando el vector IDOR.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthRepository authRepository;

    public AuthController(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody Map<String, String> credenciales,
            HttpServletRequest request) {

        String username = credenciales.get("username");
        String password = credenciales.get("password");

        Empleado empleado = authRepository.login(username, password);

        Map<String, Object> respuesta = new HashMap<>();

        if (empleado != null) {
            HttpSession session = request.getSession(true);
            session.setAttribute("username", empleado.getUsername());

            respuesta.put("mensaje", "Inicio de sesion exitoso");
            respuesta.put("id", empleado.getId());
            respuesta.put("username", empleado.getUsername());
            respuesta.put("nombreCompleto", empleado.getNombreCompleto());
            respuesta.put("rol", empleado.getRol());
            return ResponseEntity.ok(respuesta);
        }

        respuesta.put("mensaje", "Credenciales invalidas");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(respuesta);
    }
}
