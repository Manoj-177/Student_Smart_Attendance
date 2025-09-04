package com.project;

import java.io.*;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;

@WebServlet("/EditStudentServlet")
public class EditStudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String idStr = request.getParameter("id");
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String url = "jdbc:mysql://localhost:3306/project2";
        String dbUser = "root";
        String dbPassword = "manoj123";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, dbUser, dbPassword);
            PreparedStatement ps = con.prepareStatement("SELECT * FROM studentdetails WHERE id = ?");
            ps.setInt(1, Integer.parseInt(idStr));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                out.println("<!DOCTYPE html>");
                out.println("<html><head><title>Edit Student</title>");
                out.println("<style>");
                out.println("form { width: 60%; margin: auto; font-family: Arial; }");
                out.println("input, textarea { width: 100%; padding: 8px; margin: 5px 0; }");
                out.println("input[type=submit], button { background-color: #007bff; color: white; border: none; padding: 10px; cursor: pointer; }");
                out.println("input[type=submit]:hover, button:hover { background-color: #0056b3; }");
                out.println("h1 { text-align: center; }");
                out.println("</style>");
                out.println("</head><body>");

                out.println("<h1>Edit Student</h1>");
                out.println("<form action='UpDataServlet' method='post'>"); // ✅ Corrected action

                out.println("<input type='hidden' name='id' value='" + rs.getInt("id") + "'>");
                out.println("First Name: <input type='text' name='first_name' value='" + rs.getString("first_name") + "' required><br>");
                out.println("Last Name: <input type='text' name='last_name' value='" + rs.getString("last_name") + "' required><br>");
                out.println("DOB: <input type='date' name='dob' value='" + rs.getString("dob") + "' required><br>");
                out.println("Father Name: <input type='text' name='parent_name' value='" + rs.getString("parent_name") + "' required><br>");
                out.println("Mother Name: <input type='text' name='mother_name' value='" + rs.getString("mother_name") + "' required><br>");
                out.println("Phone: <input type='text' name='phone' value='" + rs.getString("phone") + "' required><br>");
                out.println("Email: <input type='email' name='email' value='" + rs.getString("email") + "' required><br>");
                out.println("Address: <textarea name='address' required>" + rs.getString("address") + "</textarea><br>");
                out.println("<input type='submit' value='Update Student'>");

                out.println("</form>");

                // ✅ Back to List button (submits to ViewDataServlet)
                out.println("<div style='text-align:center; margin-top:20px;'>");
                out.println("<form action='ViewDataServlet' method='post'>");
                out.println("<button type='submit'>Back to List</button>");
                out.println("</form>");
                out.println("</div>");

                out.println("</body></html>");
            } else {
                out.println("<p style='color:red;'>Student not found!</p>");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            out.println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
            e.printStackTrace(out);
        }
    }
}
