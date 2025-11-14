package com.gep.cnp.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.gep.cnp.model.Product;
import com.jep.cnp.util.ConnectionUtil;

public class ProductDAO {
    
    public void save(Product product) {
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = ConnectionUtil.getConnection();
            statement = connection.prepareStatement(
                "INSERT INTO product (name, description, price) VALUES (?, ?, ?)"
            );
            statement.setString(1, product.getName());
            statement.setString(2, product.getDescription());
            statement.setBigDecimal(3, product.getPrice());
            
            int result = statement.executeUpdate();
            System.out.println("Product saved, rows affected: " + result);
            
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to save product: " + e.getMessage());
        } finally {
            try {
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}