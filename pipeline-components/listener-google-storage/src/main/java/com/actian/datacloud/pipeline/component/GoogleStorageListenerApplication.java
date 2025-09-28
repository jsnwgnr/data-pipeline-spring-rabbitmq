package com.actian.datacloud.pipeline.component;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({ 
    "com.actian.datacloud.amqp",
    "com.actian.datacloud.pipeline.metadata",
    "com.actian.datacloud.pipeline.component"
})
public class GoogleStorageListenerApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(GoogleStorageListenerApplication.class, args);
    }
}