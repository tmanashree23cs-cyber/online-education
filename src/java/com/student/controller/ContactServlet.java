package com.student.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/contact")
public class ContactServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String message = request.getParameter("message");

        if (name == null || email == null || message == null ||
            name.isEmpty() || email.isEmpty() || message.isEmpty()) {

            response.getWriter().println("All fields are required!");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            // ===== Environment Variables (Railway) =====
            String host = System.getenv("MYSQLHOST");
            String port = System.getenv("MYSQLPORT");
            String db   = System.getenv("MYSQLDATABASE");
            String user = System.getenv("MYSQLUSER");
            String pass = System.getenv("MYSQLPASSWORD");

            // ===== Local Database Fallback =====
             if (host == null || port == null || db == null || user == null || pass == null) {
                host = "yamanote.proxy.rlwy.net";
                port = "18276";
                db   = "railway";     // 🔁 change if your local DB name is different
                user = "root";
                pass = "vCLPACKqVaHaxIFrRJUJsBtijCDpDifv";          // 🔁 change your local MySQL password
            }

            String jdbcUrl =
                    "jdbc:mysql://" + host + ":" + port + "/" + db +
                    "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

            // ===== Try-with-resources (JDK 1.8 Best Practice) =====
            try (Connection conn = DriverManager.getConnection(jdbcUrl, user, pass);
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO contact(name, email, message) VALUES (?, ?, ?)")) {

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, message);

                ps.executeUpdate();
            }

            response.sendRedirect("thanks.html");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Database Error: " + e.getMessage());
        }
    }

    // Test URL: http://localhost:8080/YourProjectName/contact
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.getWriter().println("ContactServlet is working...");
    }
}
