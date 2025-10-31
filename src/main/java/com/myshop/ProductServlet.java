package com.myshop;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    private ProductDAO productDAO;

    public void init() {
        productDAO = new ProductDAO(); // Initialize the DAO when the servlet starts
    }

    // Handles listing, showing forms (NEW/EDIT), and DELETE
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String action = request.getParameter("action");
        
        out.println("<html><head><title>Product Manager</title></head><body>");

        // Use a switch statement for clearer action handling
        if (action == null) {
            listProducts(out); // R - Read (List All)
        } else if (action.equals("new") || action.equals("edit")) {
            showProductForm(request, out, action); // C/U - Create/Update Form
        } else if (action.equals("delete")) {
            deleteProduct(request, out); // D - Delete
        } else if (action.equals("add_to_cart")) {
            addToCart(request, out);
        } else {
             listProducts(out);
        }

        out.println("</body></html>");
    }

    // Handles form submissions (CREATE and UPDATE)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        String action = request.getParameter("action");
        
        if ("create".equals(action)) {
            insertProduct(request, response); // C - Create
        } else if ("update".equals(action)) {
            updateProduct(request, response); // U - Update
        } else {
            response.sendRedirect("products"); // Default to list view
        }
    }
    
    // --- CRUD/Cart Implementations ---

    private void listProducts(PrintWriter out) {
        out.println("<h1>Product List - Data from MySQL</h1>");
        out.println("<p><a href='products?action=new'>[+ Create New Product]</a></p>");
        out.println("<table border='1'>");
        out.println("<tr><th>ID</th><th>Name</th><th>Price (₱)</th><th>Actions</th></tr>");
        
        List<Product> products = productDAO.listAllProducts();
        
        for (Product product : products) {
            out.println("<tr>");
            out.println("<td>" + product.getId() + "</td>");
            out.println("<td>" + product.getName() + "</td>");
            out.println("<td>" + String.format("%.2f", product.getPrice()) + "</td>");
            out.println("<td>");
            // Cart Link
            out.println("  <a href='products?action=add_to_cart&id=" + product.getId() + "'>[🛒 Cart]</a>");
            // CRUD Links
            out.println("  <a href='products?action=edit&id=" + product.getId() + "'>[✏️ Edit]</a>");
            out.println("  <a href='products?action=delete&id=" + product.getId() + "'>[🗑️ Delete]</a>");
            out.println("</td>");
            out.println("</tr>");
        }

        out.println("</table>");
        out.println("<p><a href='index.jsp'>Back to Home</a></p>");
    }

    private void showProductForm(HttpServletRequest request, PrintWriter out, String action) {
        String title = "new".equals(action) ? "Create New Product" : "Edit Product";
        String id = request.getParameter("id");
        Product product = null;

        if ("edit".equals(action) && id != null) {
            product = productDAO.getProduct(Integer.parseInt(id));
        }

        out.println("<h2>" + title + "</h2>");
        out.println("<form method='POST' action='products'>"); 
        out.println("    <input type='hidden' name='action' value='" + ("new".equals(action) ? "create" : "update") + "'>");
        if (product != null) {
             out.println("    <input type='hidden' name='id' value='" + product.getId() + "'>");
             out.println("    <p>Product ID: <strong>" + product.getId() + "</strong></p>");
        }
        out.println("    <p>");
        out.println("        Name: <input type='text' name='name' value='" + (product != null ? product.getName() : "") + "' required>");
        out.println("    </p>");
        out.println("    <p>");
        out.println("        Price (₱): <input type='number' step='0.01' name='price' value='" + (product != null ? product.getPrice() : "") + "' required>");
        out.println("    </p>");
        out.println("    <p>");
        out.println("        <input type='submit' value='" + title + "'>");
        out.println("    </p>");
        out.println("</form>");
        out.println("<p><a href='products'>&lt;&lt; Cancel and Back to List</a></p>");
    }

    private void insertProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String name = request.getParameter("name");
        double price = Double.parseDouble(request.getParameter("price"));
        
        Product newProduct = new Product(name, price);
        productDAO.insertProduct(newProduct);
        
        response.sendRedirect("products"); // Redirect to list view after success
    }

    private void updateProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String name = request.getParameter("name");
        double price = Double.parseDouble(request.getParameter("price"));
        
        Product updatedProduct = new Product(id, name, price);
        productDAO.updateProduct(updatedProduct);
        
        response.sendRedirect("products"); // Redirect to list view after success
    }
    
    private void deleteProduct(HttpServletRequest request, PrintWriter out) {
        int id = Integer.parseInt(request.getParameter("id"));
        
        boolean success = productDAO.deleteProduct(id);

        out.println("<h2>🗑️ Delete Result</h2>");
        if(success) {
            out.println("<p style='color:green;'>✅ Product ID **" + id + "** was successfully **DELETED** from the database!</p>");
        } else {
            out.println("<p style='color:red;'>❌ Failed to delete Product ID **" + id + "**. It may not exist.</p>");
        }
        out.println("<a href='products'>&lt;&lt; Back to Product List</a>");
    }

    private void addToCart(HttpServletRequest request, PrintWriter out) {
        String id = request.getParameter("id");
        Product product = productDAO.getProduct(Integer.parseInt(id));
        
        out.println("<h2>🛒 Add to Cart</h2>");
        if(product != null) {
            out.println("<p style='color:blue;'>✅ **" + product.getName() + "** (ID: " + id + ") successfully **ADDED TO CART**! (In a real app, this would use sessions.)</p>");
        } else {
            out.println("<p style='color:red;'>❌ Could not find product with ID: " + id + ".</p>");
        }
        out.println("<a href='products'>&lt;&lt; Back to Product List</a>");
    }
}