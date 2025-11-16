package com.goldadvisor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GoldAdvisorApplication {

    public static void main(String[] args) {
        SpringApplication.run(GoldAdvisorApplication.class, args);
        System.out.println("==============================================");
        System.out.println("Gold Advisor AI Application Started!");
        System.out.println("Access API at: http://localhost:8080");
        System.out.println("==============================================");
    }
}