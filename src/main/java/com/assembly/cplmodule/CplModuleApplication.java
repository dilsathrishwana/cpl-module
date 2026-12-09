package com.assembly.cplmodule;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching

@SpringBootApplication
public class CplModuleApplication {

    public static void main(String[] args) {
        SpringApplication.run(CplModuleApplication.class, args);
    }

}
