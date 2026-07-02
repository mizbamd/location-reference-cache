package io.reference.location;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LocationReferenceCacheApplication {

    public static void main(String[] args) {
        SpringApplication.run(LocationReferenceCacheApplication.class, args);
    }
}
