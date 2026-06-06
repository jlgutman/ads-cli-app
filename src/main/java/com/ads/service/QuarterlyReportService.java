package com.ads.service;

import com.ads.domain.AppointmentStatus;
import com.ads.dto.AppointmentDto;
import com.ads.repository.*;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.stream.Collectors;

public class QuarterlyReportService {

    private final AppointmentRepository appointmentRepo;
    private final PatientRepository patientRepo;
    private final DentistRepository dentistRepo;
    private final SurgeryRepository surgeryRepo;

    public QuarterlyReportService() {
        this(AppointmentRepository.getInstance(),
             PatientRepository.getInstance(),
             DentistRepository.getInstance(),
             SurgeryRepository.getInstance());
    }

    public QuarterlyReportService(AppointmentRepository appointmentRepo, PatientRepository patientRepo,
                                   DentistRepository dentistRepo, SurgeryRepository surgeryRepo) {
        this.appointmentRepo = appointmentRepo;
        this.patientRepo = patientRepo;
        this.dentistRepo = dentistRepo;
        this.surgeryRepo = surgeryRepo;
    }

    public LocalDate[] getNextQuarterRange(LocalDate today) {
        Month month = today.getMonth();
        int year = today.getYear();

        LocalDate start;
        LocalDate end;

        if (month.getValue() <= 3) {
            start = LocalDate.of(year, 4, 1);
            end = LocalDate.of(year, 6, 30);
        } else if (month.getValue() <= 6) {
            start = LocalDate.of(year, 7, 1);
            end = LocalDate.of(year, 9, 30);
        } else if (month.getValue() <= 9) {
            start = LocalDate.of(year, 10, 1);
            end = LocalDate.of(year, 12, 31);
        } else {
            start = LocalDate.of(year + 1, 1, 1);
            end = LocalDate.of(year + 1, 3, 31);
        }

        return new LocalDate[]{start, end};
    }

    public String getNextQuarterLabel(LocalDate today) {
        Month month = today.getMonth();
        int year = today.getYear();

        if (month.getValue() <= 3) {
            return "Q2 " + year;
        } else if (month.getValue() <= 6) {
            return "Q3 " + year;
        } else if (month.getValue() <= 9) {
            return "Q4 " + year;
        } else {
            return "Q1 " + (year + 1);
        }
    }

    public List<AppointmentDto> getQuarterlyUpcomingAppointments(LocalDate today) {
        LocalDate[] range = getNextQuarterRange(today);
        List<AppointmentDto> result = appointmentRepo.findByDateRange(range[0], range[1]).stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .map(a -> buildDto(a))
                .collect(Collectors.toList());
        return result;
    }

    public List<AppointmentDto> getQuarterlyUpcomingAppointments() {
        return getQuarterlyUpcomingAppointments(LocalDate.now());
    }

    private AppointmentDto buildDto(com.ads.domain.Appointment a) {
        com.ads.domain.Patient patient = patientRepo.findById(a.getPatientId())
                .orElseThrow(() -> new ServiceException("Patient not found"));
        com.ads.domain.Dentist dentist = dentistRepo.findById(a.getDentistId())
                .orElseThrow(() -> new ServiceException("Dentist not found"));
        com.ads.domain.Surgery surgery = surgeryRepo.findById(a.getSurgeryId())
                .orElseThrow(() -> new ServiceException("Surgery not found"));

        return new AppointmentDto(
                a.getAppointmentId(),
                a.getDateTime(),
                patient.getFirstName() + " " + patient.getLastName(),
                patient.getEmail(),
                dentist.getFullName(),
                surgery.getName(),
                surgery.getAddress(),
                surgery.getPhoneNumber(),
                a.getStatus(),
                a.getBillingStatus()
        );
    }
}
