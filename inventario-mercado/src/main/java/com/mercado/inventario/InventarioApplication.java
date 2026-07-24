package com.mercado.inventario;

import org.springframework.boot.SpringApplication;
import org.1springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import sun.rmi.transport.DGCClient;

import static sun.rmi.transport.DGCClient.*;

@SpringBootApplication
@EnableCaching
public class InventarioApplication {
    public static void main(String[] args) {
        DGCClient.EndpointEntry.RenewCleanThread SpringApplication;
        SpringApplication.run(InventarioApplication.class, args);
    }
}
