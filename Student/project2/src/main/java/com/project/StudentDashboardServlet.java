package com.project;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/StudentDashboardServlet")
public class StudentDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/project2", "root", "manoj123");
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        Integer studentId = (session != null) ? (Integer) session.getAttribute("studentId") : null;

        if (studentId == null) {
            out.println("<p>Please <a href='index.html'>login</a> first.</p>");
            return;
        }

        out.println("<html><head><title>Student Dashboard</title><style>");
        out.println("body { font-family: Arial; background-color: #f0f8ff; padding: 20px; }");
        out.println("table { border-collapse: collapse; width: 100%; margin-top: 10px; }");
        out.println("th, td { border: 1px solid #666; padding: 8px; text-align: center; }");
        out.println("th { background-color: #d3d3d3; }");
        out.println("</style></head><body>");
        out.println("<h1>Student Dashboard</h1>");

        try (Connection con = getConnection()) {
            // Attendance History
            PreparedStatement attStmt = con.prepareStatement(
                "SELECT date, status FROM attendance WHERE student_id = ? ORDER BY date DESC"
            );
            attStmt.setInt(1, studentId);
            ResultSet attRs = attStmt.executeQuery();

            out.println("<h2>Attendance History</h2>");
            out.println("<table><tr><th>Date</th><th>Status</th></tr>");
            while (attRs.next()) {
                out.println("<tr><td>" + attRs.getDate("date") + "</td><td>" + attRs.getString("status") + "</td></tr>");
            }
            out.println("</table>");
            attRs.close();
            attStmt.close();

            // Leave Request Form
            out.println("<h2>Apply for Leave</h2>");
            out.println("<form method='post' action='LeaveRequestServlet'>");
            out.println("<input type='hidden' name='studentId' value='" + studentId + "'>");
            out.println("From: <input type='date' name='fromDate' required><br>");
            out.println("To: <input type='date' name='toDate' required><br>");
            out.println("Reason:<br><textarea name='reason' rows='4' cols='50' required></textarea><br>");
            out.println("<input type='submit' value='Apply for Leave'>");
            out.println("</form>");

            // Leave History
            PreparedStatement leaveStmt = con.prepareStatement(
                "SELECT from_date, to_date, reason, status FROM leave_requests WHERE student_id = ? ORDER BY from_date DESC"
            );
            leaveStmt.setInt(1, studentId);
            ResultSet leaveRs = leaveStmt.executeQuery();

            out.println("<h2>Your Leave Requests</h2>");
            out.println("<table><tr><th>From</th><th>To</th><th>Reason</th><th>Status</th></tr>");
            while (leaveRs.next()) {
                out.println("<tr><td>" + leaveRs.getDate("from_date") + "</td><td>" +
                    leaveRs.getDate("to_date") + "</td><td>" + leaveRs.getString("reason") +
                    "</td><td>" + leaveRs.getString("status") + "</td></tr>");
            }
            out.println("</table>");
            leaveRs.close();
            leaveStmt.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<p>Error: " + e.getMessage() + "</p>");
        }

        out.println("</body></html>");
    }
}
