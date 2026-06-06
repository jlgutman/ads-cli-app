package com.ads.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"appointmentId", "appointmentDate", "appointmentTime", "patient", "dentist"})
public class AppointmentJsonDto {

    @JsonProperty("appointmentId")
    private int appointmentId;

    @JsonProperty("appointmentDate")
    private String appointmentDate;

    @JsonProperty("appointmentTime")
    private String appointmentTime;

    @JsonProperty("patient")
    private PatientInfo patient;

    @JsonProperty("dentist")
    private DentistInfo dentist;

    public AppointmentJsonDto() {}

    public AppointmentJsonDto(int appointmentId, String appointmentDate, String appointmentTime,
                               PatientInfo patient, DentistInfo dentist) {
        this.appointmentId = appointmentId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.patient = patient;
        this.dentist = dentist;
    }

    public int getAppointmentId()   { return appointmentId; }
    public String getAppointmentDate() { return appointmentDate; }
    public String getAppointmentTime() { return appointmentTime; }
    public PatientInfo getPatient() { return patient; }
    public DentistInfo getDentist() { return dentist; }

    @JsonPropertyOrder({"firstName", "lastName", "phoneNumber", "dateOfBirth", "age"})
    public static class PatientInfo {

        @JsonProperty("firstName")
        private String firstName;

        @JsonProperty("lastName")
        private String lastName;

        @JsonProperty("phoneNumber")
        private String phoneNumber;

        @JsonProperty("dateOfBirth")
        private String dateOfBirth;

        @JsonProperty("age")
        private int age;

        public PatientInfo() {}

        public PatientInfo(String firstName, String lastName, String phoneNumber,
                           String dateOfBirth, int age) {
            this.firstName   = firstName;
            this.lastName    = lastName;
            this.phoneNumber = phoneNumber;
            this.dateOfBirth = dateOfBirth;
            this.age         = age;
        }

        public String getFirstName()   { return firstName; }
        public String getLastName()    { return lastName; }
        public String getPhoneNumber() { return phoneNumber; }
        public String getDateOfBirth() { return dateOfBirth; }
        public int    getAge()         { return age; }
    }

    @JsonPropertyOrder({"id", "name"})
    public static class DentistInfo {

        @JsonProperty("id")
        private int id;

        @JsonProperty("name")
        private String name;

        public DentistInfo() {}

        public DentistInfo(int id, String name) {
            this.id   = id;
            this.name = name;
        }

        public int    getId()   { return id; }
        public String getName() { return name; }
    }
}
