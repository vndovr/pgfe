package eu.ibagroup.radchuk.pgfe;

import io.pgfe.EnablePgfe;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@EnableFeignClients
@EnableJpaRepositories
@EnableWebMvc
@EnableScheduling
@EnableSchedulerLock(defaultLockAtMostFor = "PT30S")
@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "Service test API",
                version = "1.0",
                description = "Service testing API",
                contact = @Contact(
                        name = "Support team",
                        email = "SupportTeam@mailinator.com"
                )
        ))
@Slf4j
@EnablePgfe
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
