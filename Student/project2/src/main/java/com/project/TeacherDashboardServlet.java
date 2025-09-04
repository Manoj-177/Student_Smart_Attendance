package com.project;

import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/TeacherDashboardServlet")
public class TeacherDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/project2", "root", "manoj123");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        String selectedYear = request.getParameter("year");
        String selectedSection = request.getParameter("section");
        String selectedDate = request.getParameter("date");
        String attendanceSuccess = request.getParameter("attendanceSuccess");
        String leaveStatusUpdated = request.getParameter("leaveStatusUpdated");

        out.println("<html><head><title>Teacher Dashboard</title>");
        out.println("<style>");
        out.println("body { font-family: Arial; background-color: #eef; padding: 30px; }");
        out.println(".success { background: #cfc; border: 1px solid #6c6; padding: 10px; margin-bottom: 10px; }");
        out.println(".form-section { margin-bottom: 20px; }");
        out.println("table { border-collapse: collapse; width: 100%; margin-top: 10px; }");
        out.println("th, td { border: 1px solid #000; padding: 8px; text-align: center; }");
        out.println("th { background-color: #ddd; }");
        out.println("input[type=submit], button { padding: 6px 14px; margin-top: 10px; }");
        out.println("</style></head><body>");

        out.println("<h1>Teacher Dashboard</h1>");

        if (attendanceSuccess != null) {
            out.println("<div class='success'>Attendance submitted successfully!</div>");
        }
        if (leaveStatusUpdated != null) {
            out.println("<div class='success'>Leave request updated successfully!</div>");
        }

        // Filter form
        out.println("<div class='form-section'><form method='get' action='TeacherDashboardServlet'>");
        out.println("Year: <select name='year' required>");
        out.println("<option value=''>Select</option>");
        for (String year : List.of("1st Year", "2nd Year", "3rd Year")) {
            out.println("<option value='" + year + "'" + (year.equals(selectedYear) ? " selected" : "") + ">" + year + "</option>");
        }
        out.println("</select>");

        out.println(" Section: <select name='section' required>");
        out.println("<option value=''>Select</option>");
        for (String sec : List.of("A", "B", "C")) {
            out.println("<option value='" + sec + "'" + (sec.equals(selectedSection) ? " selected" : "") + ">" + sec + "</option>");
        }
        out.println("</select>");

        out.println(" Date: <input type='date' name='date' value='" + (selectedDate != null ? selectedDate : LocalDate.now()) + "' required>");
        out.println("<input type='submit' value='Filter'>");
        out.println("</form></div>");

        if (selectedYear != null && selectedSection != null && selectedDate != null) {
            try (Connection con = getConnection()) {
                // === Attendance Form ===
                PreparedStatement pst = con.prepareStatement(
                    "SELECT id, first_name, last_name FROM studentdetails " +
                    "WHERE year=? AND section=? AND id NOT IN " +
                    "(SELECT student_id FROM attendance WHERE date=?)"
                );
                pst.setString(1, selectedYear);
                pst.setString(2, selectedSection);
                pst.setString(3, selectedDate);
                ResultSet rs = pst.executeQuery();

                out.println("<h2>Mark Attendance</h2>");
                out.println("<form method='post' action='MarkAttendanceServlet'>");
                out.println("<input type='hidden' name='year' value='" + selectedYear + "'>");
                out.println("<input type='hidden' name='section' value='" + selectedSection + "'>");
                out.println("<input type='hidden' name='date' value='" + selectedDate + "'>");
                out.println("<table><tr><th>ID</th><th>Name</th><th>Attendance</th></tr>");

                boolean foundStudents = false;
                while (rs.next()) {
                    foundStudents = true;
                    int id = rs.getInt("id");
                    String name = rs.getString("first_name") + " " + rs.getString("last_name");
                    out.println("<tr><td>" + id + "</td><td>" + name + "</td><td>");
                    out.println("<input type='radio' name='attendance_" + id + "' value='present' required> Present ");
                    out.println("<input type='radio' name='attendance_" + id + "' value='absent'> Absent");
                    out.println("</td></tr>");
                }
                out.println("</table>");
                if (foundStudents) {
                    out.println("<input type='submit' value='Submit Attendance'></form>");
                } else {
                    out.println("</form><p><i>All students already marked for this date.</i></p>");
                }
                rs.close();
                pst.close();

                // === View Submitted Attendance ===
                PreparedStatement viewPst = con.prepareStatement(
                    "SELECT a.student_id, s.first_name, s.last_name, a.status FROM attendance a " +
                    "JOIN studentdetails s ON a.student_id = s.id " +
                    "WHERE s.year=? AND s.section=? AND a.date=?"
                );
                viewPst.setString(1, selectedYear);
                viewPst.setString(2, selectedSection);
                viewPst.setString(3, selectedDate);
                ResultSet viewRs = viewPst.executeQuery();

                out.println("<h3>Submitted Attendance</h3>");
                out.println("<table><tr><th>ID</th><th>Name</th><th>Status</th></tr>");
                while (viewRs.next()) {
                    int sid = viewRs.getInt("student_id");
                    String fullName = viewRs.getString("first_name") + " " + viewRs.getString("last_name");
                    String status = viewRs.getString("status");
                    out.println("<tr><td>" + sid + "</td><td>" + fullName + "</td><td>" + status + "</td></tr>");
                }
                out.println("</table>");
                viewRs.close();
                viewPst.close();
             // === Leave Requests ===
                PreparedStatement leavePst = con.prepareStatement(
                    "SELECT lr.id, s.first_name, s.last_name, lr.from_date, lr.to_date, lr.reason, lr.status " +
                    "FROM leave_requests lr JOIN studentdetails s ON lr.student_id = s.id " +
                    "WHERE s.year=? AND s.section=? AND lr.status = 'Pending'"
                );
                leavePst.setString(1, selectedYear);
                leavePst.setString(2, selectedSection);
                ResultSet leaveRs = leavePst.executeQuery();

                out.println("<h2>Leave Requests</h2>");
                out.println("<form method='post' action='LeaveDecisionServlet'>");
                out.println("<table><tr><th>Student</th><th>From</th><th>To</th><th>Reason</th><th>Action</th></tr>");
                while (leaveRs.next()) {
                    int leaveId = leaveRs.getInt("id");
                    String student = leaveRs.getString("first_name") + " " + leaveRs.getString("last_name");

                    out.println("<tr><td>" + student + "</td>");
                    out.println("<td>" + leaveRs.getDate("from_date") + "</td>");
                    out.println("<td>" + leaveRs.getDate("to_date") + "</td>");
                    out.println("<td>" + leaveRs.getString("reason") + "</td><td>");

                    out.println("<input type='radio' name='status_" + leaveId + "' value='Approved' required> Approve ");
                    out.println("<input type='radio' name='status_" + leaveId + "' value='Rejected'> Reject");
                    out.println("<input type='checkbox' name='leaveIds' value='" + leaveId + "' checked hidden>");

                    out.println("</td></tr>");
                }
                out.println("</table><br><input type='submit' value='Update Leave Status'></form>");
                leaveRs.close();
                leavePst.close();


            } catch (Exception e) {
                e.printStackTrace();
                out.println("<p>Error: " + e.getMessage() + "</p>");
            }
        }

        out.println("</body></html>");
    }
}
