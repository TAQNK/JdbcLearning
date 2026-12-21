package com.tanishq;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

//record -> A simple convenient way of creating immutable classes
public record Customer (long id ,String fullName , String email , BigDecimal balance) {
    public long createCustomer(String name, String email, BigDecimal balance) throws SQLException {
        String sql = "INSERT INTO customers (full_name , email , balance) VALUES ( ? , ? , ?)";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)
        ) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setBigDecimal(3, balance);

            int rows = ps.executeUpdate();

            if (rows != 1) {
                throw new SQLException("Customer was not inserted successfully.");
            }
            try(ResultSet keys = ps.getGeneratedKeys()){

                if(keys.next()){
                    return keys.getLong(1);
                }
            }

            throw new SQLException("Generated customer ID not fetched properly.");

        }


    }
    public Customer findCustomer(String email) throws SQLException{
         String sql = "SELECT id , full_name , email , balance from customers where email = ?";

         try(
                 Connection con = DBConnection.getConnection();

                 PreparedStatement st =  con.prepareStatement(sql);
                 ){
             st.setString(1 , email);
             try(ResultSet res = st.executeQuery()){

                 if(res.next()){

                     return new Customer(res.getLong("id") , res.getString("full_name") , res.getString("email") , res.getBigDecimal("balance"));
                 }
             }
             return null;
         }
    }
    public boolean updateBalance(
            long id,
            BigDecimal newBalance
    ) throws SQLException {

        String sql = """
        UPDATE customers
        SET balance = ?
        WHERE id = ?
        """;

        try (
                Connection con =
                        DBConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setBigDecimal(1, newBalance);
            ps.setLong(2, id);

            return ps.executeUpdate() == 1;
        }
    }
    public boolean deleteCustomer(
            long id
    ) throws SQLException {

        String sql =
                "DELETE FROM customers WHERE id = ?";

        try (
                Connection con =
                        DBConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setLong(1, id);

            return ps.executeUpdate() == 1;
        }
    }
}
