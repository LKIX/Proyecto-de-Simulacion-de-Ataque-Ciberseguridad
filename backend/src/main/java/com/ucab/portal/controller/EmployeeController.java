package com.ucab.portal.controller;

import com.ucab.portal.model.Empleado;
import com.ucab.portal.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador de consulta de perfiles de empleado.
 *
 * Endpoint: GET /api/employees/view?emp_id=XYZ
 *
 * ============================ VULNERABILIDAD 1 ============================
 * Broken Access Control / IDOR (Riesgo ID 1 / CWE-639 + CWE-284 /
 * OWASP A01:2025).
 *
 * De forma INTENCIONAL este controlador procesa la solicitud asumiendo
 * confianza total: NO verifica roles, NI token/cookie de sesion, NI compara la
 * identidad del solicitante contra el emp_id pedido. Cualquier usuario puede
 * leer los datos financieros de otro simplemente cambiando el parametro emp_id.
 *
 * NO PARCHEAR en la fase vulnerable.
 * =========================================================================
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
    public ResponseEntity<Map<String, Object>> view(@RequestParam("emp_id") Long empId) {
        // IDOR: se confia ciegamente en el emp_id provisto por el cliente.
        // No hay validacion de autorizacion de ningun tipo.
        Empleado empleado = employeeRepository.findById(empId);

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
        // Dato confidencial expuesto sin control de acceso.
        perfil.put("salario", empleado.getSalario());

        return ResponseEntity.ok(perfil);
    }
}
