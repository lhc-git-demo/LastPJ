package com.gep.cnp.controlllers;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.gep.cnp.dao.CouponDAO;
import com.gep.cnp.model.Coupon;

@WebServlet("/coupons")
public class CouponController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private CouponDAO couponDAO = new CouponDAO();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");
        
        String action = request.getParameter("action");
        
        if (action == null) {
            sendErrorResponse(response, "No action specified");
            return;
        }
        
        if ("create".equals(action)) {
            createCoupon(request, response);
        } else if ("find".equals(action)) {
            findCoupon(request, response);
        } else {
            sendErrorResponse(response, "Unknown action: " + action);
        }
    }

    private void findCoupon(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        String couponCode = request.getParameter("couponCode");
        PrintWriter out = response.getWriter();
        
        try {
            if (couponCode == null || couponCode.trim().isEmpty()) {
                out.print("Error: Coupon code is required");
                out.print("<br/><a href='index.html'>Home</a>");
                return;
            }
            
            Coupon coupon = couponDAO.findByCode(couponCode.trim());
            
            if (coupon != null) {
                out.print("Coupon Found");
                out.print("<br/>Code: " + coupon.getCode());
                out.print("<br/>Discount: " + coupon.getDiscount());
                out.print("<br/>Expiry Date: " + coupon.getExpDate());
            } else {
                out.print("Coupon not found");
            }
            out.print("<br/><a href='index.html'>Home</a>");
            
        } catch (Exception e) {
            e.printStackTrace();
            out.print("Error finding coupon: " + e.getMessage());
            out.print("<br/><a href='index.html'>Home</a>");
        }
    }

    private void createCoupon(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        String couponCode = request.getParameter("couponCode");
        String discountStr = request.getParameter("discount");
        String expiryDate = request.getParameter("expiryDate");
        
        PrintWriter out = response.getWriter();
        
        try {
            if (couponCode == null || couponCode.trim().isEmpty()) {
                out.print("Error: Coupon code is required");
                out.print("<br/><a href='index.html'>Home</a>");
                return;
            }
            
            if (discountStr == null || discountStr.trim().isEmpty()) {
                out.print("Error: Discount is required");
                out.print("<br/><a href='index.html'>Home</a>");
                return;
            }
            
            if (expiryDate == null || expiryDate.trim().isEmpty()) {
                out.print("Error: Expiry date is required");
                out.print("<br/><a href='index.html'>Home</a>");
                return;
            }
            
            couponCode = couponCode.trim();
            discountStr = discountStr.trim();
            expiryDate = expiryDate.trim();
            
            BigDecimal discount;
            try {
                discount = new BigDecimal(discountStr);
            } catch (NumberFormatException e) {
                out.print("Error: Invalid discount format");
                out.print("<br/><a href='index.html'>Home</a>");
                return;
            }
            
            Coupon coupon = new Coupon();
            coupon.setCode(couponCode);
            coupon.setDiscount(discount);
            coupon.setExpDate(expiryDate);

            couponDAO.save(coupon);

            out.print("Coupon Created Successfully");
            out.print("<br/>Coupon Code: " + couponCode);
            out.print("<br/>Discount: " + discount);
            out.print("<br/>Expiry Date: " + expiryDate);
            out.print("<br/><a href='index.html'>Home</a>");
            
        } catch (Exception e) {
            e.printStackTrace();
            out.print("Error creating coupon: " + e.getMessage());
            out.print("<br/><a href='index.html'>Home</a>");
        }
    }
    
    private void sendErrorResponse(HttpServletResponse response, String message) 
            throws IOException {
        PrintWriter out = response.getWriter();
        out.print("Error: " + message);
        out.print("<br/><a href='index.html'>Home</a>");
    }
}