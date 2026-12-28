// Entity class representing an internship opening and its remaining slot count.
public class InternshipPosition {
    public static final String STATUS_OPEN = "Open";
    public static final String STATUS_CLOSED = "Closed";

    private String positionId;
    private String title;
    private String company;
    private int totalSlots;
    private int remainingSlots;
    private String status;

    public InternshipPosition(String positionId, String title, String company, int totalSlots) {
        if (positionId == null || positionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Position ID cannot be empty.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Position title cannot be empty.");
        }
        if (totalSlots < 1 || totalSlots > 20) {
            throw new IllegalArgumentException("Total slots must be between 1 and 20.");
        }

        this.positionId = positionId.trim();
        this.title = title.trim();

        if (company == null || company.trim().isEmpty()) {
            this.company = "Partner Org";
        } else {
            this.company = company.trim();
        }

        this.totalSlots = totalSlots;
        this.remainingSlots = totalSlots;
        this.status = STATUS_OPEN;
    }

    public String getPositionId() { return positionId; }
    public String getTitle() { return title; }
    public String getCompany() { return company; }
    public int getTotalSlots() { return totalSlots; }
    public int getRemainingSlots() { return remainingSlots; }
    public String getStatus() { return status; }

	// Reserves one slot from an open position.
	public void takeSlot() {
	    if (!STATUS_OPEN.equals(status)) {
	        throw new IllegalStateException("Position " + positionId + " is closed.");
	    }
	    if (remainingSlots <= 0) {
	        throw new IllegalStateException("Position " + title + " has no remaining slots.");
	    }
	    remainingSlots--;
	    if (remainingSlots == 0) {
	        this.status = STATUS_CLOSED;
	    }
	}

	// Restores one slot up to totalSlots and reopens if it was full (0 remaining).
	public void restoreSlot() {
	    if (remainingSlots < totalSlots) {
	        boolean wasEmpty = (remainingSlots == 0);
	        remainingSlots++;
	        if (wasEmpty && STATUS_CLOSED.equals(status)) {
	            this.status = STATUS_OPEN;
	        }
	    }
	}

    @Override
    public String toString() {
        return positionId + " - " + title + " (" + company + ") [Remaining: " + remainingSlots + "/" + totalSlots + ", Status: " + status + "]";
    }
}