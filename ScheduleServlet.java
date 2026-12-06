package edu.vvitu.bus.api;

import edu.vvitu.bus.config.DBConnection;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/api/schedules")
public class ScheduleServlet extends HttpServlet {

    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");

        String source = request.getParameter("source");
        String destination = request.getParameter("destination");

        String sql =
            "SELECT s.schedule_id, b.bus_number, b.bus_name, " +
            "r.source, r.destination, s.departure_time, " +
            "s.arrival_time, s.travel_date, s.status " +
            "FROM schedules s " +
            "JOIN buses b ON s.bus_id=b.bus_id " +
            "JOIN routes r ON s.route_id=r.route_id " +
            "WHERE (? IS NULL OR LOWER(r.source)=LOWER(?)) " +
            "AND (? IS NULL OR LOWER(r.destination)=LOWER(?))";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String src = (source == null || source.isBlank())
                    ? null : source.trim();

            String dest = (destination == null || destination.isBlank())
                    ? null : destination.trim();

            ps.setString(1, src);
            ps.setString(2, src);
            ps.setString(3, dest);
            ps.setString(4, dest);

            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {

                if (!first) json.append(",");
                first = false;

                json.append("{")
                    .append("\"busNumber\":\"").append(rs.getString("bus_number")).append("\",")
                    .append("\"busName\":\"").append(rs.getString("bus_name")).append("\",")
                    .append("\"source\":\"").append(rs.getString("source")).append("\",")
                    .append("\"destination\":\"").append(rs.getString("destination")).append("\",")
                    .append("\"departureTime\":\"").append(rs.getString("departure_time")).append("\",")
                    .append("\"arrivalTime\":\"").append(rs.getString("arrival_time")).append("\",")
                    .append("\"travelDate\":\"").append(rs.getString("travel_date")).append("\",")
                    .append("\"status\":\"").append(rs.getString("status")).append("\"")
                    .append("}");
            }

            json.append("]");
            response.getWriter().write(json.toString());

        } catch (SQLException e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\":\"Database connection failed\"}");
        }
    }
}