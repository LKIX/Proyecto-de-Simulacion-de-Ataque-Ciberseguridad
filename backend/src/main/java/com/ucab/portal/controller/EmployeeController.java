package com.ucab.portal.controller;

import com.ucab.portal.model.Empleado;
import com.ucab.portal.repository.EmployeeRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador de consulta de perfiles de empleado — version sanitizada.
 *
 * PARCHE CWE-639 / OWASP A01:2025 — Broken Access Control / IDOR:
 * El parametro emp_id fue eliminado del endpoint. La identidad del solicitante
 * se extrae exclusivamente de la sesion HTTP establecida por AuthController al
 * momento del login. El cliente no puede influir en que registro se devuelve.
 *
 * Si no existe sesion activa, el endpoint devuelve 401 Unauthorized.
 * Si la sesion es valida, devuelve unicamente los datos del propio usuario.
 */
@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeRepository employeeRepository;

    public EmployeeController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @GetMapping("/view")
    public ResponseEntity<Map<String, Object>> view(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("username") == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("mensaje", "No autenticado");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        String username = (String) session.getAttribute("username");
        Empleado empleado = employeeRepository.findByUsername(username);

        if (empleado == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("mensaje", "Empleado no encontrado");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        Map<String, Object> perfil = new HashMap<>();
        perfil.put("id", empleado.getId());
        perfil.put("username", empleado.getUsername());
        perfil.put("nombreCompleto", empleado.getNombreCompleto());
        perfil.put("rol", empleado.getRol());
        perfil.put("salario", empleado.getSalario());

        return ResponseEntity.ok(perfil);
    }
}
