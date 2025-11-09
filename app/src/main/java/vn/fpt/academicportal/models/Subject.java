package vn.fpt.academicportal.models;

public class Subject {
    public long id;
    public String code;
    public String name;
    public int credit;

    public Subject() {}

    public Subject(long id, String code, String name, int credit) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.credit = credit;
    }
}

