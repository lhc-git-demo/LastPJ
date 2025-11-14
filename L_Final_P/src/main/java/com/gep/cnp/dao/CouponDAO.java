package com.gep.cnp.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.gep.cnp.model.Coupon;
import com.jep.cnp.util.ConnectionUtil;

public class CouponDAO {
    
    public void save(Coupon coupon) {
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = ConnectionUtil.getConnection();
            statement = connection.prepareStatement(
                "INSERT INTO coupon (code, discount, exp_date) VALUES (?, ?, ?)"
            );
            statement.setString(1, coupon.getCode());
            statement.setBigDecimal(2, coupon.getDiscount());
            statement.setString(3, coupon.getExpDate());
            
            int result = statement.executeUpdate();
            System.out.println("Save result: " + result + " rows affected");
            
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database error: " + e.getMessage());
        } finally {
            try {
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public Coupon findByCode(String code) {
        Coupon coupon = null;
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = ConnectionUtil.getConnection();
            statement = connection.prepareStatement("SELECT * FROM coupon WHERE code = ?");
            statement.setString(1, code);
            resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                coupon = new Coupon();
                coupon.setId(resultSet.getInt("id"));
                coupon.setCode(resultSet.getString("code"));
                coupon.setDiscount(resultSet.getBigDecimal("discount"));
                coupon.setExpDate(resultSet.getString("exp_date"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (resultSet != null) resultSet.close();
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return coupon;
    }
}