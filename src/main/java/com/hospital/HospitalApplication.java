package com.hospital;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HospitalApplication {

    public static void main(String[] args) {
        SpringApplication.run(HospitalApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  Hospital Appointment System Started!");
        System.out.println("========================================");
        System.out.println("  UI:          http://localhost:8080");
        System.out.println("  REST API:    http://localhost:8080/api/appointments");
        System.out.println("  SOAP WSDL:   http://localhost:8080/ws/appointments.wsdl");
        System.out.println("  H2 Console:  http://localhost:8080/h2-console");
        System.out.println("========================================\n");
    }
}
