package com.groupone.bankingmanagementsystem.service.dto;

import com.groupone.bankingmanagementsystem.model.AccountType;
import java.time.LocalDate;

/** Form data collected by the registration screen. */
public final class RegistrationRequest {

    private final String firstName;
    private final String lastName;
    private final String phone;
    private final String email;
    private final String address;
    private final LocalDate dateOfBirth;
    private final String gender;
    private final String occupation;
    private final AccountType accountType;
    private final String pin;
    private final String confirmPin;

    /**
     * Creates a registration request.
     *
     * @param firstName first name
     * @param lastName last name
     * @param phone phone number
     * @param email e-mail address
     * @param address residential address
     * @param dateOfBirth date of birth, or {@code null}
     * @param gender gender, or {@code null}
     * @param occupation occupation, or {@code null}
     * @param accountType selected product
     * @param pin chosen PIN
     * @param confirmPin repeated PIN
     */
    public RegistrationRequest(String firstName, String lastName, String phone, String email,
                               String address, LocalDate dateOfBirth, String gender, String occupation,
                               AccountType accountType, String pin, String confirmPin) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.occupation = occupation;
        this.accountType = accountType;
        this.pin = pin;
        this.confirmPin = confirmPin;
    }

    /** @return first name */
    public String getFirstName() {
        return firstName;
    }

    /** @return last name */
    public String getLastName() {
        return lastName;
    }

    /** @return phone number */
    public String getPhone() {
        return phone;
    }

    /** @return e-mail address */
    public String getEmail() {
        return email;
    }

    /** @return residential address */
    public String getAddress() {
        return address;
    }

    /** @return date of birth, or {@code null} */
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    /** @return gender, or {@code null} */
    public String getGender() {
        return gender;
    }

    /** @return occupation, or {@code null} */
    public String getOccupation() {
        return occupation;
    }

    /** @return selected product */
    public AccountType getAccountType() {
        return accountType;
    }

    /** @return chosen PIN */
    public String getPin() {
        return pin;
    }

    /** @return repeated PIN */
    public String getConfirmPin() {
        return confirmPin;
    }
}
