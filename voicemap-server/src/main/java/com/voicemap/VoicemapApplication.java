package com.voicemap;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.voicemap.mapper")
public class VoicemapApplication {

    public static void main(String[] args) {
        SpringApplication.run(VoicemapApplication.class, args);
    }
}
