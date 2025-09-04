package com.project;

import jakarta.servlet.ServletException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Servlet implementation class EditFacultyServlet
 */
@WebServlet("/EditFacultyServlet")
public class EditFacultyServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	 @Override
	    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
	        String idStr = request.getParameter("id");
	        response.setContentType("text/html");
	        PrintWriter out = response.getWriter();
	        try {
	        	Connection con = DBconn.getConnection();
	            PreparedStatement ps = con.prepareStatement("SELECT * FROM facultydetails WHERE id = ?");
	            ps.setInt(1, Integer.parseInt(idStr));
	            ResultSet rs = ps.executeQuery();

	            if (rs.next()) {
	                out.println("<!DOCTYPE html>");
	                out.println("<html><head><title>Edit Faculty</title>");
	                out.println("<style>");
	                out.println("form { width: 60%; margin: auto; font-family: Arial; }");
	                out.println("input, textarea { width: 100%; padding: 8px; margin: 5px 0; }");
	                out.println("input[type=submit], button { background-color: #007bff; color: white; border: none; padding: 10px; cursor: pointer; }");
	                out.println("input[type=submit]:hover, button:hover { background-color: #0056b3; }");
	                out.println("h1 { text-align: center; }");
	                out.println("</style>");
	                out.println("</head><body>");

	                out.println("<h1>Edit Faculty</h1>");
	                out.println("<form action='UpDataFacultyServlet' method='post'>"); // ✅ Corrected action

	                out.println("<input type='hidden' name='id' value='" + rs.getInt("id") + "'>");
	                out.println("First Name: <input type='text' name='first_name' value='" + rs.getString("first_name") + "' required><br>");
	                out.println("Last Name: <input type='text' name='last_name' value='" + rs.getString("last_name") + "' required><br>");
	                out.println("DOB: <input type='date' name='dob' value='" + rs.getString("dob") + "' required><br>");
	                out.println("Phone: <input type='text' name='phone' value='" + rs.getString("phone") + "' required><br>");
	                out.println("Email: <input type='email' name='email' value='" + rs.getString("email") + "' required><br>");
	                out.println("Address: <textarea name='address' required>" + rs.getString("address") + "</textarea><br>");
	                out.println("<input type='submit' value='Update Faculty'>");

	                out.println("</form>");

	                // ✅ Back to List button (submits to ViewDataServlet)
	                out.println("<div style='text-align:center; margin-top:20px;'>");
	                out.println("<form action='ViewFacultyDtaServlet' method='post'>");
	                out.println("<button type='submit'>Back to List</button>");
	                out.println("</form>");
	                out.println("</div>");

	                out.println("</body></html>");
	            } else {
	                out.println("<p style='color:red;'>Faculty not found!</p>");
	            }

	            rs.close();
	            ps.close();
	            con.close();

	        } catch (Exception e) {
	            out.println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
	            e.printStackTrace(out);
	        }

} }
