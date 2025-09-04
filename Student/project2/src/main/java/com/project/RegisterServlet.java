package com.project;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String url = "jdbc:mysql://localhost:3306/project2";
        String dbUser = "root";
        String dbPass = "manoj123";

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        // Decide table based on role
        String tableName = "";
        String redirectPage = "";

        switch (role) {
            case "Faculty":
                tableName = "teacher";
                redirectPage = "teacher.html";
                break;
            case "Student":
                tableName = "student";
                redirectPage = "student.html";
                break;
            case "Manager":
                tableName = "manager";
                redirectPage = "manager.html";
                break;
            default:
                out.println("<h2>Invalid role selected!</h2>");
                return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, dbUser, dbPass);

            // Check if username already exists in the specific table
            String checkSql = "SELECT COUNT(*) FROM " + tableName + " WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            rs.close();
            checkStmt.close();

            if (count > 0) {
                out.println("<h2>Username already exists in " + tableName + ". Please choose another.</h2>");
                out.println("<a href='signup.html'>Try Again</a>");
            } else {
                // Insert into the correct table
                String insertSql = "INSERT INTO " + tableName + " (username, email, password, role) VALUES (?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(insertSql);
                stmt.setString(1, username);
                stmt.setString(2, email);
                stmt.setString(3, password);
                stmt.setString(4, role);
                int rows = stmt.executeUpdate();

                if (rows > 0) {
                    HttpSession session = request.getSession();
                    session.setAttribute("username", username);
                    response.sendRedirect(redirectPage);
                } else {
                    out.println("<h2>Signup Failed. Please try again.</h2>");
                }

                stmt.close();
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h2>Error: " + e.getMessage() + "</h2>");
        }
    }
}
