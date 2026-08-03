package io.hexlet;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Application {
    public static void main(String[] args) throws SQLException {

        try (var conn = DriverManager.getConnection("jdbc:h2:mem:hexlet_test")) {

            var sql1 = "CREATE TABLE users (id BIGINT PRIMARY KEY AUTO_INCREMENT, username VARCHAR(255), phone VARCHAR(255))";
            try (var statement1 = conn.createStatement()) {
                statement1.execute(sql1);
            }

            var dao = new UserDAO(conn);


            var user1 = new User("Alex", "888888888");
            var user2 = new User("Bob", "7777777777");

            dao.save(user1);
            dao.save(user2);

            System.out.println(dao.find(user1.getId()).get());
            System.out.println(dao.find(user2.getId()).get());

            dao.delete(user1.getId());

            System.out.println(dao.find(user2.getId()).get());

        }
    }
}
