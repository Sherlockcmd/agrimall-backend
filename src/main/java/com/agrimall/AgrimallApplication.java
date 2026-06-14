package com.agrimall;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.agrimall.mapper")
public class AgrimallApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgrimallApplication.class, args);
    }
}
