// Association record linking a student, position, and mentor with lifecycle status.
public class PlacementRecord {
    public static final String STATUS_ASSIGNED = "Assigned";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_CANCELLED = "Cancelled";

    private String recordId;
    private StudentApplicant student;
    private InternshipPosition position;
    private Mentor mentor;
    private String status;

    public PlacementRecord(String recordId, StudentApplicant student, InternshipPosition position, Mentor mentor) {
        if (recordId == null || recordId.trim().isEmpty()) {
            throw new IllegalArgumentException("Record ID cannot be empty.");
        }
        if (student == null || position == null || mentor == null) {
            throw new IllegalArgumentException("Student, position, and mentor cannot be null.");
        }
        this.recordId = recordId.trim();
        this.student = student;
        this.position = position;
        this.mentor = mentor;
        this.status = STATUS_ASSIGNED;
    }

    public String getRecordId() { return recordId; }
    public StudentApplicant getStudent() { return student; }
    public InternshipPosition getPosition() { return position; }
    public Mentor getMentor() { return mentor; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "[" + recordId + "] Student: " + student.getName() + " -> Position: " + position.getTitle() + " (Mentor: " + mentor.getName() + ") | Status: " + status;
    }
}