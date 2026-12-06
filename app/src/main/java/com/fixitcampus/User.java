package com.fixitcampus;

/**
 * Simple model representing a user of FixIt Campus (USER, TECHNICIAN, or ADMIN).
 */
public class User {
    private int id;
    private String fullName;
    private String email;
    private String password;
    private String role;       // "USER", "TECHNICIAN", "ADMIN"
    private String phone;
    private String speciality; // Useful for technicians
    private int active;        // 1 = active, 0 = deactivated

    public User() {
    }

    public User(int id, String fullName, String email, String role, String phone, String speciality, int active) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.phone = phone;
        this.speciality = speciality;
        this.active = active;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getSpeciality() { return speciality; }
    public void setSpeciality(String speciality) { this.speciality = speciality; }

    public int getActive() { return active; }
    public void setActive(int active) { this.active = active; }

    public boolean isActive() { return active == 1; }
}
