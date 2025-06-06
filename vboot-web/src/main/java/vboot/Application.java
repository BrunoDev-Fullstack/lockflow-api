package vboot;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Classe principal da aplicação Spring Boot
 * Main class for the Spring Boot application
 */
@EnableCaching // Habilita cache / Enables cache
@SpringBootApplication(scanBasePackages = "vboot") // Escaneia todo o pacote base
@EnableJpaRepositories(basePackages = "vboot.web.repository") // Escaneia os repositórios JPA
@EnableAsync // Habilita execução assíncrona
@EnableScheduling // Habilita tarefas agendadas
@MapperScan("vboot.app.mapper") // Escaneia os mapeamentos MyBatis
@Slf4j // Ativa o log com Lombok
public class Application {

    public static void main(String[] args) {
        // Inicia a aplicação Spring Boot
        ApplicationContext app = SpringApplication.run(Application.class, args);

        // Obtém o ambiente da aplicação
        Environment env = app.getEnvironment();
        String ip = "localhost";

        try {
            ip = java.net.InetAddress.getLocalHost().getHostAddress();
        } catch (java.net.UnknownHostException e) {
            e.printStackTrace();
        }

        String port = env.getProperty("server.port");
        String path = env.getProperty("server.servlet.context-path");

        if (path == null || path.isBlank()) {
            path = "";
        }

        // Exibe URLs de acesso
        log.info("\n----------------------------------------------------------\n\t" +
                "Application is running! \n\t" +
                "Local: \t\thttp://localhost:" + port + path + "/doc.html\n\t" +
                "External: \thttp://" + ip + ":" + port + path + "/doc.html\n" +
                "----------------------------------------------------------");
    }
}
