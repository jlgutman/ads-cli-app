package com.ads.domain;

import java.time.LocalDate;

public class Patient {
    private final int patientId;
    private String firstName;
    private String lastName;
    private String mailingAddress;
    private String phoneNumber;
    private String email;
    private LocalDate dateOfBirth;

    public Patient(int patientId, String firstName, String lastName, String mailingAddress,
                   String phoneNumber, String email, LocalDate dateOfBirth) {
        this.patientId = patientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.mailingAddress = mailingAddress;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
    }

    public int getPatientId() { return patientId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getMailingAddress() { return mailingAddress; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }

    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setMailingAddress(String mailingAddress) { this.mailingAddress = mailingAddress; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setEmail(String email) { this.email = email; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    @Override
    public String toString() {
        return "[ID:" + patientId + "] " + firstName + " " + lastName;
    }
}
