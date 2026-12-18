package com.daw.parcelas.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

// Nuevo DatosIniciales.java, en el paquete config
@Component
@Order(2)
public class DatosIniciales implements CommandLineRunner {
    private final DataSource dataSource;

    public DatosIniciales(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) {
        new ResourceDatabasePopulator(new ClassPathResource("data.sql"))
                .execute(dataSource);
    }
}