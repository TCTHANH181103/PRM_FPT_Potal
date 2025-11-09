package vn.fpt.academicportal.models;

public class User {
    public long id;
    public String email;
    public String name;
    public String role; // STUDENT / LECTURER / ADMIN
    public int status; // 1 active, 0 disabled
    public String he; // MSSV / HE code
    public String phone; // phone number
    public String department; // department for lecturers

    public User() {}

    public User(long id, String email, String name, String role, int status) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.role = role;
        this.status = status;
    }

    // New overload that includes he and phone
    public User(long id, String email, String name, String role, int status, String he, String phone) {
        this(id, email, name, role, status);
        this.he = he;
        this.phone = phone;
    }

    // Overload including department
    public User(long id, String email, String name, String role, int status, String he, String phone, String department) {
        this(id, email, name, role, status, he, phone);
        this.department = department;
    }
}
