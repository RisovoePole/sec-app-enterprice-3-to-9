package org.example.support.demo;

import javax.sql.DataSource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("jdbc-check")
public class DatabaseConnectionCheck implements CommandLineRunner {
    private final DataSource dataSource;

    public DatabaseConnectionCheck(DataSource dataSource) { this.dataSource = dataSource; }

    @Override
    public void run(String... args) throws Exception {
        try (var c = dataSource.getConnection()) {
            System.out.println("[DB-CHECK] connected=" + !c.isClosed() + " url=" + c.getMetaData().getURL());
            System.out.println("[DB-CHECK] datasource=" + dataSource.getClass().getName());
        }
    }
}
