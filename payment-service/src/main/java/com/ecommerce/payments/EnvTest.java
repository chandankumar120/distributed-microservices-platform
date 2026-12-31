package com.ecommerce.payments;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class EnvTest {

    public EnvTest(Environment env) {
        System.out.println("DB_HOST = " + env.getProperty("DB_HOST"));
        System.out.println("DB_PORT = " + env.getProperty("DB_PORT"));
        System.out.println("DB_NAME = " + env.getProperty("DB_NAME"));
        System.out.println("DB_USERNAME = " + env.getProperty("DB_USERNAME"));
    }
}