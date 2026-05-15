package util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;
import java.util.Properties;

@Configuration
public class DatabaseConfig {

    private static final Logger logger = LogManager.getLogger();

    @Bean
    public Properties jdbcProps() {
        Properties props = new Properties();

        try (InputStream is = getClass().getResourceAsStream("/bd.config")) {
            if (is != null) {
                props.load(is);
                logger.info("Fisierul de proprietati a fost incarcat cu succes! Date: {}", props);
            } else {
                logger.error("Fisierul /bd.config nu a fost gasit in folderul resources!");
            }
        } catch (Exception e) {
            logger.error("Eroare la incarcarea fisierului de proprietati: " + e.getMessage());
        }

        return props;
    }
}