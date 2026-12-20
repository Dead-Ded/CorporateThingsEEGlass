package ru.daniel.example.polyclinic.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ru.daniel.example.polyclinic.ejb.PolyclinicService;

import java.io.IOException;

@WebServlet(name = "RoomServlet", urlPatterns = "/rooms")
public class RoomServlet extends HttpServlet {

    @EJB
    private PolyclinicService service;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("rooms", service.allRooms());
        request.getRequestDispatcher("/WEB-INF/jsp/rooms.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if (action == null) {
            action = "";
        }

        switch (action) {
            case "add": {
                String roomNumber = request.getParameter("roomNumber");
                Integer floor = parseInteger(request.getParameter("floor"));
                Integer capacity = parseInteger(request.getParameter("capacity"));

                if (roomNumber != null && !roomNumber.isBlank()) {
                    service.addRoom(roomNumber, floor, capacity);
                }

                break;
            }

            case "update": {
                Long id = parseLong(request.getParameter("id"));

                if (id != null) {
                    String roomNumber = request.getParameter("roomNumber");
                    Integer floor = parseInteger(request.getParameter("floor"));
                    Integer capacity = parseInteger(request.getParameter("capacity"));

                    service.updateRoom(id, roomNumber, floor, capacity);
                }

                break;
            }

            case "delete": {
                Long id = parseLong(request.getParameter("id"));

                if (id != null) {
                    service.deleteRoom(id);
                }

                break;
            }

            default:
                break;
        }

        response.sendRedirect(request.getContextPath() + "/rooms");
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}