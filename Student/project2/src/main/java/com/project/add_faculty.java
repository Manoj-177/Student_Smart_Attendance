package com.project;

import jakarta.servlet.ServletException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;


import java.io.*;

@WebServlet("/add_faculty")
public class add_faculty extends HttpServlet {
	private static final long serialVersionUID = 1L;
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("text/html");
		PrintWriter out = response.getWriter();
		HttpSession session = request.getSession(false);
		String username = null;
		if(session != null) {
			username = (String) session.getAttribute("username");
		}
		if (username == null) {
            out.println("<h2 style='color:red;'>You must be logged in to insert data.</h2>");
            out.println("<a href='index.html'>Go to Login</a>");
            return;
        }
        String fname = request.getParameter("firstName");
        String lname = request.getParameter("lastName");
        String dob = request.getParameter("dob");
        String gender = request.getParameter("gender");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String address = request.getParameter("address");
        try {
        	Connection con = DBconn.getConnection();
        	String sql = "insert into facultydetails (username, first_name, last_name, dob, gender, phone, email, address) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        	PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, username); // logged-in user
            stmt.setString(2, fname);
            stmt.setString(3, lname);
            stmt.setString(4, dob);
            stmt.setString(5, gender);
            stmt.setString(6, phone);
            stmt.setString(7, email);
            stmt.setString(8, address);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                out.println("<html><body>");
                out.println("<h2 style='color:green;'>Data inserted successfully!</h2>");
                out.println("<br>");
                out.println("<form action='manage_teachers.html'>");
                out.println("<button type='submit'>Go Back</button>");
                out.println("</form>");
                out.println("</body></html>");
            }
            stmt.close();
            con.close();
        	
        }catch (SQLException e) {
            out.println("<h2 style='color:red;'>Database Error: " + e.getMessage() + "</h2>");
        } catch (Exception e) {
        	e.printStackTrace();
        	out.println("<h2 style='color:red;'>Error: " + e.getMessage() + "</h2>");
        }
	}

}
