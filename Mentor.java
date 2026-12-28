// Mentor subclass extending Person with capacity limits and mentee load tracking.
public class Mentor extends Person {
    private String department;
    private int maxStudents;
    private int currentStudents;

    public Mentor(String id, String name, String email, String department, int maxStudents) {
        super(id, name, email);

        if (maxStudents < 1 || maxStudents > 10) {
            throw new IllegalArgumentException("Mentor capacity must be between 1 and 10.");
        }

        if (department == null || department.trim().isEmpty()) {
            this.department = "Faculty";
        } else {
            this.department = department.trim();
        }

        this.maxStudents = maxStudents;
        this.currentStudents = 0;
    }

    public String getDepartment() { return department; }
    public int getMaxStudents() { return maxStudents; }
    public int getCurrentStudents() { return currentStudents; }

    // Returns true if the mentor can accept another student.
    public boolean hasCapacity() {
        return currentStudents < maxStudents;
    }

    // Increments active mentee count or throws if full.
    public void assignStudent() {
        if (!hasCapacity()) {
            throw new IllegalStateException("Mentor " + name + " has reached maximum capacity.");
        }
        currentStudents++;
    }

    // Decrements active mentee count without going below zero.
    public void releaseStudent() {
        if (currentStudents > 0) {
            currentStudents--;
        }
    }

    @Override
    public String getSummary() {
        return name + " (" + id + ") | " + department + " | Current Load: " + currentStudents + "/" + maxStudents;
    }
}