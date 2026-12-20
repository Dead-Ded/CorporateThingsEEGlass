package ru.daniel.example.polyclinic.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ru.daniel.example.polyclinic.ejb.PolyclinicService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet(name = "PatientServlet", urlPatterns = "/patients")
public class PatientServlet extends HttpServlet {

    @EJB
    private PolyclinicService service;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("patients", service.allPatients());
        request.setAttribute("doctors", service.allDoctors());
        request.setAttribute("rooms", service.allRooms());

        request.getRequestDispatcher("/WEB-INF/jsp/patients.jsp")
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
                String fullName = request.getParameter("fullName");
                LocalDate birthDate = parseDate(request.getParameter("birthDate"));
                Long doctorId = parseLong(request.getParameter("doctorId"));
                Long roomId = parseLong(request.getParameter("roomId"));

                if (fullName != null && !fullName.isBlank()) {
                    service.addPatient(fullName, birthDate, doctorId, roomId);
                }

                break;
            }

            case "update": {
                Long id = parseLong(request.getParameter("id"));

                if (id != null) {
                    String fullName = request.getParameter("fullName");
                    LocalDate birthDate = parseDate(request.getParameter("birthDate"));
                    Long doctorId = parseLong(request.getParameter("doctorId"));
                    Long roomId = parseLong(request.getParameter("roomId"));

                    service.updatePatient(id, fullName, birthDate, doctorId, roomId);
                }

                break;
            }

            case "delete": {
                Long id = parseLong(request.getParameter("id"));

                if (id != null) {
                    service.deletePatient(id);
                }

                break;
            }

            default:
                break;
        }

        response.sendRedirect(request.getContextPath() + "/patients");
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

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}