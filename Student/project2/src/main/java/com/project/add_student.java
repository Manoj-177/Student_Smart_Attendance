package com.project;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/add_student")
public class add_student extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("text/html");
		PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        String username = (session != null) ? (String) session.getAttribute("username") : null;

        if (username == null) {
            out.println("<h2 style='color:red;'>You must be logged in to insert data.</h2>");
            out.println("<a href='index.html'>Go to Login</a>");
            return;
        }

        String fname = request.getParameter("firstName");
        String lname = request.getParameter("lastName");
        String dob = request.getParameter("dob");
        String gender = request.getParameter("gender");
        String fatherName = request.getParameter("parentName");
        String motherName = request.getParameter("motherName");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String address = request.getParameter("address");
        String year = request.getParameter("year");
        String section = request.getParameter("section");

        String url = "jdbc:mysql://localhost:3306/project2";
        String dbUser = "root";
        String dbPassword = "manoj123";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, dbUser, dbPassword);

            String sql = "INSERT INTO studentdetails (username, first_name, last_name, dob, gender, parent_Name, mother_Name, phone, email, address, year, section) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, fname);
            stmt.setString(3, lname);
            stmt.setString(4, dob);
            stmt.setString(5, gender);
            stmt.setString(6, fatherName);
            stmt.setString(7, motherName);
            stmt.setString(8, phone);
            stmt.setString(9, email);
            stmt.setString(10, address);
            stmt.setString(11, year);
            stmt.setString(12, section);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                out.println("<html><body>");
                out.println("<h2 style='color:green;'>Student added successfully!</h2>");
                out.println("<form action='manage_students.html'>");
                out.println("<button type='submit'>Go Back</button>");
                out.println("</form>");
                out.println("</body></html>");
            }

            stmt.close();
            conn.close();

        } catch (SQLException e) {
            out.println("<h2 style='color:red;'>Database Error: " + e.getMessage() + "</h2>");
        } catch (Exception e) {
            e.printStackTrace(out);
        }
	}
}
