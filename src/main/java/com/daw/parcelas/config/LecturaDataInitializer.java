package com.daw.parcelas.config;

import com.daw.parcelas.services.LecturaInicialService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class LecturaDataInitializer implements CommandLineRunner {

    private final LecturaInicialService lecturaInicialService;

    public LecturaDataInitializer(LecturaInicialService lecturaInicialService) {
        this.lecturaInicialService = lecturaInicialService;
    }

    @Override
    public void run(String... args) {
        int creadas = lecturaInicialService.generarSiNoExisten();

        if (creadas > 0) {
            System.out.println("Lecturas generadas: " + creadas);
        } else {
            System.out.println(
                    "No se generaron lecturas: ya existen lecturas o no hay sensores.");
        }
    }
}