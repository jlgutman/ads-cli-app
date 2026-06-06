package com.ads.dto;

import com.ads.domain.AppointmentStatus;
import com.ads.domain.BillingStatus;
import java.time.LocalDateTime;

public class AppointmentDto {
    private int appointmentId;
    private LocalDateTime dateTime;
    private String patientName;
    private String patientEmail;
    private String dentistName;
    private String surgeryName;
    private String surgeryAddress;
    private String surgeryPhone;
    private AppointmentStatus status;
    private BillingStatus billingStatus;

    public AppointmentDto(int appointmentId, LocalDateTime dateTime, String patientName,
                          String patientEmail, String dentistName, String surgeryName,
                          String surgeryAddress, String surgeryPhone,
                          AppointmentStatus status, BillingStatus billingStatus) {
        this.appointmentId = appointmentId;
        this.dateTime = dateTime;
        this.patientName = patientName;
        this.patientEmail = patientEmail;
        this.dentistName = dentistName;
        this.surgeryName = surgeryName;
        this.surgeryAddress = surgeryAddress;
        this.surgeryPhone = surgeryPhone;
        this.status = status;
        this.billingStatus = billingStatus;
    }

    public int getAppointmentId() { return appointmentId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getPatientName() { return patientName; }
    public String getPatientEmail() { return patientEmail; }
    public String getDentistName() { return dentistName; }
    public String getSurgeryName() { return surgeryName; }
    public String getSurgeryAddress() { return surgeryAddress; }
    public String getSurgeryPhone() { return surgeryPhone; }
    public AppointmentStatus getStatus() { return status; }
    public BillingStatus getBillingStatus() { return billingStatus; }
}
