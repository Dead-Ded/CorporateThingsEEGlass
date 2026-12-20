package ru.daniel.example.polyclinic.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ru.daniel.example.polyclinic.ejb.PolyclinicService;

import java.io.IOException;

@WebServlet(name = "DoctorServlet", urlPatterns = "/doctors")
public class DoctorServlet extends HttpServlet {

    @EJB
    private PolyclinicService service;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("doctors", service.allDoctors());
        request.getRequestDispatcher("/WEB-INF/jsp/doctors.jsp")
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
                String specialty = request.getParameter("specialty");

                if (fullName != null && !fullName.isBlank()) {
                    service.addDoctor(fullName, specialty);
                }

                break;
            }

            case "update": {
                Long id = parseLong(request.getParameter("id"));

                if (id != null) {
                    String fullName = request.getParameter("fullName");
                    String specialty = request.getParameter("specialty");

                    service.updateDoctor(id, fullName, specialty);
                }

                break;
            }

            case "delete": {
                Long id = parseLong(request.getParameter("id"));

                if (id != null) {
                    service.deleteDoctor(id);
                }

                break;
            }

            default:
                break;
        }

        response.sendRedirect(request.getContextPath() + "/doctors");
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
}