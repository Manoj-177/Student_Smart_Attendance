package com.project;

import java.io.*;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/DeleteStudentServlet")
public class DeleteStudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String idStr = request.getParameter("id");

        String url = "jdbc:mysql://localhost:3306/project2";
        String dbUser = "root";
        String dbPassword = "manoj123";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, dbUser, dbPassword);

            PreparedStatement ps = con.prepareStatement("DELETE FROM studentdetails WHERE id = ?");
            ps.setInt(1, Integer.parseInt(idStr));
            ps.executeUpdate();

            ps.close();
            con.close();

            response.sendRedirect("ViewDataServlet");

        } catch (Exception e) {
            response.setContentType("text/html");
            response.getWriter().println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
        }
    }
}
