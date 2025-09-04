package com.project;

import java.io.*;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/MarkAttendanceServlet")
public class MarkAttendanceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/project2", "root", "manoj123");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String year = request.getParameter("year");
        String section = request.getParameter("section");
        String date = request.getParameter("date");

        try (Connection con = getConnection()) {
            // Get all students for the selected year and section
            PreparedStatement ps = con.prepareStatement("SELECT id FROM studentdetails WHERE year=? AND section=?");
            ps.setString(1, year);
            ps.setString(2, section);
            ResultSet rs = ps.executeQuery();

            PreparedStatement insert = con.prepareStatement("INSERT INTO attendance (student_id, status, date) VALUES (?, ?, ?)");

            while (rs.next()) {
                int studentId = rs.getInt("id");
                String paramName = "attendance_" + studentId;
                String status = request.getParameter(paramName); // will be 'present' or 'absent'

                if (status != null) {
                    insert.setInt(1, studentId);
                    insert.setString(2, status);
                    insert.setString(3, date);
                    insert.executeUpdate();
                }
            }

            insert.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.sendRedirect("TeacherDashboardServlet?year=" + year + "&section=" + section + "&date=" + date + "&attendanceSuccess=true");
    }
}
