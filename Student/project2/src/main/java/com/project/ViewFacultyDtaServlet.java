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
import java.sql.PreparedStatement;
import java.sql.ResultSet;


@WebServlet("/ViewFacultyDtaServlet")
public class ViewFacultyDtaServlet extends HttpServlet {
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
	        try {
	            Connection conn = DBconn.getConnection();
	            String sql = "SELECT * FROM facultydetails WHERE username = ? ORDER BY id;";
	            PreparedStatement stmt = conn.prepareStatement(sql);
	            stmt.setString(1, username);
	            ResultSet rs = stmt.executeQuery();

	            out.println("<html><head><title>Faculty Details</title><style>");
	            out.println("table { border-collapse: collapse; width: 90%; margin: 20px auto; font-family: Arial; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
	            out.println("th, td { padding: 10px; text-align: left; border-bottom: 1px solid #ddd; }");
	            out.println("th { background-color: #007bff; color: white; }");
	            out.println("tr:nth-child(even) { background-color: #f2f2f2; }");
	            out.println("tr:hover { background-color: #e9f5ff; }");
	            out.println("a.edit-link { color: blue; text-decoration: none; font-weight: bold; }");
	            out.println("a.delete-link { color: red; text-decoration: none; font-weight: bold; margin-left: 10px; }");
	            out.println("h2 { text-align: center; font-family: Arial; }");
	            out.println("button { margin: 20px auto; padding: 10px 20px; font-size: 16px; border: none; border-radius: 5px; background-color: #28a745; color: white; cursor: pointer; display: block; }");
	            out.println("button:hover { background-color: #218838; }");
	            out.println("</style></head><body>");

	            out.println("<h2>Faculty Details</h2>");
	            out.println("<table border='1'>");
	            out.println("<tr><th>Id</th><th>First Name</th><th>Last Name</th><th>DOB</th><th>Phone</th><th>Email</th><th>Address</th><th>Actions</th></tr>");

	            boolean hasData = false;
	            while (rs.next()) {
	                hasData = true;
	                int id = rs.getInt("id");

	                out.println("<tr>");
	                out.println("<td>" + id + "</td>");
	                out.println("<td>" + rs.getString("first_name") + "</td>");
	                out.println("<td>" + rs.getString("last_name") + "</td>");
	                out.println("<td>" + rs.getString("dob") + "</td>");
	                out.println("<td>" + rs.getString("phone") + "</td>");
	                out.println("<td>" + rs.getString("email") + "</td>");
	                out.println("<td>" + rs.getString("address") + "</td>");

	                out.println("<td>");
	                out.println("<a class='edit-link' href='EditFacultyServlet?id=" + id + "'>Edit</a>");
	                out.println("<a class='delete-link' href='DeleteFacultyServlet?id=" + id + "' onclick='return confirm(\"Are you sure you want to delete this record?\");'>Delete</a>");
	                out.println("</td>");

	                out.println("</tr>");
	            }

	            if (!hasData) {
	                out.println("<tr><td colspan='10'>No records found.</td></tr>");
	            }

	            out.println("</table>");
	            out.println("<form action='manage_teachers.html'><button type='submit'>Go Back</button></form>");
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