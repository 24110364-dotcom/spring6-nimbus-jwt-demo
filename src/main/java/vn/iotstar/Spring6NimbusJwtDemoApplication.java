package vn.iotstar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"vn.iotstar", "com.example.demo"})
@EnableJpaRepositories(basePackages = "com.example.demo.repository")
@EntityScan(basePackages = "com.example.demo.entity")
public class Spring6NimbusJwtDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(Spring6NimbusJwtDemoApplication.class, args);
    }
}