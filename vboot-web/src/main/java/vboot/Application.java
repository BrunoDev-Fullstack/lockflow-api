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

import java.net.InetAddress;
import java.net.UnknownHostException;

// Habilita o uso de cache na aplicação
// Enables cache support in the application
@EnableCaching

// Marca a classe principal do Spring Boot
// Marks this as the main Spring Boot application class
@SpringBootApplication

// Ativa o suporte a repositórios JPA no pacote informado
// Enables JPA repository scanning in the specified package
@EnableJpaRepositories(basePackages = "vboot.web.repository")

// Habilita o uso de logs com Lombok
// Enables logging with Lombok
@Slf4j

// Permite execução assíncrona
// Enables asynchronous execution
@EnableAsync

// Escaneia os mapeamentos do MyBatis no pacote especificado
// Scans MyBatis mapper interfaces in the specified package
@MapperScan("vboot.app.mapper")

// Habilita agendamentos com @Scheduled
// Enables scheduling with @Scheduled
@EnableScheduling
public class Application {

    public static void main(String[] args) {
        // Inicia a aplicação Spring Boot
        // Starts the Spring Boot application
        ApplicationContext app = SpringApplication.run(Application.class, args);

        // Obtém o ambiente atual da aplicação
        // Gets the current application environment
        Environment env = app.getEnvironment();

        String ip = null;

        try {
            // Obtém o IP local da máquina
            // Gets the local machine IP
            ip = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            e.printStackTrace();
        }

        // Lê a porta do servidor
        // Reads server port
        String port = env.getProperty("server.port");

        // Lê o caminho de contexto da aplicação
        // Reads application context path
        String path = env.getProperty("server.servlet.context-path");

        // Se o caminho estiver vazio ou nulo, define como vazio
        // If path is null or blank, set it to empty
        if (path == null || path.isBlank()) {
            path = "";
        }

        // Exibe os endereços para acesso à interface da aplicação
        // Displays the access URLs to the application interface
        log.info("\n----------------------------------------------------------\n\t" +
                // Endereço local
                // Local address
                "Application is running! \n\t" +
                "Local接口访问地址: \t\thttp://localhost:" + port + path + "/doc.html\n\t" +
                // Endereço externo
                // External address
                "External访问网址: \thttp://" + ip + ":" + port + path + "/doc.html\n\t");
    }
}
