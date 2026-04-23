package com.heroku.java;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Map;

@SpringBootApplication
@Controller
public class GettingStartedApplication {
    private final DataSource dataSource;

    @Autowired
    public GettingStartedApplication(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/database")
    String database(Map<String, Object> model) {
        try (Connection connection = dataSource.getConnection()) {
            
            // Log statement to satisfy the deployment log screenshot requirement
            System.out.println("Print statement inside the GettingStartedApplication.database() method. Chris Hastings");

            final var statement = connection.createStatement();
            
            // Create the new table with the varchar(50) column for the Railway assignment
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS table_timestamp_and_random_string (tick timestamp, random_string varchar(50))");
            
            // Insert the current timestamp and the generated random string
            statement.executeUpdate("INSERT INTO table_timestamp_and_random_string VALUES (now(), '" + getRandomString() + "')");

            // Select all records from the new table
            final var resultSet = statement.executeQuery("SELECT * FROM table_timestamp_and_random_string");
            final var output = new ArrayList<>();
            
            // Loop through results and format them for the HTML template
            while (resultSet.next()) {
                output.add("Read from DB: " + resultSet.getTimestamp("tick") + " " + resultSet.getString("random_string"));
            }

            model.put("records", output);
            return "database";

        } catch (Throwable t) {
            model.put("message", t.getMessage());
            return "error";
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(GettingStartedApplication.class, args);
    }

    private String getRandomString() {
        return UUID.randomUUID().toString().substring(0, 8); 
    }
}