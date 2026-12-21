package com.tanishq;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

//Lesson 3 : JDBC
//prepareStatement -> used to execute sql queries on database , but it take  parameters which separates the parameters from the actual queries and prevent sql injections.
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

//            using prepare statment -> allow dynamic placeholders , which prevents the sql injections
            PreparedStatement st =  connection.prepareStatement("select * from customers where id = ?");
            st.setInt(1 , 120);
            ResultSet res = st.executeQuery();
            System.out.println("Data is fetched successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
