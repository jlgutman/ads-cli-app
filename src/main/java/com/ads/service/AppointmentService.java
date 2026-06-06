package com.ads.service;

import com.ads.domain.*;
import com.ads.dto.AppointmentDto;
import com.ads.repository.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.List;

public class AppointmentService {

    private final PatientRepository patientRepo;
    private final DentistRepository dentistRepo;
    private final SurgeryRepository surgeryRepo;
    private final AppointmentRepository appointmentRepo;
    private final EmailNotificationService emailService;

    public AppointmentService() {
        this(PatientRepository.getInstance(),
             DentistRepository.getInstance(),
             SurgeryRepository.getInstance(),
             AppointmentRepository.getInstance(),
             new EmailNotificationService());
    }

    public AppointmentService(PatientRepository patientRepo, DentistRepository dentistRepo,
                               SurgeryRepository surgeryRepo, AppointmentRepository appointmentRepo,
                               EmailNotificationService emailService) {
        this.patientRepo = patientRepo;
        this.dentistRepo = dentistRepo;
        this.surgeryRepo = surgeryRepo;
        this.appointmentRepo = appointmentRepo;
        this.emailService = emailService;
    }

    public Appointment bookAppointment(int patientId, int dentistId, int surgeryId, LocalDateTime dateTime) {
        return bookAppointment(patientId, dentistId, surgeryId, dateTime, LocalDate.now());
    }

    Appointment bookAppointment(int patientId, int dentistId, int surgeryId, LocalDateTime dateTime, LocalDate today) {
        Patient patient = patientRepo.findById(patientId)
                .orElseThrow(() -> new ServiceException("Patient not found"));
        Dentist dentist = dentistRepo.findById(dentistId)
                .orElseThrow(() -> new ServiceException("Dentist not found"));
        Surgery surgery = surgeryRepo.findById(surgeryId)
                .orElseThrow(() -> new ServiceException("Surgery not found"));

        if (patientRepo.isPatientBlocked(patientId, today)) {
            throw new ServiceException("Patient " + patient.getFirstName() + " " + patient.getLastName()
                    + " has an outstanding unpaid bill older than 12 months and cannot book a new appointment.");
        }

        if (appointmentRepo.isDentistCapReached(dentistId, dateTime)) {
            LocalDate weekStart = dateTime.toLocalDate()
                    .with(WeekFields.ISO.dayOfWeek(), 1);
            throw new ServiceException("Dr. " + dentist.getFirstName() + " " + dentist.getLastName()
                    + " has reached the maximum of 5 appointments for the week of " + weekStart);
        }

        int id = DataStore.getInstance().nextAppointmentId();
        Appointment appt = new Appointment(id, dateTime, patientId, dentistId, surgeryId,
                AppointmentStatus.BOOKED, BillingStatus.NONE);
        appointmentRepo.save(appt);

        AppointmentDto dto = buildDto(appt);
        emailService.sendBookingConfirmation(dto);

        return appt;
    }

    public Appointment cancelAppointment(int appointmentId) {
        Appointment appt = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new ServiceException("Appointment not found"));
        appt.setStatus(AppointmentStatus.CANCELLED);
        AppointmentDto dto = buildDto(appt);
        emailService.sendCancellationNotification(dto);
        return appt;
    }

    public Appointment requestReschedule(int appointmentId, LocalDateTime newDateTime) {
        Appointment appt = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new ServiceException("Appointment not found"));

        if (appt.getStatus() == AppointmentStatus.CANCELLED) {
            throw new ServiceException("Cannot reschedule a cancelled appointment.");
        }

        if (appointmentRepo.isDentistCapReached(appt.getDentistId(), newDateTime)) {
            Dentist dentist = dentistRepo.findById(appt.getDentistId())
                    .orElseThrow(() -> new ServiceException("Dentist not found"));
            LocalDate weekStart = newDateTime.toLocalDate()
                    .with(WeekFields.ISO.dayOfWeek(), 1);
            throw new ServiceException("Dr. " + dentist.getFirstName() + " " + dentist.getLastName()
                    + " has reached the maximum of 5 appointments for the week of " + weekStart);
        }

        appt.setDateTime(newDateTime);
        appt.setStatus(AppointmentStatus.CHANGE_REQUESTED);
        AppointmentDto dto = buildDto(appt);
        emailService.sendChangeNotification(dto);
        return appt;
    }

    public List<Appointment> getByDentist(int dentistId) {
        return appointmentRepo.findByDentist(dentistId);
    }

    public List<Appointment> getByPatient(int patientId) {
        return appointmentRepo.findByPatient(patientId);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepo.findAll();
    }

    public AppointmentDto buildDto(Appointment a) {
        Patient patient = patientRepo.findById(a.getPatientId())
                .orElseThrow(() -> new ServiceException("Patient not found for appointment " + a.getAppointmentId()));
        Dentist dentist = dentistRepo.findById(a.getDentistId())
                .orElseThrow(() -> new ServiceException("Dentist not found for appointment " + a.getAppointmentId()));
        Surgery surgery = surgeryRepo.findById(a.getSurgeryId())
                .orElseThrow(() -> new ServiceException("Surgery not found for appointment " + a.getAppointmentId()));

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
