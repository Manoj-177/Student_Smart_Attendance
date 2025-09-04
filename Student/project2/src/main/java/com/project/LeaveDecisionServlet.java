package com.project;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/LeaveDecisionServlet")
public class LeaveDecisionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String[] leaveIds = request.getParameterValues("leaveIds");

        if (leaveIds != null) {
            try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/project2", "root", "manoj123")) {
                for (String leaveId : leaveIds) {
                    String status = request.getParameter("status_" + leaveId);
                    if (status != null) {
                        PreparedStatement pst = con.prepareStatement(
                            "UPDATE leave_requests SET status=? WHERE id=?"
                        );
                        pst.setString(1, status);
                        pst.setInt(2, Integer.parseInt(leaveId));
                        pst.executeUpdate();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        response.sendRedirect("TeacherDashboardServlet?leaveStatusUpdated=true");
    }
}
