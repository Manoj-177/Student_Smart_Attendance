package com.project;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/LeaveRequestServlet")
public class LeaveRequestServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int studentId = Integer.parseInt(request.getParameter("studentId"));
        String fromDate = request.getParameter("fromDate");
        String toDate = request.getParameter("toDate");
        String reason = request.getParameter("reason");

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/project2", "root", "manoj123")) {
            PreparedStatement pst = con.prepareStatement(
                "INSERT INTO leave_requests (student_id, from_date, to_date, reason) VALUES (?, ?, ?, ?)"
            );
            pst.setInt(1, studentId);
            pst.setString(2, fromDate);
            pst.setString(3, toDate);
            pst.setString(4, reason);
            pst.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.sendRedirect("StudentDashboardServlet");
    }
}
