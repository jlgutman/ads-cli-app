package com.ads.service;

import com.ads.domain.*;
import com.ads.repository.*;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentServiceTest {

    private AppointmentService service;
    private final LocalDate TODAY = LocalDate.of(2026, 6, 6);

    @BeforeAll
    static void setUpAll() {
        DataStore.enableTestMode();
    }

    @BeforeEach
    void setUp() {
        DataStore.resetForTesting();
        service = new AppointmentService();
    }

    private Patient addPatient(String first, String last) {
        int id = DataStore.getInstance().nextPatientId();
        Patient p = new Patient(id, first, last, "123 Test St", "(555)000-0000",
                first.toLowerCase() + "@test.com", LocalDate.of(1990, 1, 1));
        DataStore.getInstance().getPatients().add(p);
        return p;
    }

    private Dentist addDentist(String first, String last) {
        int id = DataStore.getInstance().nextDentistId();
        Dentist d = new Dentist(id, first, last);
        DataStore.getInstance().getDentists().add(d);
        return d;
    }

    private Surgery addSurgery(String name) {
        int id = DataStore.getInstance().nextSurgeryId();
        Surgery s = new Surgery(id, name, "100 Test Ave", "(555)111-0000");
        DataStore.getInstance().getSurgeries().add(s);
        return s;
    }

    private Appointment addAppointment(int patientId, int dentistId, int surgeryId,
                                        LocalDateTime dt, AppointmentStatus status, BillingStatus billing) {
        int id = DataStore.getInstance().nextAppointmentId();
        Appointment a = new Appointment(id, dt, patientId, dentistId, surgeryId, status, billing);
        DataStore.getInstance().getAppointments().add(a);
        return a;
    }

    @Test
    void bookAppointment_success() {
        Patient patient = addPatient("John", "Doe");
        Dentist dentist = addDentist("Jane", "Smith");
        Surgery surgery = addSurgery("Test Surgery");

        LocalDateTime bookingTime = LocalDateTime.of(2026, 7, 1, 10, 0);
        Appointment result = service.bookAppointment(patient.getPatientId(), dentist.getDentistId(),
                surgery.getSurgeryId(), bookingTime, TODAY);

        assertNotNull(result);
        assertEquals(AppointmentStatus.BOOKED, result.getStatus());
        assertEquals(patient.getPatientId(), result.getPatientId());
        assertEquals(dentist.getDentistId(), result.getDentistId());

        List<Appointment> saved = AppointmentRepository.getInstance().findByPatient(patient.getPatientId());
        assertEquals(1, saved.size());
        assertEquals(result.getAppointmentId(), saved.get(0).getAppointmentId());
    }

    @Test
    void bookAppointment_blockedByUnpaidBill() {
        Patient patient = addPatient("Blocked", "User");
        Dentist dentist = addDentist("Good", "Dentist");
        Surgery surgery = addSurgery("Good Surgery");

        LocalDateTime oldAppt = LocalDateTime.of(2024, 1, 1, 10, 0);
        addAppointment(patient.getPatientId(), dentist.getDentistId(), surgery.getSurgeryId(),
                oldAppt, AppointmentStatus.COMPLETED, BillingStatus.UNPAID);

        LocalDateTime newBooking = LocalDateTime.of(2026, 8, 1, 10, 0);
        ServiceException ex = assertThrows(ServiceException.class, () ->
                service.bookAppointment(patient.getPatientId(), dentist.getDentistId(),
                        surgery.getSurgeryId(), newBooking, TODAY));

        assertTrue(ex.getMessage().contains("unpaid bill"));
    }

    @Test
    void bookAppointment_blockedByDentistCap() {
        Patient patient = addPatient("Cap", "Test");
        Dentist dentist = addDentist("Busy", "Dentist");
        Surgery surgery = addSurgery("Some Surgery");

        LocalDateTime weekTime = LocalDateTime.of(2026, 6, 8, 9, 0);
        for (int i = 0; i < 5; i++) {
            addAppointment(patient.getPatientId(), dentist.getDentistId(), surgery.getSurgeryId(),
                    weekTime.plusHours(i), AppointmentStatus.BOOKED, BillingStatus.NONE);
        }

        LocalDateTime booking = LocalDateTime.of(2026, 6, 9, 14, 0);
        ServiceException ex = assertThrows(ServiceException.class, () ->
                service.bookAppointment(patient.getPatientId(), dentist.getDentistId(),
                        surgery.getSurgeryId(), booking, TODAY));

        assertTrue(ex.getMessage().contains("maximum of 5"));
    }

    @Test
    void cancelAppointment_changesStatus() {
        Patient patient = addPatient("Cancel", "Me");
        Dentist dentist = addDentist("Some", "Dentist");
        Surgery surgery = addSurgery("Some Surgery");

        LocalDateTime bookingTime = LocalDateTime.of(2026, 9, 1, 10, 0);
        Appointment booked = service.bookAppointment(patient.getPatientId(), dentist.getDentistId(),
                surgery.getSurgeryId(), bookingTime, TODAY);

        service.cancelAppointment(booked.getAppointmentId());

        Appointment updated = AppointmentRepository.getInstance()
                .findById(booked.getAppointmentId()).orElseThrow();
        assertEquals(AppointmentStatus.CANCELLED, updated.getStatus());
    }

    @Test
    void getByDentist_returnsOnlyDentistAppointments() {
        Patient patient = addPatient("Test", "Patient");
        Dentist dentist1 = addDentist("First", "Dentist");
        Dentist dentist2 = addDentist("Second", "Dentist");
        Surgery surgery = addSurgery("Test Surgery");

        addAppointment(patient.getPatientId(), dentist1.getDentistId(), surgery.getSurgeryId(),
                LocalDateTime.of(2026, 7, 1, 10, 0), AppointmentStatus.BOOKED, BillingStatus.NONE);
        addAppointment(patient.getPatientId(), dentist1.getDentistId(), surgery.getSurgeryId(),
                LocalDateTime.of(2026, 7, 2, 10, 0), AppointmentStatus.BOOKED, BillingStatus.NONE);
        addAppointment(patient.getPatientId(), dentist2.getDentistId(), surgery.getSurgeryId(),
                LocalDateTime.of(2026, 7, 3, 10, 0), AppointmentStatus.BOOKED, BillingStatus.NONE);

        List<Appointment> dentist1Appts = service.getByDentist(dentist1.getDentistId());
        List<Appointment> dentist2Appts = service.getByDentist(dentist2.getDentistId());

        assertEquals(2, dentist1Appts.size());
        assertEquals(1, dentist2Appts.size());
        assertTrue(dentist1Appts.stream().allMatch(a -> a.getDentistId() == dentist1.getDentistId()));
        assertTrue(dentist2Appts.stream().allMatch(a -> a.getDentistId() == dentist2.getDentistId()));
    }
}
