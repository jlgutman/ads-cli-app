package com.ads.service;

import com.ads.dto.AppointmentDto;

import java.time.format.DateTimeFormatter;

public class EmailNotificationService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final String DIVIDER = "----------------------------------------------------";

    public void sendBookingConfirmation(AppointmentDto dto) {
        System.out.println("[EMAIL] To: " + dto.getPatientEmail());
        System.out.println("Subject: ADS Appointment Confirmation");
        System.out.println(DIVIDER);
        System.out.println("Dear " + dto.getPatientName() + ",");
        System.out.println();
        System.out.println("Your appointment has been confirmed:");
        System.out.println("  Date & Time : " + dto.getDateTime().format(DATE_FMT) + " at " + dto.getDateTime().format(TIME_FMT));
        System.out.println("  Dentist     : " + dto.getDentistName());
        System.out.println("  Location    : " + dto.getSurgeryName());
        System.out.println("  Address     : " + dto.getSurgeryAddress());
        System.out.println("  Phone       : " + dto.getSurgeryPhone());
        System.out.println();
        System.out.println("Thank you for choosing Adventist Dental Surgeries.");
        System.out.println(DIVIDER);
    }

    public void sendCancellationNotification(AppointmentDto dto) {
        System.out.println("[EMAIL] To: " + dto.getPatientEmail());
        System.out.println("Subject: ADS Appointment Cancellation");
        System.out.println(DIVIDER);
        System.out.println("Dear " + dto.getPatientName() + ",");
        System.out.println();
        System.out.println("Your appointment has been cancelled:");
        System.out.println("  Date & Time : " + dto.getDateTime().format(DATE_FMT) + " at " + dto.getDateTime().format(TIME_FMT));
        System.out.println("  Dentist     : " + dto.getDentistName());
        System.out.println("  Location    : " + dto.getSurgeryName());
        System.out.println();
        System.out.println("If you have any questions, please contact us.");
        System.out.println(DIVIDER);
    }

    public void sendChangeNotification(AppointmentDto dto) {
        System.out.println("[EMAIL] To: " + dto.getPatientEmail());
        System.out.println("Subject: ADS Appointment Reschedule Request");
        System.out.println(DIVIDER);
        System.out.println("Dear " + dto.getPatientName() + ",");
        System.out.println();
        System.out.println("Your appointment reschedule has been requested:");
        System.out.println("  New Date & Time : " + dto.getDateTime().format(DATE_FMT) + " at " + dto.getDateTime().format(TIME_FMT));
        System.out.println("  Dentist         : " + dto.getDentistName());
        System.out.println("  Location        : " + dto.getSurgeryName());
        System.out.println("  Address         : " + dto.getSurgeryAddress());
        System.out.println("  Phone           : " + dto.getSurgeryPhone());
        System.out.println();
        System.out.println("Thank you for choosing Adventist Dental Surgeries.");
        System.out.println(DIVIDER);
    }
}
