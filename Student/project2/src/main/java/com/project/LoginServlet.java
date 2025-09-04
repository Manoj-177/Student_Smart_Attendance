package com.project;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        String url = "jdbc:mysql://localhost:3306/project2";
        String dbUser = "root";
        String dbPass = "manoj123";

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, dbUser, dbPass);

            String tableName = "";
            String redirectPage = "";

            switch (role) {
                case "manager":
                    tableName = "manager";
                    redirectPage = "manager.html";
                    break;
                case "faculty":
                    tableName = "teacher";
                    redirectPage = "TeacherDashboardServlet";
                    break;
                case "student":
                    tableName = "student";
                    redirectPage = "StudentDashboardServlet";
                    break;
                default:
                    out.println("<h3>Invalid Role Selected!</h3>");
                    return;
            }

            String sql = "SELECT * FROM " + tableName + " WHERE username = ? AND password = ? AND role = ?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, role);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                HttpSession session = request.getSession();
                session.setAttribute("username", username);
                response.sendRedirect(redirectPage);
            } else {
                // Invalid credentials
                out.println("<div style='display: flex; justify-content: center; align-items: center; height: 100vh;'>");
                out.println("  <div style='border: 2px solid #ccc; padding: 30px; border-radius: 10px; text-align: center;'>");
                out.println("    <h3 style='color:red;'>Invalid username, password, or role!</h3>");
                out.println("    <a href='index.html' style='padding: 10px 20px; background-color: #007bff; color: white; "
                        + "text-decoration: none; border-radius: 5px; border: none; display: inline-block; margin-top: 10px;'>Try Again</a>");
                out.println("  </div>");
                out.println("</div>");
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h2>Error: " + e.getMessage() + "</h2>");
        }
    }
}
