package com.ads.repository;

import com.ads.domain.Appointment;
import com.ads.domain.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AppointmentRepository {

    private static final AppointmentRepository INSTANCE = new AppointmentRepository();

    private AppointmentRepository() {}

    public static AppointmentRepository getInstance() {
        return INSTANCE;
    }

    public List<Appointment> findAll() {
        return Collections.unmodifiableList(DataStore.getInstance().getAppointments());
    }

    public Optional<Appointment> findById(int id) {
        return DataStore.getInstance().getAppointments().stream()
                .filter(a -> a.getAppointmentId() == id)
                .findFirst();
    }

    public List<Appointment> findByPatient(int patientId) {
        return DataStore.getInstance().getAppointments().stream()
                .filter(a -> a.getPatientId() == patientId)
                .collect(Collectors.toList());
    }

    public List<Appointment> findByDentist(int dentistId) {
        return DataStore.getInstance().getAppointments().stream()
                .filter(a -> a.getDentistId() == dentistId)
                .collect(Collectors.toList());
    }

    public List<Appointment> findByDateRange(LocalDate start, LocalDate end) {
        return DataStore.getInstance().getAppointments().stream()
                .filter(a -> {
                    LocalDate d = a.getDateTime().toLocalDate();
                    return !d.isBefore(start) && !d.isAfter(end);
                })
                .collect(Collectors.toList());
    }

    public Appointment save(Appointment a) {
        DataStore.getInstance().getAppointments().add(a);
        return a;
    }

    public boolean isDentistCapReached(int dentistId, LocalDateTime dateTime) {
        return countByDentistInWeek(dentistId, dateTime) >= 5;
    }

    public long countByDentistInWeek(int dentistId, LocalDateTime dateTime) {
        WeekFields weekFields = WeekFields.ISO;
        int targetWeek = dateTime.get(weekFields.weekOfWeekBasedYear());
        int targetYear = dateTime.get(weekFields.weekBasedYear());

        return DataStore.getInstance().getAppointments().stream()
                .filter(a -> a.getDentistId() == dentistId
                        && a.getStatus() != AppointmentStatus.CANCELLED
                        && a.getDateTime().get(weekFields.weekOfWeekBasedYear()) == targetWeek
                        && a.getDateTime().get(weekFields.weekBasedYear()) == targetYear)
                .count();
    }
}
