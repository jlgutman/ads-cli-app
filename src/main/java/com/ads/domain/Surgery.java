package com.ads.domain;

public class Surgery {
    private final int surgeryId;
    private String name;
    private String address;
    private String phoneNumber;

    public Surgery(int surgeryId, String name, String address, String phoneNumber) {
        this.surgeryId = surgeryId;
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    public int getSurgeryId() { return surgeryId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getPhoneNumber() { return phoneNumber; }

    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    @Override
    public String toString() {
        return "[ID:" + surgeryId + "] " + name;
    }
}
