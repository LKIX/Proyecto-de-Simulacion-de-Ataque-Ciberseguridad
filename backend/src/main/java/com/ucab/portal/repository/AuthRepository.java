package com.ucab.portal.repository;

import com.ucab.portal.model.Empleado;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Repositorio de autenticacion.
 *
 * ============================ VULNERABILIDAD 2 ============================
 * Inyeccion SQL (Riesgo ID 2 / CWE-89 / OWASP A05:2025).
 *
 * De forma INTENCIONAL este repositorio NO usa JPA, Hibernate ni
 * PreparedStatement. Construye la consulta concatenando directamente las
 * credenciales recibidas del usuario sobre una conexion JDBC cruda
 * (java.sql.Statement + java.sql.ResultSet), lo que permite alterar la logica
 * de la consulta mediante payloads SQL en los campos de login.
 *
 * Vector de ejemplo:  username = ' OR '1'='1   ->  elude la validacion.
 *
 * NO PARCHEAR en la fase vulnerable.
 * =========================================================================
 */
@Repository
public class AuthRepository {

    private final DataSource dataSource;

    public AuthRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Valida credenciales concatenando la entrada del usuario directamente en
     * la cadena SQL. Devuelve el {@link Empleado} si la consulta arroja al
     * menos una fila, o {@code null} en caso contrario.
     */
    public Empleado login(String user, String pass) {
        // VULNERABLE: concatenacion directa de entrada no confiable.
        String query = "SELECT * FROM empleados WHERE username = '" + user
                + "' AND password = '" + pass + "'";

        System.out.println("[AuthRepository] Ejecutando consulta: " + query);

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            if (resultSet.next()) {
                Empleado empleado = new Empleado();
                empleado.setId(resultSet.getLong("id"));
                empleado.setUsername(resultSet.getString("username"));
                empleado.setPassword(resultSet.getString("password"));
                empleado.setNombreCompleto(resultSet.getString("nombre_completo"));
                empleado.setRol(resultSet.getString("rol"));
                BigDecimal salario = resultSet.getBigDecimal("salario");
                empleado.setSalario(salario);
                return empleado;
            }
            return null;

        } catch (Exception e) {
            // En un laboratorio de SQLi, exponer el error facilita el
            // diagnostico de los payloads por parte del Red Team.
            throw new RuntimeException("Error ejecutando el login: " + e.getMessage(), e);
        }
    }
}
