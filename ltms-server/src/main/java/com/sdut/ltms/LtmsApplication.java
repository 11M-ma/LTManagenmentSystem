package com.sdut.ltms;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.sdut.ltms.mapper")
public class LtmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(LtmsApplication.class, args);
    }
}
