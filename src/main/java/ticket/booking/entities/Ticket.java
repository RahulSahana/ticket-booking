package ticket.booking.entities;

public class Ticket {

    private String userId;
    private int ticketId;
    private String src;
    private String dest;
    private String dateOfTravel;
    private Train train;
    private TicketStatus status;

    // Parameterized Constructor
    public Ticket(String userId, int ticketId, String src,
                  String dest, String dateOfTravel, Train train) {

        this.userId = userId;
        this.ticketId = ticketId;
        this.src = src;
        this.dest = dest;
        this.dateOfTravel = dateOfTravel;
        this.train = train;
        this.status = TicketStatus.ACTIVE;
    }

    // Default Constructor
    public Ticket() {
        this.status = TicketStatus.ACTIVE;
    }

    // Getters and Setters

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getTicketId() {
        return ticketId;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

    public String getSrc() {
        return src;
    }

    public void setSrc(String src) {
        this.src = src;
    }

    public String getDest() {
        return dest;
    }

    public void setDest(String dest) {
        this.dest = dest;
    }

    public String getDateOfTravel() {
        return dateOfTravel;
    }

    public void setDateOfTravel(String dateOfTravel) {
        this.dateOfTravel = dateOfTravel;
    }

    public Train getTrain() {
        return train;
    }

    public void setTrain(Train train) {
        this.train = train;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    // Cancel Ticket
    public void cancelTicket() {
        if (status == TicketStatus.ACTIVE) {
            status = TicketStatus.CANCELLED;
        }
    }

    // Expire Ticket
    public void expireTicket() {
        if (status == TicketStatus.ACTIVE) {
            status = TicketStatus.EXPIRED;
        }
    }

    // Display Ticket Information
    public String getTicketInfo(int i) {

        String route = String.format("%s -> %s", src, dest);

        return String.format("""
            +------------------------------------------------+
            |                 TRAVEL TICKET < %d >           |
            +------------------------------------------------+
            |                                                |
            |   Ticket ID : %-30s   |
            |   User ID   : %-30s   |
            |   Route     : %-30s   |
            |   Date      : %-30s   |
            |   Status    : %-30s   |
            |                                                |
            +------------------------------------------------+
            |   Have a safe and smooth journey!              |
            +------------------------------------------------+
            """, i, ticketId, userId, route, dateOfTravel, status);
    }
}

