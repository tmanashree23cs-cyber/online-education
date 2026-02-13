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

@WebServlet("/courseprocess")
public class CourseProcessServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String studentId = request.getParameter("student_id");
        String course = request.getParameter("s_course");

        if (name == null || studentId == null || course == null ||
            name.isEmpty() || studentId.isEmpty() || course.isEmpty()) {

            response.getWriter().println("Form data missing");
            return;
        }

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            // Load JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Railway ENV Variables
            String host = System.getenv("MYSQLHOST");
            String port = System.getenv("MYSQLPORT");
            String db   = System.getenv("MYSQLDATABASE");
            String user = System.getenv("MYSQLUSER");
            String pass = System.getenv("MYSQLPASSWORD");

            // Fallback if ENV not found (for local testing)
           if (host == null || port == null || db == null || user == null || pass == null) {
                host = "yamanote.proxy.rlwy.net";
                port = "18276";
                db   = "railway";     // 🔁 change if your local DB name is different
                user = "root";
                pass = "vCLPACKqVaHaxIFrRJUJsBtijCDpDifv";          // 🔁 change your local MySQL password
            }

            // JDBC URL
            String jdbcUrl =
                    "jdbc:mysql://" + host + ":" + port + "/" + db +
                    "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

            // Create Connection
            conn = DriverManager.getConnection(jdbcUrl, user, pass);

            // Insert Query with created_at
            String sql = "INSERT INTO course (name, student_id, s_course, created_at) VALUES (?, ?, ?, NOW())";

            ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, studentId);
            ps.setString(3, course);

            ps.executeUpdate();

            response.sendRedirect("view.jsp");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("DB ERROR: " + e.getMessage());
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
            try { if (conn != null) conn.close(); } catch (Exception ignored) {}
        }
    }
}
