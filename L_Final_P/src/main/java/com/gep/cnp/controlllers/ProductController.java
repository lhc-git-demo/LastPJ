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
import com.gep.cnp.dao.ProductDAO;
import com.gep.cnp.model.Coupon;
import com.gep.cnp.model.Product;

@WebServlet("/products")
public class ProductController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private CouponDAO couponDAO = new CouponDAO();
    private ProductDAO productDAO = new ProductDAO();

    public ProductController() {
        super();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Set character encoding
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");
        
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String priceStr = request.getParameter("price");
        String couponCode = request.getParameter("couponCode");
        
        PrintWriter out = response.getWriter();
        
        try {
            // Validate required fields
            if (name == null || name.trim().isEmpty()) {
                sendErrorResponse(out, "Product name is required.");
                return;
            }
            
            if (description == null || description.trim().isEmpty()) {
                sendErrorResponse(out, "Product description is required.");
                return;
            }
            
            if (priceStr == null || priceStr.trim().isEmpty()) {
                sendErrorResponse(out, "Price is required.");
                return;
            }
            
            // Parse and validate price
            BigDecimal price;
            try {
                price = new BigDecimal(priceStr.trim());
            } catch (NumberFormatException e) {
                sendErrorResponse(out, "Invalid price format. Please enter a valid number (e.g., 99.99).");
                return;
            }
            
            // Validate price is positive
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                sendErrorResponse(out, "Price must be greater than 0.");
                return;
            }
            
            // Validate price range (assuming DECIMAL(10,2) in database)
            BigDecimal maxPrice = new BigDecimal("99999999.99");
            if (price.compareTo(maxPrice) > 0) {
                sendErrorResponse(out, "Price is too large. Maximum allowed price is 99,999,999.99");
                return;
            }
            
            // Find coupon if provided
            Coupon coupon = null;
            if (couponCode != null && !couponCode.trim().isEmpty()) {
                coupon = couponDAO.findByCode(couponCode.trim());
            }
            
            // Create product object
            Product product = new Product();
            product.setName(name.trim());
            product.setDescription(description.trim());
            
            // Calculate final price with coupon discount
            if (coupon != null) {
                BigDecimal finalPrice = price.subtract(coupon.getDiscount());
                // Ensure final price is not negative
                if (finalPrice.compareTo(BigDecimal.ZERO) < 0) {
                    finalPrice = BigDecimal.ZERO;
                }
                product.setPrice(finalPrice);
            } else {
                product.setPrice(price);
            }

            // Save product to database
            productDAO.save(product);

            // Success response
            out.print("<html><head><title>Product Created</title>");
            out.print("<style>");
            out.print("body { font-family: Arial, sans-serif; margin: 40px; }");
            out.print(".container { max-width: 600px; margin: 0 auto; }");
            out.print(".success { color: green; margin-bottom: 20px; }");
            out.print("</style>");
            out.print("</head><body>");
            out.print("<div class='container'>");
            out.print("<h2 class='success'>Product Created Successfully!</h2>");
            out.print("<p><strong>Product Name:</strong> " + escapeHtml(product.getName()) + "</p>");
            out.print("<p><strong>Description:</strong> " + escapeHtml(product.getDescription()) + "</p>");
            out.print("<p><strong>Final Price:</strong> " + product.getPrice() + "</p>");
            if (coupon != null) {
                out.print("<p><strong>Coupon Used:</strong> " + escapeHtml(couponCode) + 
                         " (Discount: " + coupon.getDiscount() + ")</p>");
            }
            out.print("<br/><a href='index.html'>Home</a>");
            out.print("</div></body></html>");

        } catch (Exception e) {
            // Handle all exceptions and show user-friendly error message
            e.printStackTrace();
            sendErrorResponse(out, "System error: Problem creating product - " + e.getMessage());
        }
    }

    /**
     * Send error response
     */
    private void sendErrorResponse(PrintWriter out, String message) {
        out.print("<html><head><title>Error</title>");
        out.print("<style>");
        out.print("body { font-family: Arial, sans-serif; margin: 40px; }");
        out.print(".container { max-width: 600px; margin: 0 auto; }");
        out.print(".error { color: red; margin-bottom: 20px; }");
        out.print("</style>");
        out.print("</head><body>");
        out.print("<div class='container'>");
        out.print("<h2 class='error'>Error</h2>");
        out.print("<p>" + escapeHtml(message) + "</p>");
        out.print("<a href='index.html'>Home</a>");
        out.print("</div></body></html>");
    }
    
    /**
     * HTML escape to prevent XSS attacks
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }
}