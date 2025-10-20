public class Booking {

    private int id;
    private String username;
    private String roomNumber;
    private String checkinDate;
    private String checkoutDate;
    private String lateCheckoutStatus; // "Yes" or "No"

    // Constructor
    public Booking(int id, String username, String roomNumber, String checkinDate, String checkoutDate, String lateCheckoutStatus) {
        this.id = id;
        this.username = username;
        this.roomNumber = roomNumber;
        this.checkinDate = checkinDate;
        this.checkoutDate = checkoutDate;
        this.lateCheckoutStatus = lateCheckoutStatus;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getCheckinDate() {
        return checkinDate;
    }

    public String getCheckoutDate() {
        return checkoutDate;
    }

    public String getLateCheckoutStatus() {
        return lateCheckoutStatus;
    }

    // Optional: setters if you want to update fields later
    public void setId(int id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public void setCheckinDate(String checkinDate) {
        this.checkinDate = checkinDate;
    }

    public void setCheckoutDate(String checkoutDate) {
        this.checkoutDate = checkoutDate;
    }

    public void setLateCheckoutStatus(String lateCheckoutStatus) {
        this.lateCheckoutStatus = lateCheckoutStatus;
    }
}
