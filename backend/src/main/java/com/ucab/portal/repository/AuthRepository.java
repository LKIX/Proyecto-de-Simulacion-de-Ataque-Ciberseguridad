package com.ucab.portal.repository;

import com.ucab.portal.model.Empleado;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Repositorio de autenticacion — version sanitizada.
 *
 * PARCHE CWE-89 / OWASP A05:2025 — Inyeccion SQL:
 * Reemplaza java.sql.Statement por PreparedStatement. Los parametros del
 * usuario se enlazan como literales mediante setString(), nunca como parte
 * de la sintaxis SQL. El driver JDBC envia la plantilla y los valores por
 * separado al servidor de base de datos, haciendo imposible alterar la
 * logica de la consulta con payloads como "' OR 1=1 --".
 */
@Repository
public class AuthRepository {

    private static final String SQL_LOGIN =
            "SELECT * FROM empleados WHERE username = ? AND password = ?";

    private final DataSource dataSource;

    public AuthRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Empleado login(String user, String pass) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(SQL_LOGIN)) {

            ps.setString(1, user);
            ps.setString(2, pass);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Empleado empleado = new Empleado();
                    empleado.setId(rs.getLong("id"));
                    empleado.setUsername(rs.getString("username"));
                    empleado.setPassword(rs.getString("password"));
                    empleado.setNombreCompleto(rs.getString("nombre_completo"));
                    empleado.setRol(rs.getString("rol"));
                    empleado.setSalario(rs.getBigDecimal("salario"));
                    return empleado;
                }
                return null;
            }

        } catch (Exception e) {
            throw new RuntimeException("Error ejecutando el login: " + e.getMessage(), e);
        }
    }
}
