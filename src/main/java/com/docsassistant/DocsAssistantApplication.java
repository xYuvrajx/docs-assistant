package com.docsassistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DocsAssistantApplication {

    static void main(String[] args) {
        SpringApplication.run(DocsAssistantApplication.class, args);
    }
}
