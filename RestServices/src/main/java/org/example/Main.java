package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import repository.RepositoryCompetition;
import util.JDBCUtils;

@SpringBootApplication(scanBasePackageClasses =  {RepositoryCompetition.class, JDBCUtils.class, Main.class})
public class Main {
    public static void main(String[] args) {

        SpringApplication.run(Main.class, args);
    }
}
