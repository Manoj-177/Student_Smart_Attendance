package com.project;

import java.io.*;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;

@WebServlet("/ViewDataServlet")
public class ViewDataServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        displayStudentData(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        displayStudentData(request, response);
    }

    private void displayStudentData(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        String username = (session != null) ? (String) session.getAttribute("username") : null;

        if (username == null) {
            out.println("<h2 style='color:red;'>You must be logged in to view your data.</h2>");
            out.println("<a href='index.html'>Go to Login</a>");
            return;
        }

        String url = "jdbc:mysql://localhost:3306/project2";
        String dbUser = "root";
        String dbPassword = "manoj123";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, dbUser, dbPassword);
            String sql = "SELECT * FROM studentdetails WHERE username = ? ORDER BY year, section, id;";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            out.println("<html><head><title>Student Details</title><style>");
            out.println("table { border-collapse: collapse; width: 90%; margin: 20px auto; font-family: Arial; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
            out.println("th, td { padding: 10px; text-align: left; border-bottom: 1px solid #ddd; }");
            out.println("th { background-color: #007bff; color: white; }");
            out.println("tr:nth-child(even) { background-color: #f2f2f2; }");
            out.println("tr:hover { background-color: #e9f5ff; }");
            out.println("h2, h3 { text-align: center; font-family: Arial; }");
            out.println("a.edit-link { color: blue; text-decoration: none; font-weight: bold; }");
            out.println("a.delete-link { color: red; text-decoration: none; font-weight: bold; margin-left: 10px; }");
            out.println("button { margin: 20px auto; padding: 10px 20px; font-size: 16px; border: none; border-radius: 5px; background-color: #28a745; color: white; cursor: pointer; display: block; }");
            out.println("button:hover { background-color: #218838; }");
            out.println("</style></head><body>");

            out.println("<h2>Student Details (Grouped by Year and Section)</h2>");

            String currentGroup = "";
            boolean hasData = false;
            boolean tableOpen = false;

            while (rs.next()) {
                hasData = true;
                String year = rs.getString("year");
                String section = rs.getString("section");
                String group = year + " - Section " + section;

                if (!group.equals(currentGroup)) {
                    if (tableOpen) out.println("</table>");
                    out.println("<h3>" + group + "</h3>");
                    out.println("<table border='1'>");
                    out.println("<tr><th>Id</th><th>First Name</th><th>Last Name</th><th>DOB</th><th>Father Name</th><th>Mother Name</th><th>Phone</th><th>Email</th><th>Address</th><th>Actions</th></tr>");
                    currentGroup = group;
                    tableOpen = true;
                }

                int id = rs.getInt("id");
                out.println("<tr>");
                out.println("<td>" + id + "</td>");
                out.println("<td>" + rs.getString("first_name") + "</td>");
                out.println("<td>" + rs.getString("last_name") + "</td>");
                out.println("<td>" + rs.getString("dob") + "</td>");
                out.println("<td>" + rs.getString("parent_name") + "</td>");
                out.println("<td>" + rs.getString("mother_name") + "</td>");
                out.println("<td>" + rs.getString("phone") + "</td>");
                out.println("<td>" + rs.getString("email") + "</td>");
                out.println("<td>" + rs.getString("address") + "</td>");
                out.println("<td>");
                out.println("<a class='edit-link' href='EditStudentServlet?id=" + id + "'>Edit</a>");
                out.println("<a class='delete-link' href='DeleteStudentServlet?id=" + id + "' onclick='return confirm(\"Are you sure you want to delete this record?\");'>Delete</a>");
                out.println("</td>");
                out.println("</tr>");
            }

            if (tableOpen) out.println("</table>");
            if (!hasData) out.println("<p style='text-align:center;'>No student records found.</p>");

            out.println("<form action='manage_students.html'><button type='submit'>Go Back</button></form>");
            out.println("</body></html>");

            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            out.println("<pre style='color:red;'>");
            e.printStackTrace(out);
            out.println("</pre>");
        }
    }
}
