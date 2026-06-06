package com.ads.domain;

public class Dentist {
    private final int dentistId;
    private String firstName;
    private String lastName;

    public Dentist(int dentistId, String firstName, String lastName) {
        this.dentistId = dentistId;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public int getDentistId() { return dentistId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }

    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName() {
        return "Dr. " + firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return "[ID:" + dentistId + "] " + getFullName();
    }
}
