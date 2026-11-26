package com.groupone.bankingmanagementsystem.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A registered bank customer. A customer owns one or more {@link Account} records.
 *
 * <p>Composition is demonstrated here: the customer holds personal details while accounts are
 * linked by {@code customerId} in the database.</p>
 */
public final class Customer extends User {

    private final String firstName;
    private final String lastName;
    private String phone;
    private String email;
    private String address;
    private final LocalDate dateOfBirth;
    private final String gender;
    private String occupation;
    private final LocalDateTime createdAt;

    /**
     * Creates a customer from database data.
     *
     * @param id customer primary key
     * @param firstName first name
     * @param lastName last name
     * @param phone phone number
     * @param email email address
     * @param address residential address
     * @param dateOfBirth date of birth, or {@code null}
     * @param gender gender text, or {@code null}
     * @param occupation occupation, or {@code null}
     * @param createdAt registration time
     */
    public Customer(long id, String firstName, String lastName, String phone, String email,
                    String address, LocalDate dateOfBirth, String gender, String occupation,
                    LocalDateTime createdAt) {
        super(id, firstName + " " + lastName, Role.CUSTOMER);
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.occupation = occupation;
        this.createdAt = createdAt;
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

    /** @return email address */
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

    /** @return gender text, or {@code null} */
    public String getGender() {
        return gender;
    }

    /** @return occupation, or {@code null} */
    public String getOccupation() {
        return occupation;
    }

    /** @return registration time */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Updates only the profile fields that the PRD allows customers/admins to change.
     * Balance and account number are deliberately not editable here.
     *
     * @param phone new phone number
     * @param email new email address
     * @param address new address
     * @param occupation new occupation
     */
    public void updateProfile(String phone, String email, String address, String occupation) {
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.occupation = occupation;
    }
}
