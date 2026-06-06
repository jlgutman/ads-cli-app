package com.ads.repository;

import com.ads.domain.AppointmentStatus;
import com.ads.domain.BillingStatus;
import com.ads.domain.Patient;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class PatientRepository {

    private static final PatientRepository INSTANCE = new PatientRepository();

    private PatientRepository() {}

    public static PatientRepository getInstance() {
        return INSTANCE;
    }

    public List<Patient> findAll() {
        return Collections.unmodifiableList(DataStore.getInstance().getPatients());
    }

    public Optional<Patient> findById(int id) {
        return DataStore.getInstance().getPatients().stream()
                .filter(p -> p.getPatientId() == id)
                .findFirst();
    }

    public Patient save(Patient p) {
        DataStore.getInstance().getPatients().add(p);
        return p;
    }

    public boolean isPatientBlocked(int patientId, LocalDate today) {
        LocalDate cutoff = today.minusMonths(12);
        return DataStore.getInstance().getAppointments().stream()
                .anyMatch(a -> a.getPatientId() == patientId
                        && a.getStatus() == AppointmentStatus.COMPLETED
                        && a.getBillingStatus() == BillingStatus.UNPAID
                        && a.getDateTime().toLocalDate().isBefore(cutoff));
    }
}
