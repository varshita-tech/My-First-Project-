package edu.vvitu.bus.api;

import edu.vvitu.bus.config.DBConnection;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/api/buses")
public class BusServlet extends HttpServlet {

    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");

        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        String sql = "SELECT * FROM buses";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                if (!first) json.append(",");
                first = false;

                json.append("{")
                    .append("\"busId\":").append(rs.getInt("bus_id")).append(",")
                    .append("\"busNumber\":\"").append(rs.getString("bus_number")).append("\",")
                    .append("\"busName\":\"").append(rs.getString("bus_name")).append("\",")
                    .append("\"capacity\":").append(rs.getInt("capacity"))
                    .append("}");
            }

            json.append("]");
            response.getWriter().write(json.toString());

        } catch (SQLException e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\":\"Database error\"}");
        }
    }
}