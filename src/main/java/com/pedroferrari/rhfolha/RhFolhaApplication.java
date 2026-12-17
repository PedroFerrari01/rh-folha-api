package com.pedroferrari.rhfolha;

import com.pedroferrari.rhfolha.seguranca.SegurancaProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(SegurancaProperties.class)
public class RhFolhaApplication {

    public static void main(String[] args) {
        SpringApplication.run(RhFolhaApplication.class, args);
    }
}
