package com.project;

import java.io.*;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;

@WebServlet("/UpDataServlet")
public class UpDataServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // ✅ Handles POST (form submission)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String firstName = request.getParameter("first_name");
        String lastName = request.getParameter("last_name");
        String dob = request.getParameter("dob");
        String parentName = request.getParameter("parent_name");
        String motherName = request.getParameter("mother_name");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String address = request.getParameter("address");

        String url = "jdbc:mysql://localhost:3306/project2";
        String dbUser = "root";
        String dbPassword = "manoj123";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, dbUser, dbPassword);

            String sql = "UPDATE studentdetails SET first_name=?, last_name=?, dob=?, parent_name=?, mother_name=?, phone=?, email=?, address=? WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, dob);
            ps.setString(4, parentName);
            ps.setString(5, motherName);
            ps.setString(6, phone);
            ps.setString(7, email);
            ps.setString(8, address);
            ps.setInt(9, id);

            ps.executeUpdate();
            ps.close();
            con.close();

            // ✅ Redirect back to student list after update
            response.sendRedirect("ViewDataServlet");

        } catch (Exception e) {
            response.setContentType("text/html");
            PrintWriter out = response.getWriter();
            out.println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
            e.printStackTrace(out);
        }
    }

    // 🔒 Optional: Block GET requests to avoid 405
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "GET method is not allowed.");
    }
}
