package com.ucab.portal.repository;

import com.ucab.portal.model.Empleado;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Repositorio de empleados — version sanitizada.
 *
 * PARCHE CWE-639 / OWASP A01:2025 — Broken Access Control:
 * Se agrega findByUsername() como unico punto de consulta usado por el
 * controlador. La busqueda por username (extraido de la sesion del servidor)
 * garantiza que cada usuario solo puede acceder a su propio registro,
 * sin importar los parametros que envie el cliente.
 *
 * Ambos metodos usan PreparedStatement para prevenir inyeccion SQL.
 */
@Repository
public class EmployeeRepository {

    private static final String SQL_BY_ID =
            "SELECT * FROM empleados WHERE id = ?";

    private static final String SQL_BY_USERNAME =
            "SELECT * FROM empleados WHERE username = ?";

    private final DataSource dataSource;

    public EmployeeRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Empleado findById(Long empId) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(SQL_BY_ID)) {

            ps.setLong(1, empId);
            return mapear(ps.executeQuery());

        } catch (Exception e) {
            throw new RuntimeException("Error consultando el empleado: " + e.getMessage(), e);
        }
    }

    public Empleado findByUsername(String username) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(SQL_BY_USERNAME)) {

            ps.setString(1, username);
            return mapear(ps.executeQuery());

        } catch (Exception e) {
            throw new RuntimeException("Error consultando el empleado: " + e.getMessage(), e);
        }
    }

    private Empleado mapear(ResultSet rs) throws Exception {
        if (rs.next()) {
            Empleado e = new Empleado();
            e.setId(rs.getLong("id"));
            e.setUsername(rs.getString("username"));
            e.setPassword(rs.getString("password"));
            e.setNombreCompleto(rs.getString("nombre_completo"));
            e.setRol(rs.getString("rol"));
            e.setSalario(rs.getBigDecimal("salario"));
            return e;
        }
        return null;
    }
}
