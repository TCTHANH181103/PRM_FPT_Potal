package vn.fpt.academicportal.models;

public class ClassSection {
    public long id;
    public String code;
    public String subjectCode;
    public String subjectName;
    public String semester;
    public int capacity;
    public String status;
    public String assignedLecturers; // comma-separated names for display

    public ClassSection() {}

    public ClassSection(long id, String code, String subjectCode, String subjectName, String semester, int capacity, String status) {
        this.id = id;
        this.code = code;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.semester = semester;
        this.capacity = capacity;
        this.status = status;
        this.assignedLecturers = null;
    }

    // Backwards-compatible constructor used before
    public ClassSection(long id, String code, String subjectCode, String semester, int capacity, String status) {
        this(id, code, subjectCode, null, semester, capacity, status);
    }
}
