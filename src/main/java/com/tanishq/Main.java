package com.tanishq;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

//Lesson 2 : JDBC
//createStatement -> used to execute sql queries on database , but dont take any parameters.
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

            // creating statement -> sql queries
            Statement statement = connection.createStatement();
            ResultSet res=  statement.executeQuery("select * from customers");
            System.out.println("Data fetched successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
