package com.melodystream.server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.melodystream.server.mapper")
public class MelodyStreamServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MelodyStreamServerApplication.class, args);
    }

}
