package com.tanishq;

import java.sql.Connection;
import java.sql.SQLException;

//Lesson 1 : JDBC
//Established the connection between the java application and database
//As per industry standards
//Looking for URL , USER and PASSWORD -> those are env vars added in the run configuration.
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        try (Connection connection =
                     DBConnection.getConnection()) {

            System.out.println("Connected!");

            System.out.println(
                    connection.isValid(2)
            );

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
