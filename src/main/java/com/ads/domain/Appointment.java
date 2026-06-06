package com.ads.domain;

import java.time.LocalDateTime;

public class Appointment {
    private final int appointmentId;
    private LocalDateTime dateTime;
    private final int patientId;
    private final int dentistId;
    private final int surgeryId;
    private AppointmentStatus status;
    private BillingStatus billingStatus;

    public Appointment(int appointmentId, LocalDateTime dateTime, int patientId, int dentistId,
                       int surgeryId, AppointmentStatus status, BillingStatus billingStatus) {
        this.appointmentId = appointmentId;
        this.dateTime = dateTime;
        this.patientId = patientId;
        this.dentistId = dentistId;
        this.surgeryId = surgeryId;
        this.status = status;
        this.billingStatus = billingStatus;
    }

    public int getAppointmentId() { return appointmentId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public int getPatientId() { return patientId; }
    public int getDentistId() { return dentistId; }
    public int getSurgeryId() { return surgeryId; }
    public AppointmentStatus getStatus() { return status; }
    public BillingStatus getBillingStatus() { return billingStatus; }

    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public void setBillingStatus(BillingStatus billingStatus) { this.billingStatus = billingStatus; }
}
