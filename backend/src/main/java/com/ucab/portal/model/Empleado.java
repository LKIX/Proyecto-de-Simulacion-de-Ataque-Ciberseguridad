package com.ucab.portal.model;

import java.math.BigDecimal;

/**
 * Modelo de dominio que representa un registro de la tabla {@code empleados}.
 *
 * Nota de laboratorio: el campo {@code password} se mantiene en TEXTO CLARO de
 * forma intencional para la fase vulnerable. El campo {@code salario} es el dato
 * confidencial objetivo de exfiltracion.
 */
public class Empleado {

    private Long id;
    private String username;
    private String password;
    private String nombreCompleto;
    private String rol;
    private BigDecimal salario;

    public Empleado() {
    }

    public Empleado(Long id, String username, String password,
                    String nombreCompleto, String rol, BigDecimal salario) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.salario = salario;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }
}
