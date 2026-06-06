package com.ads.service;

import com.ads.domain.Appointment;
import com.ads.domain.AppointmentStatus;
import com.ads.domain.Dentist;
import com.ads.domain.Patient;
import com.ads.dto.AppointmentJsonDto;
import com.ads.repository.AppointmentRepository;
import com.ads.repository.DentistRepository;
import com.ads.repository.PatientRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class JsonDisplayService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private final ObjectMapper mapper;
    private final AppointmentRepository appointmentRepo;
    private final PatientRepository patientRepo;
    private final DentistRepository dentistRepo;
    private final QuarterlyReportService quarterlyService;

    public JsonDisplayService() {
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.appointmentRepo  = AppointmentRepository.getInstance();
        this.patientRepo      = PatientRepository.getInstance();
        this.dentistRepo      = DentistRepository.getInstance();
        this.quarterlyService = new QuarterlyReportService();
    }

    public void displayAllAppointments() {
        System.out.println("=== All Appointments (sorted by Date/Time descending) ===");
        List<AppointmentJsonDto> dtos = appointmentRepo.findAll().stream()
                .sorted(Comparator.comparing(Appointment::getDateTime).reversed())
                .map(this::toJsonDto)
                .collect(Collectors.toList());
        printJson(dtos);
    }

    public void displayQuarterlyAppointments(LocalDate today) {
        LocalDate[] range = quarterlyService.getNextQuarterRange(today);
        String label = quarterlyService.getNextQuarterLabel(today);
        System.out.println("=== Quarterly Upcoming Appointments ===");
        System.out.println("Next Quarter: " + label
                + " (" + range[0].format(DATE_FMT) + " to " + range[1].format(DATE_FMT) + ")");

        List<AppointmentJsonDto> dtos = appointmentRepo.findByDateRange(range[0], range[1]).stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .sorted(Comparator.comparing(Appointment::getDateTime))
                .map(this::toJsonDto)
                .collect(Collectors.toList());
        printJson(dtos);
    }

    private AppointmentJsonDto toJsonDto(Appointment a) {
        Patient patient = patientRepo.findById(a.getPatientId())
                .orElseThrow(() -> new ServiceException("Patient not found for appointment " + a.getAppointmentId()));
        Dentist dentist = dentistRepo.findById(a.getDentistId())
                .orElseThrow(() -> new ServiceException("Dentist not found for appointment " + a.getAppointmentId()));

        int age = Period.between(patient.getDateOfBirth(), LocalDate.now()).getYears();

        AppointmentJsonDto.PatientInfo patientInfo = new AppointmentJsonDto.PatientInfo(
                patient.getFirstName(),
                patient.getLastName(),
                patient.getPhoneNumber(),
                patient.getDateOfBirth().format(DATE_FMT),
                age
        );

        AppointmentJsonDto.DentistInfo dentistInfo = new AppointmentJsonDto.DentistInfo(
                dentist.getDentistId(),
                dentist.getFullName()
        );

        return new AppointmentJsonDto(
                a.getAppointmentId(),
                a.getDateTime().toLocalDate().format(DATE_FMT),
                a.getDateTime().format(TIME_FMT),
                patientInfo,
                dentistInfo
        );
    }

    private void printJson(Object value) {
        try {
            System.out.println(mapper.writeValueAsString(value));
        } catch (Exception e) {
            System.err.println("JSON serialization error: " + e.getMessage());
        }
    }
}
