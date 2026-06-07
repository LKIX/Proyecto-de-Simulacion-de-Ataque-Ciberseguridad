package com.ucab.portal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del Portal Corporativo Interno (Fase Vulnerable).
 *
 * ADVERTENCIA: Esta aplicacion contiene vulnerabilidades INTENCIONALES
 * (Inyeccion SQL e IDOR) con fines exclusivamente educativos dentro de un
 * laboratorio de ciberseguridad aislado (red Host-Only). NO desplegar en
 * entornos accesibles desde Internet.
 */
@SpringBootApplication
public class PortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortalApplication.class, args);
    }
}
