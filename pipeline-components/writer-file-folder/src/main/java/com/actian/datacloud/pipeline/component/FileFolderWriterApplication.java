package com.actian.datacloud.pipeline.component;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({ 
    "com.actian.datacloud.amqp",
    "com.actian.datacloud.pipeline.metadata",
    "com.actian.datacloud.pipeline.component"
})
public class FileFolderWriterApplication {
    
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(FileFolderWriterApplication.class);
        application.setWebApplicationType(WebApplicationType.NONE);
        application.run(args);
    }
}