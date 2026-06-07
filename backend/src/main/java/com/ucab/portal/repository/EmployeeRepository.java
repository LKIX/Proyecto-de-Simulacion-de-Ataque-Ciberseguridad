package com.ucab.portal.repository;

import com.ucab.portal.model.Empleado;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Repositorio de empleados.
 *
 * Recupera el registro financiero completo de un empleado por su id usando una
 * conexion JDBC cruda, en linea con el patron Repository del proyecto (sin
 * capa @Service).
 *
 * La ruptura de control de acceso (IDOR, Riesgo ID 1) se materializa en
 * {@link com.ucab.portal.controller.EmployeeController}, que NO valida la
 * identidad del solicitante contra el id consultado.
 */
@Repository
public class EmployeeRepository {

    private final DataSource dataSource;

    public EmployeeRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Devuelve el empleado cuyo id coincide con {@code empId}, incluyendo su
     * salario confidencial, o {@code null} si no existe.
     */
    public Empleado findById(Long empId) {
        String query = "SELECT * FROM empleados WHERE id = " + empId;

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
                empleado.setSalario(resultSet.getBigDecimal("salario"));
                return empleado;
            }
            return null;

        } catch (Exception e) {
            throw new RuntimeException("Error consultando el empleado: " + e.getMessage(), e);
        }
    }
}
