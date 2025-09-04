package com.project;
import java.io.*;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/AddStudentServlet")
public class AddStudentServlet extends HttpServlet {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String f = request.getParameter("first_name");
        String l = request.getParameter("last_name");
        String dob = request.getParameter("dob");
        String g = request.getParameter("gender");
        String p = request.getParameter("parent_name");
        String m = request.getParameter("mother_name");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String address = request.getParameter("address");
        String year = request.getParameter("year");
        String section = request.getParameter("section");

        try (Connection con = DBconn.getConnection()) {
            PreparedStatement pst = con.prepareStatement(
                "INSERT INTO studentdetails (first_name, last_name, dob, gender, parent_name, mother_name, phone, email, address, year, section) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
            pst.setString(1, f); pst.setString(2, l); pst.setString(3, dob);
            pst.setString(4, g); pst.setString(5, p); pst.setString(6, m);
            pst.setString(7, phone); pst.setString(8, email); pst.setString(9, address);
            pst.setString(10, year); pst.setString(11, section);
            pst.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.sendRedirect("TeacherDashboardServlet?year=" + year + "&section=" + section);
    }
}

