package com.neasden.jmsapp;

import org.springframework.boot.SpringApplication;

public class TestJmsDempApplication {

    public static void main(String[] args) {
        SpringApplication.from(JmsDempApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
