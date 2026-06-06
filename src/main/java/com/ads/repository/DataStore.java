package com.ads.repository;

import com.ads.domain.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DataStore {

    private static volatile DataStore instance;
    private final List<Patient> patients = new ArrayList<>();
    private final List<Dentist> dentists = new ArrayList<>();
    private final List<Surgery> surgeries = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private int nextPatientId;
    private int nextDentistId;
    private int nextSurgeryId;
    private int nextAppointmentId;
    private static boolean testMode = false;

    private DataStore() {
        if (!testMode) {
            seedData();
        }
    }

    public static DataStore getInstance() {
        if (instance == null) {
            synchronized (DataStore.class) {
                if (instance == null) {
                    instance = new DataStore();
                }
            }
        }
        return instance;
    }

    public static void enableTestMode() {
        testMode = true;
        instance = null;
    }

    public static void resetForTesting() {
        instance = null;
    }

    private void seedData() {
        // Patients from CSV data
        patients.add(new Patient(1, "John",   "Smith",    "N/A", "(641) 001-1234", "john.smith@ads.com",    LocalDate.of(1987,  1, 19)));
        patients.add(new Patient(2, "Anna",   "Jones",    "N/A", "(319) 716-1987", "anna.jones@ads.com",    LocalDate.of(2001,  7, 26)));
        patients.add(new Patient(3, "Carlos", "Jimenez",  "N/A", "(319) 098-7711", "carlos.jimenez@ads.com",LocalDate.of(1969, 11,  5)));
        patients.add(new Patient(4, "Albert", "Einstein", "N/A", "(641) 119-6142", "albert.einstein@ads.com",LocalDate.of(1955, 12, 28)));

        dentists.add(new Dentist(1, "Sarah",   "Thompson"));
        dentists.add(new Dentist(2, "Michael", "Chen"));
        dentists.add(new Dentist(3, "Emily",   "Rodriguez"));

        surgeries.add(new Surgery(1, "ADS Downtown", "100 Main St, New York, NY 10001",        "(212)555-0101"));
        surgeries.add(new Surgery(2, "ADS Midtown",  "250 Park Ave, New York, NY 10017",        "(212)555-0202"));
        surgeries.add(new Surgery(3, "ADS Westside", "500 West End Ave, New York, NY 10024",    "(212)555-0303"));

        // Appointments from CSV: id, date, time, patient, dentist assignment
        // 1, 2026-02-28, 10:05 AM, John Smith
        appointments.add(new Appointment(1, LocalDateTime.of(2026,  2, 28, 10,  5), 1, 1, 1, AppointmentStatus.BOOKED, BillingStatus.NONE));
        // 2, 2025-12-31, 1:45 PM, Anna Jones
        appointments.add(new Appointment(2, LocalDateTime.of(2025, 12, 31, 13, 45), 2, 2, 2, AppointmentStatus.BOOKED, BillingStatus.NONE));
        // 3, 2027-05-04, 2:00 PM, Carlos Jimenez
        appointments.add(new Appointment(3, LocalDateTime.of(2027,  5,  4, 14,  0), 3, 3, 3, AppointmentStatus.BOOKED, BillingStatus.NONE));
        // 4, 2026-09-16, 11:15 AM, Albert Einstein
        appointments.add(new Appointment(4, LocalDateTime.of(2026,  9, 16, 11, 15), 4, 1, 1, AppointmentStatus.BOOKED, BillingStatus.NONE));

        nextPatientId = 5;
        nextDentistId = 4;
        nextSurgeryId = 4;
        nextAppointmentId = 5;
    }

    public List<Patient> getPatients() { return patients; }
    public List<Dentist> getDentists() { return dentists; }
    public List<Surgery> getSurgeries() { return surgeries; }
    public List<Appointment> getAppointments() { return appointments; }

    public int nextPatientId() { return nextPatientId++; }
    public int nextDentistId() { return nextDentistId++; }
    public int nextSurgeryId() { return nextSurgeryId++; }
    public int nextAppointmentId() { return nextAppointmentId++; }
}
