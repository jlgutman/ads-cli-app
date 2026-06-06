package com.ads.cli;

import com.ads.domain.*;
import com.ads.dto.AppointmentDto;
import com.ads.repository.*;
import com.ads.service.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class CliApp {

    private final Scanner scanner = new Scanner(System.in);
    private final PatientRepository patientRepo = PatientRepository.getInstance();
    private final DentistRepository dentistRepo = DentistRepository.getInstance();
    private final SurgeryRepository surgeryRepo = SurgeryRepository.getInstance();
    private final AppointmentRepository appointmentRepo = AppointmentRepository.getInstance();
    private final AppointmentService appointmentService = new AppointmentService();
    private final QuarterlyReportService quarterlyService = new QuarterlyReportService();
    private final JsonDisplayService jsonDisplayService = new JsonDisplayService();

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void run() {
        System.out.println("============================================================");
        System.out.println("   Adventist Dental Surgeries (ADS) Management System");
        System.out.println("============================================================");
        System.out.println();
        jsonDisplayService.displayAllAppointments();
        System.out.println();
        jsonDisplayService.displayQuarterlyAppointments(LocalDate.now());
        System.out.println();

        while (true) {
            System.out.println("=== Main Menu ===");
            System.out.println("Select your role:");
            System.out.println("  1. Office Clerk");
            System.out.println("  2. Dentist");
            System.out.println("  3. Patient");
            System.out.println("  4. Director");
            System.out.println("  0. Exit");
            System.out.print("> ");

            int choice = readInt();
            switch (choice) {
                case 1 -> handleOfficeClerk();
                case 2 -> handleDentist();
                case 3 -> handlePatient();
                case 4 -> handleDirector();
                case 0 -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
            System.out.println();
        }
    }

    private void handleOfficeClerk() {
        while (true) {
            System.out.println();
            System.out.println("=== Office Clerk Menu ===");
            System.out.println("1. Book Appointment");
            System.out.println("2. View All Appointments");
            System.out.println("3. Cancel Appointment");
            System.out.println("0. Back");
            System.out.print("> ");

            int choice = readInt();
            switch (choice) {
                case 1 -> clerkBookAppointment();
                case 2 -> viewAllAppointments();
                case 3 -> clerkCancelAppointment();
                case 0 -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void clerkBookAppointment() {
        System.out.println();
        System.out.println("--- Book Appointment ---");
        System.out.println("Patients:");
        LocalDate today = LocalDate.now();
        for (Patient p : patientRepo.findAll()) {
            String blocked = patientRepo.isPatientBlocked(p.getPatientId(), today) ? " [BLOCKED]" : "";
            System.out.println("  " + p + blocked);
        }
        System.out.print("Enter Patient ID (or 0 to cancel): ");
        int patientId = readInt();
        if (patientId == 0) return;

        if (patientRepo.findById(patientId).isEmpty()) {
            System.out.println("Patient not found.");
            return;
        }

        if (patientRepo.isPatientBlocked(patientId, today)) {
            System.out.println("Error: This patient has an outstanding unpaid bill older than 12 months and cannot book a new appointment.");
            return;
        }

        System.out.println("Dentists:");
        for (Dentist d : dentistRepo.findAll()) {
            System.out.println("  " + d);
        }
        System.out.print("Enter Dentist ID: ");
        int dentistId = readInt();
        if (dentistRepo.findById(dentistId).isEmpty()) {
            System.out.println("Dentist not found.");
            return;
        }

        System.out.print("Enter date and time (yyyy-MM-dd HH:mm): ");
        LocalDateTime dateTime = readDateTime();
        if (dateTime == null) {
            System.out.println("Booking cancelled.");
            return;
        }

        long weekCount = appointmentRepo.countByDentistInWeek(dentistId, dateTime);
        Dentist dentist = dentistRepo.findById(dentistId).get();
        System.out.println(dentist.getFullName() + " has " + weekCount + "/5 appointments this week.");

        System.out.println("Surgeries:");
        for (Surgery s : surgeryRepo.findAll()) {
            System.out.println("  " + s);
        }
        System.out.print("Enter Surgery ID: ");
        int surgeryId = readInt();
        if (surgeryRepo.findById(surgeryId).isEmpty()) {
            System.out.println("Surgery not found.");
            return;
        }

        try {
            Appointment appt = appointmentService.bookAppointment(patientId, dentistId, surgeryId, dateTime);
            System.out.println("✓ Appointment booked successfully! (Appointment ID: " + appt.getAppointmentId() + ")");
        } catch (ServiceException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewAllAppointments() {
        System.out.println();
        System.out.println("--- All Appointments ---");
        List<Appointment> appointments = appointmentRepo.findAll();
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        printAppointmentTableHeader();
        for (Appointment a : appointments) {
            AppointmentDto dto = appointmentService.buildDto(a);
            printAppointmentRow(dto);
        }
    }

    private void clerkCancelAppointment() {
        System.out.println();
        System.out.println("--- Cancel Appointment ---");
        List<Appointment> booked = appointmentRepo.findAll().stream()
                .filter(a -> a.getStatus() == AppointmentStatus.BOOKED)
                .toList();
        if (booked.isEmpty()) {
            System.out.println("No booked appointments to cancel.");
            return;
        }
        printAppointmentTableHeader();
        for (Appointment a : booked) {
            AppointmentDto dto = appointmentService.buildDto(a);
            printAppointmentRow(dto);
        }
        System.out.print("Enter Appointment ID to cancel (or 0 to back): ");
        int id = readInt();
        if (id == 0) return;
        try {
            appointmentService.cancelAppointment(id);
            System.out.println("Appointment " + id + " has been cancelled.");
        } catch (ServiceException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleDentist() {
        System.out.println();
        System.out.println("=== Dentist Login ===");
        System.out.println("Available Dentists:");
        for (Dentist d : dentistRepo.findAll()) {
            System.out.println("  " + d);
        }
        System.out.print("Enter your Dentist ID (or 0 to back): ");
        int dentistId = readInt();
        if (dentistId == 0) return;

        Dentist dentist = dentistRepo.findById(dentistId).orElse(null);
        if (dentist == null) {
            System.out.println("Dentist not found.");
            return;
        }

        while (true) {
            System.out.println();
            System.out.println("=== Welcome, " + dentist.getFullName() + " ===");
            System.out.println("1. View My Appointments");
            System.out.println("0. Back");
            System.out.print("> ");

            int choice = readInt();
            switch (choice) {
                case 1 -> viewDentistAppointments(dentistId);
                case 0 -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void viewDentistAppointments(int dentistId) {
        System.out.println();
        System.out.println("--- My Appointments ---");
        List<Appointment> appointments = appointmentService.getByDentist(dentistId);
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        for (Appointment a : appointments) {
            AppointmentDto dto = appointmentService.buildDto(a);
            Patient patient = patientRepo.findById(a.getPatientId()).orElse(null);
            Surgery surgery = surgeryRepo.findById(a.getSurgeryId()).orElse(null);
            System.out.println("--------------------");
            System.out.println("Appointment ID  : " + a.getAppointmentId());
            System.out.println("Date & Time     : " + a.getDateTime().format(DT_FMT));
            System.out.println("Status          : " + a.getStatus());
            if (patient != null) {
                System.out.println("Patient         : " + patient.getFirstName() + " " + patient.getLastName());
                System.out.println("  Phone         : " + patient.getPhoneNumber());
                System.out.println("  Email         : " + patient.getEmail());
                System.out.println("  DOB           : " + patient.getDateOfBirth());
            }
            if (surgery != null) {
                System.out.println("Surgery         : " + surgery.getName());
                System.out.println("  Address       : " + surgery.getAddress());
                System.out.println("  Phone         : " + surgery.getPhoneNumber());
            }
        }
        System.out.println("--------------------");
    }

    private void handlePatient() {
        System.out.println();
        System.out.println("=== Patient Login ===");
        System.out.println("Available Patients:");
        for (Patient p : patientRepo.findAll()) {
            System.out.println("  " + p);
        }
        System.out.print("Enter your Patient ID (or 0 to back): ");
        int patientId = readInt();
        if (patientId == 0) return;

        Patient patient = patientRepo.findById(patientId).orElse(null);
        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        while (true) {
            System.out.println();
            System.out.println("=== Welcome, " + patient.getFirstName() + " " + patient.getLastName() + " ===");
            System.out.println("1. View My Appointments");
            System.out.println("2. Cancel an Appointment");
            System.out.println("3. Request Appointment Reschedule");
            System.out.println("0. Back");
            System.out.print("> ");

            int choice = readInt();
            switch (choice) {
                case 1 -> viewPatientAppointments(patientId);
                case 2 -> patientCancelAppointment(patientId);
                case 3 -> patientRequestReschedule(patientId);
                case 0 -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void viewPatientAppointments(int patientId) {
        System.out.println();
        System.out.println("--- My Appointments ---");
        List<Appointment> appointments = appointmentService.getByPatient(patientId);
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        for (Appointment a : appointments) {
            AppointmentDto dto = appointmentService.buildDto(a);
            System.out.println("--------------------");
            System.out.println("Appointment ID  : " + a.getAppointmentId());
            System.out.println("Date & Time     : " + a.getDateTime().format(DT_FMT));
            System.out.println("Status          : " + a.getStatus());
            System.out.println("Dentist         : " + dto.getDentistName());
            System.out.println("Surgery         : " + dto.getSurgeryName());
            System.out.println("  Address       : " + dto.getSurgeryAddress());
            System.out.println("  Phone         : " + dto.getSurgeryPhone());
        }
        System.out.println("--------------------");
    }

    private void patientCancelAppointment(int patientId) {
        System.out.println();
        System.out.println("--- Cancel an Appointment ---");
        List<Appointment> booked = appointmentService.getByPatient(patientId).stream()
                .filter(a -> a.getStatus() == AppointmentStatus.BOOKED)
                .toList();
        if (booked.isEmpty()) {
            System.out.println("No booked appointments to cancel.");
            return;
        }
        printAppointmentTableHeader();
        for (Appointment a : booked) {
            AppointmentDto dto = appointmentService.buildDto(a);
            printAppointmentRow(dto);
        }
        System.out.print("Enter Appointment ID to cancel (or 0 to back): ");
        int id = readInt();
        if (id == 0) return;
        try {
            appointmentService.cancelAppointment(id);
            System.out.println("Appointment " + id + " has been cancelled.");
        } catch (ServiceException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void patientRequestReschedule(int patientId) {
        System.out.println();
        System.out.println("--- Request Appointment Reschedule ---");
        List<Appointment> booked = appointmentService.getByPatient(patientId).stream()
                .filter(a -> a.getStatus() == AppointmentStatus.BOOKED)
                .toList();
        if (booked.isEmpty()) {
            System.out.println("No booked appointments to reschedule.");
            return;
        }
        printAppointmentTableHeader();
        for (Appointment a : booked) {
            AppointmentDto dto = appointmentService.buildDto(a);
            printAppointmentRow(dto);
        }
        System.out.print("Enter Appointment ID to reschedule (or 0 to back): ");
        int id = readInt();
        if (id == 0) return;

        System.out.print("Enter new date and time (yyyy-MM-dd HH:mm): ");
        LocalDateTime newDateTime = readDateTime();
        if (newDateTime == null) {
            System.out.println("Reschedule cancelled.");
            return;
        }

        try {
            appointmentService.requestReschedule(id, newDateTime);
            System.out.println("Reschedule request submitted for appointment " + id + ".");
        } catch (ServiceException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleDirector() {
        while (true) {
            System.out.println();
            System.out.println("=== Director Menu ===");
            System.out.println("1. View Quarterly Upcoming Appointments (JSON)");
            System.out.println("2. View All Surgeries");
            System.out.println("3. View All Appointments (JSON)");
            System.out.println("0. Back");
            System.out.print("> ");

            int choice = readInt();
            switch (choice) {
                case 1 -> { System.out.println(); jsonDisplayService.displayQuarterlyAppointments(LocalDate.now()); }
                case 2 -> viewAllSurgeries();
                case 3 -> { System.out.println(); jsonDisplayService.displayAllAppointments(); }
                case 0 -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void viewAllSurgeries() {
        System.out.println();
        System.out.println("--- All Surgeries ---");
        System.out.printf("%-4s %-20s %-40s %-15s%n", "ID", "Name", "Address", "Phone");
        System.out.println("---  -------------------  ---------------------------------------  --------------");
        for (Surgery s : surgeryRepo.findAll()) {
            System.out.printf("%-4d %-20s %-40s %-15s%n",
                    s.getSurgeryId(), s.getName(), s.getAddress(), s.getPhoneNumber());
        }
    }

    private void printAppointmentTableHeader() {
        System.out.printf("%-4s %-21s %-21s %-21s %-21s %s%n",
                "ID", "Date/Time", "Patient", "Dentist", "Surgery", "Status");
        System.out.println("---  -------------------   -------------------  -------------------  -------------------  -------");
    }

    private void printAppointmentRow(AppointmentDto dto) {
        String dateStr = dto.getDateTime().format(DT_FMT);
        System.out.printf("%-4d %-21s %-21s %-21s %-21s %s%n",
                dto.getAppointmentId(),
                dateStr,
                dto.getPatientName(),
                dto.getDentistName(),
                dto.getSurgeryName(),
                dto.getStatus());
    }

    private int readInt() {
        try {
            String line = scanner.nextLine().trim();
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private LocalDateTime readDateTime() {
        while (true) {
            try {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) return null;
                return LocalDateTime.parse(line, DT_FMT);
            } catch (DateTimeParseException e) {
                System.out.print("Invalid format. Please use yyyy-MM-dd HH:mm (or press Enter to cancel): ");
            }
        }
    }
}
