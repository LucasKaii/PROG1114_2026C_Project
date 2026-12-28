// Business manager using fixed arrays, duplicate checks, rollback, and state transitions.
public class PlacementManager {
    private StudentApplicant[] students = new StudentApplicant[50];
    private int studentCount = 0;

    private Mentor[] mentors = new Mentor[30];
    private int mentorCount = 0;

    private InternshipPosition[] positions = new InternshipPosition[30];
    private int positionCount = 0;

    private PlacementRecord[] records = new PlacementRecord[100];
    private int recordCount = 0;

    private int recordSeq = 1;

    public PlacementManager() {
        seedSampleData();
    }

    // Seeds initial sample records for immediate testing.
    private void seedSampleData() {
        addStudent(new StudentApplicant("S001", "Alex", "alex@uni.edu", "CS", 3.65));
        addStudent(new StudentApplicant("S002", "Daniel", "daniel@uni.edu", "IT", 3.20));
        addMentor(new Mentor("M001", "Mr. Tan", "tan@uni.edu", "Computing", 3));
        addPosition(new InternshipPosition("P001", "Software Developer Intern", "TechHub", 2));
    }

    public void addStudent(StudentApplicant s) {
        if (s == null) throw new IllegalArgumentException("Student data cannot be null.");

        for (int i = 0; i < studentCount; i++) {
            if (students[i].getId().equalsIgnoreCase(s.getId())) {
                throw new IllegalArgumentException("Duplicate student ID: " + s.getId());
            }
        }

        if (studentCount >= students.length) {
            throw new IllegalStateException("Student array is full.");
        }

        students[studentCount] = s;
        studentCount++;
    }

    public void addMentor(Mentor m) {
        if (m == null) throw new IllegalArgumentException("Mentor data cannot be null.");
        for (int i = 0; i < mentorCount; i++) {
            if (mentors[i].getId().equalsIgnoreCase(m.getId())) {
                throw new IllegalArgumentException("Duplicate mentor ID: " + m.getId());
            }
        }
        if (mentorCount >= mentors.length) throw new IllegalStateException("Mentor array is full.");
        mentors[mentorCount] = m;
        mentorCount++;
    }

    public void addPosition(InternshipPosition p) {
        if (p == null) throw new IllegalArgumentException("Position data cannot be null.");
        for (int i = 0; i < positionCount; i++) {
            if (positions[i].getPositionId().equalsIgnoreCase(p.getPositionId())) {
                throw new IllegalArgumentException("Duplicate position ID: " + p.getPositionId());
            }
        }
        if (positionCount >= positions.length) throw new IllegalStateException("Position array is full.");
        positions[positionCount] = p;
        positionCount++;
    }

    // Deletes a position and shifts remaining elements left if no active/completed records exist.
    public InternshipPosition deletePosition(String positionId) {
        for (int i = 0; i < recordCount; i++) {
            if (records[i].getPosition().getPositionId().equalsIgnoreCase(positionId)
                    && !PlacementRecord.STATUS_CANCELLED.equals(records[i].getStatus())) {
                throw new IllegalStateException("Cannot delete a position with active placement records.");
            }
        }

        for (int i = 0; i < positionCount; i++) {
            if (positions[i].getPositionId().equalsIgnoreCase(positionId)) {
                InternshipPosition removed = positions[i];

                for (int j = i; j < positionCount - 1; j++) {
                    positions[j] = positions[j + 1];
                }

                positions[positionCount - 1] = null;
                positionCount--;
                return removed;
            }
        }
        throw new IllegalArgumentException("Position not found: " + positionId);
    }

    // Assigns an eligible unassigned student to a position and mentor with rollback on failure.
    public PlacementRecord assignPlacement(StudentApplicant student, InternshipPosition position, Mentor mentor) {
        if (student == null || position == null || mentor == null) {
            throw new IllegalArgumentException("Please select student, position, and mentor.");
        }
        if (!StudentApplicant.STATUS_UNASSIGNED.equals(student.getPlacementStatus())) {
            throw new IllegalStateException("Student status is " + student.getPlacementStatus() + "; only Unassigned students can be placed.");
        }
        if (!student.isEligible()) {
            throw new IllegalStateException("Student CGPA is below 2.0 eligibility.");
        }
        if (recordCount >= records.length) {
            throw new IllegalStateException("Placement record array is full.");
        }

        position.takeSlot();
        try {
            mentor.assignStudent();
        } catch (IllegalStateException ex) {
            position.restoreSlot();
            throw ex;
        }

        String recId = "R" + recordSeq; 
        if (recordSeq < 10) { 
        	recId = "R00" + recordSeq; 
        } else if (recordSeq < 100) { 
        	recId = "R0" + recordSeq; 
        } 
        recordSeq++;
        
        PlacementRecord record = new PlacementRecord(recId, student, position, mentor);

        student.setPlacementStatus(StudentApplicant.STATUS_ASSIGNED);

        records[recordCount] = record;
        recordCount++;

        return record;
    }

    // Marks an assigned placement as completed without releasing slot or mentor load.
    public PlacementRecord completePlacement(PlacementRecord record) {
        if (record == null) throw new IllegalArgumentException("Please select a record.");
        if (!PlacementRecord.STATUS_ASSIGNED.equals(record.getStatus())) {
            throw new IllegalStateException("Only Assigned records can be marked as Completed.");
        }
        record.setStatus(PlacementRecord.STATUS_COMPLETED);
        record.getStudent().setPlacementStatus(StudentApplicant.STATUS_COMPLETED);
        return record;
    }

    // Cancels an assigned placement and restores slot, mentor load, and student status.
    public PlacementRecord cancelPlacement(PlacementRecord record) {
        if (record == null) throw new IllegalArgumentException("Please select a record.");
        if (!PlacementRecord.STATUS_ASSIGNED.equals(record.getStatus())) {
            throw new IllegalStateException("Only Assigned records can be cancelled.");
        }
        record.setStatus(PlacementRecord.STATUS_CANCELLED);
        record.getPosition().restoreSlot();
        record.getMentor().releaseStudent();
        record.getStudent().setPlacementStatus(StudentApplicant.STATUS_UNASSIGNED);
        return record;
    }

    // Searches positions by keyword and returns a compact matching array.
    public InternshipPosition[] searchPositions(String keyword) {
        String q = (keyword == null) ? "" : keyword.trim().toLowerCase();
        InternshipPosition[] temp = new InternshipPosition[positionCount];
        int count = 0;

        for (int i = 0; i < positionCount; i++) {
            InternshipPosition p = positions[i];
            if (q.isEmpty() || p.getTitle().toLowerCase().contains(q) || p.getCompany().toLowerCase().contains(q)) {
                temp[count] = p;
                count++;
            }
        }

        InternshipPosition[] result = new InternshipPosition[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    public StudentApplicant[] getStudents() {
        StudentApplicant[] res = new StudentApplicant[studentCount];
        for (int i = 0; i < studentCount; i++) {
            res[i] = students[i];
        }
        return res;
    }

    public Mentor[] getMentors() {
        Mentor[] res = new Mentor[mentorCount];
        for (int i = 0; i < mentorCount; i++) {
            res[i] = mentors[i];
        }
        return res;
    }

    public InternshipPosition[] getPositions() {
        return searchPositions("");
    }

    public PlacementRecord[] getRecords() {
        PlacementRecord[] res = new PlacementRecord[recordCount];
        for (int i = 0; i < recordCount; i++) {
            res[i] = records[i];
        }
        return res;
    }

    public int getTotalSlots() {
        int sum = 0;
        for (int i = 0; i < positionCount; i++) {
            sum += positions[i].getTotalSlots();
        }
        return sum;
    }

    public int getRemainingSlots() {
        int sum = 0;
        for (int i = 0; i < positionCount; i++) {
            sum += positions[i].getRemainingSlots();
        }
        return sum;
    }

    public int getConfirmedPlacementsCount() {
        int count = 0;
        for (int i = 0; i < recordCount; i++) {
            if (!PlacementRecord.STATUS_CANCELLED.equals(records[i].getStatus())) {
                count++;
            }
        }
        return count;
    }
}