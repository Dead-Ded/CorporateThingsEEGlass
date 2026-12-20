package ru.daniel.example.polyclinic.ejb;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import ru.daniel.example.polyclinic.model.Doctor;
import ru.daniel.example.polyclinic.model.Patient;
import ru.daniel.example.polyclinic.model.Room;

import java.time.LocalDate;
import java.util.List;

@Stateless
public class PolyclinicService {

    @PersistenceContext(unitName = "polyclinicPU")
    private EntityManager em;

    // ------------------------------------------------------------
    // Doctors
    // ------------------------------------------------------------

    public List<Doctor> allDoctors() {
        return em.createQuery("SELECT d FROM Doctor d ORDER BY d.fullName", Doctor.class)
                .getResultList();
    }

    public void addDoctor(String fullName, String specialty) {
        Doctor doctor = new Doctor();
        doctor.setFullName(fullName);
        doctor.setSpecialty(specialty);
        em.persist(doctor);
    }

    public void updateDoctor(Long id, String fullName, String specialty) {
        Doctor doctor = em.find(Doctor.class, id);

        if (doctor == null) {
            return;
        }

        doctor.setFullName(fullName);
        doctor.setSpecialty(specialty);
    }

    public void deleteDoctor(Long id) {
        Doctor doctor = em.find(Doctor.class, id);

        if (doctor == null) {
            return;
        }

        em.remove(doctor);
    }

    // ------------------------------------------------------------
    // Rooms
    // ------------------------------------------------------------

    public List<Room> allRooms() {
        return em.createQuery("SELECT r FROM Room r ORDER BY r.roomNumber", Room.class)
                .getResultList();
    }

    public void addRoom(String roomNumber, Integer floor, Integer capacity) {
        Room room = new Room();
        room.setRoomNumber(roomNumber);
        room.setFloor(floor);
        room.setCapacity(capacity);
        em.persist(room);
    }

    public void updateRoom(Long id, String roomNumber, Integer floor, Integer capacity) {
        Room room = em.find(Room.class, id);

        if (room == null) {
            return;
        }

        room.setRoomNumber(roomNumber);
        room.setFloor(floor);
        room.setCapacity(capacity);
    }

    public void deleteRoom(Long id) {
        Room room = em.find(Room.class, id);

        if (room == null) {
            return;
        }

        em.remove(room);
    }

    // ------------------------------------------------------------
    // Patients
    // ------------------------------------------------------------

    public List<Patient> allPatients() {
        return em.createQuery("SELECT p FROM Patient p ORDER BY p.fullName", Patient.class)
                .getResultList();
    }

    public void addPatient(String fullName,
                           LocalDate birthDate,
                           Long doctorId,
                           Long roomId) {

        Patient patient = new Patient();
        patient.setFullName(fullName);
        patient.setBirthDate(birthDate);

        if (doctorId != null) {
            patient.setDoctor(em.find(Doctor.class, doctorId));
        }

        if (roomId != null) {
            patient.setRoom(em.find(Room.class, roomId));
        }

        em.persist(patient);
    }

    public void updatePatient(Long id,
                              String fullName,
                              LocalDate birthDate,
                              Long doctorId,
                              Long roomId) {

        Patient patient = em.find(Patient.class, id);

        if (patient == null) {
            return;
        }

        patient.setFullName(fullName);
        patient.setBirthDate(birthDate);

        if (doctorId != null) {
            patient.setDoctor(em.find(Doctor.class, doctorId));
        } else {
            patient.setDoctor(null);
        }

        if (roomId != null) {
            patient.setRoom(em.find(Room.class, roomId));
        } else {
            patient.setRoom(null);
        }
    }

    public void deletePatient(Long id) {
        Patient patient = em.find(Patient.class, id);

        if (patient == null) {
            return;
        }

        em.remove(patient);
    }
}