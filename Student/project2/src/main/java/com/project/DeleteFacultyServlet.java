package com.project;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 * Servlet implementation class DeleteFacultyServlet
 */
@WebServlet("/DeleteFacultyServlet")
public class DeleteFacultyServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	@Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String idStr = request.getParameter("id");
        try {
        	Connection con = DBconn.getConnection();
            PreparedStatement ps = con.prepareStatement("DELETE FROM facultydetails WHERE id = ?");
            ps.setInt(1, Integer.parseInt(idStr));
            ps.executeUpdate();
            ps.close();
            con.close();
            response.sendRedirect("ViewFacultyDtaServlet");

        } catch (Exception e) {
            response.setContentType("text/html");
            response.getWriter().println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
        }

} }
