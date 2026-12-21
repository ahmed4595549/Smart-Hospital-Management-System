package com.hospital.model.person;

import java.time.LocalDate;
import java.time.Period;
public class Person {
    protected String id;
    protected String fullName;
    protected String phone;
    protected String address;
    protected LocalDate dateOfBirth;
    protected Person(String id, String fullName,
                     String phone, String address,
                     LocalDate dateOfBirth) {

        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
    }
    public int getAge() {
        if (dateOfBirth == null) {
            return 0;
        }

        Period age = Period.between(dateOfBirth, LocalDate.now());
        return age.getYears();
    }





}
