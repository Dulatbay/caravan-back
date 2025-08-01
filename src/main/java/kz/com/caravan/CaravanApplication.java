package kz.com.caravan;

import kz.com.caravan.client.ArtemisClient;
import kz.com.caravan.client.ArtemisClientUtils;
import kz.com.caravan.repositories.PersonDetailRepository;
import kz.com.caravan.service.ArtemisService;
import kz.com.caravan.util.DatabaseInitializer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@Slf4j
@SpringBootApplication
@EnableFeignClients
@RequiredArgsConstructor
public class CaravanApplication implements CommandLineRunner {
    private final ArtemisClientUtils artemisClientUtils;
    private final ArtemisService artemisService;
    private final ArtemisClient artemisClient;
    private final PersonDetailRepository personDetailRepository;
    @Value("${app-config.initialize-doors}")
    private boolean initializerDoors;

    private final DatabaseInitializer databaseInitializer;

    public static void main(String[] args) {
        SpringApplication.run(CaravanApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        if (initializerDoors) {
            log.info("Initializing doors...");
            databaseInitializer.initialize();
            log.info("Doors initialized successfully.");
        } else {
            log.info("Door initialization is disabled.");
        }
    }
}
