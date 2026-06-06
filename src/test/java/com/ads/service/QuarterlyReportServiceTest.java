package com.ads.service;

import com.ads.domain.*;
import com.ads.dto.AppointmentDto;
import com.ads.repository.*;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuarterlyReportServiceTest {

    private QuarterlyReportService service;

    @BeforeAll
    static void setUpAll() {
        DataStore.enableTestMode();
    }

    @BeforeEach
    void setUp() {
        DataStore.resetForTesting();
        service = new QuarterlyReportService();
    }

    @Test
    void nextQuarterRange_Q1() {
        LocalDate date = LocalDate.of(2026, 2, 15);
        LocalDate[] range = service.getNextQuarterRange(date);
        assertEquals(LocalDate.of(2026, 4, 1), range[0]);
        assertEquals(LocalDate.of(2026, 6, 30), range[1]);
    }

    @Test
    void nextQuarterRange_Q2() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        LocalDate[] range = service.getNextQuarterRange(date);
        assertEquals(LocalDate.of(2026, 7, 1), range[0]);
        assertEquals(LocalDate.of(2026, 9, 30), range[1]);
    }

    @Test
    void nextQuarterRange_Q3() {
        LocalDate date = LocalDate.of(2026, 8, 20);
        LocalDate[] range = service.getNextQuarterRange(date);
        assertEquals(LocalDate.of(2026, 10, 1), range[0]);
        assertEquals(LocalDate.of(2026, 12, 31), range[1]);
    }

    @Test
    void nextQuarterRange_Q4() {
        LocalDate date = LocalDate.of(2026, 11, 5);
        LocalDate[] range = service.getNextQuarterRange(date);
        assertEquals(LocalDate.of(2027, 1, 1), range[0]);
        assertEquals(LocalDate.of(2027, 3, 31), range[1]);
    }

    @Test
    void nextQuarterLabel_Q2() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        String label = service.getNextQuarterLabel(date);
        assertEquals("Q3 2026", label);
    }

    @Test
    void getQuarterlyAppointments_filtersCorrectly() {
        int patientId = DataStore.getInstance().nextPatientId();
        DataStore.getInstance().getPatients().add(
                new Patient(patientId, "Test", "Patient", "123 St", "(555)000-0000",
                        "test@test.com", LocalDate.of(1990, 1, 1)));

        int dentistId = DataStore.getInstance().nextDentistId();
        DataStore.getInstance().getDentists().add(new Dentist(dentistId, "Test", "Dentist"));

        int surgeryId = DataStore.getInstance().nextSurgeryId();
        DataStore.getInstance().getSurgeries().add(new Surgery(surgeryId, "Test Surgery", "100 Test St", "(555)111-0000"));

        int id1 = DataStore.getInstance().nextAppointmentId();
        DataStore.getInstance().getAppointments().add(
                new Appointment(id1, LocalDateTime.of(2026, 7, 15, 10, 0),
                        patientId, dentistId, surgeryId, AppointmentStatus.BOOKED, BillingStatus.NONE));

        int id2 = DataStore.getInstance().nextAppointmentId();
        DataStore.getInstance().getAppointments().add(
                new Appointment(id2, LocalDateTime.of(2026, 8, 20, 14, 0),
                        patientId, dentistId, surgeryId, AppointmentStatus.BOOKED, BillingStatus.NONE));

        int id3 = DataStore.getInstance().nextAppointmentId();
        DataStore.getInstance().getAppointments().add(
                new Appointment(id3, LocalDateTime.of(2026, 10, 5, 9, 0),
                        patientId, dentistId, surgeryId, AppointmentStatus.BOOKED, BillingStatus.NONE));

        int id4 = DataStore.getInstance().nextAppointmentId();
        DataStore.getInstance().getAppointments().add(
                new Appointment(id4, LocalDateTime.of(2026, 5, 10, 10, 0),
                        patientId, dentistId, surgeryId, AppointmentStatus.BOOKED, BillingStatus.NONE));

        LocalDate today = LocalDate.of(2026, 6, 6);
        List<AppointmentDto> results = service.getQuarterlyUpcomingAppointments(today);

        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(dto -> dto.getAppointmentId() == id1));
        assertTrue(results.stream().anyMatch(dto -> dto.getAppointmentId() == id2));
        assertFalse(results.stream().anyMatch(dto -> dto.getAppointmentId() == id3));
        assertFalse(results.stream().anyMatch(dto -> dto.getAppointmentId() == id4));
    }
}
