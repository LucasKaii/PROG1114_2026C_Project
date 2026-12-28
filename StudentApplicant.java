// Student subclass extending Person with CGPA validation and placement status constants.
public class StudentApplicant extends Person {
    public static final String STATUS_UNASSIGNED = "Unassigned";
    public static final String STATUS_ASSIGNED = "Assigned";
    public static final String STATUS_COMPLETED = "Completed";

    private String major;
    private double cgpa;
    private String placementStatus;

    public StudentApplicant(String id, String name, String email, String major, double cgpa) {
        super(id, name, email);

        if (Double.isNaN(cgpa) || cgpa < 0.0 || cgpa > 4.0) {
            throw new IllegalArgumentException("CGPA must be between 0.0 and 4.0.");
        }

        if (major == null || major.trim().isEmpty()) {
            this.major = "General";
        } else {
            this.major = major.trim();
        }

        this.cgpa = cgpa;
        this.placementStatus = STATUS_UNASSIGNED;
    }

    public String getMajor() { return major; }
    public double getCgpa() { return cgpa; }
    public String getPlacementStatus() { return placementStatus; }
    public void setPlacementStatus(String placementStatus) { this.placementStatus = placementStatus; }

    // Checks minimum CGPA eligibility for internship placement.
    public boolean isEligible() {
        return cgpa >= 2.0;
    }

    @Override
    public String getSummary() {
        return name + " (" + id + ") | " + major + " | CGPA: " + cgpa + " | Status: " + placementStatus;
    }
}