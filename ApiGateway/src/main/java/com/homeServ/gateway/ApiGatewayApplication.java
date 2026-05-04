package com.homeServ.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
        System.out.println("""
            
            ╔═══════════════════════════════════════════════╗
            ║   HSM API Gateway Started                     ║
            ║   Listening on: http://localhost:8000          ║
            ║   Routes:                                     ║
            ║      /api/Account/**        → :5164  (.NET)   ║
            ║      /api/offers/**         → :8082  (Spring) ║
            ║      /api/wallet/**         → :8081  (Spring) ║
            ║      /api/notifications/**  → :8083  (Spring) ║
            ║      /api/bookings/**       → :8080  (JBoss)  ║
            ╚═══════════════════════════════════════════════╝
            """);
    }
}
