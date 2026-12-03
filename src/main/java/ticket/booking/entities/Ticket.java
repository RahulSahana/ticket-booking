package ticket.booking.entities;

public class Ticket {

    private String userName;
    private int ticketId;
    private String src;
    private String dest;
    private String dateOfTravel;
    private Train train;
    private TicketStatus status;

    // Parameterized Constructor
    public Ticket(String userName, int ticketId, String src,
                  String dest, String dateOfTravel, Train train) {

        this.userName = userName;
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

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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
            |   User Name : %-30s   |
            |   Route     : %-30s   |
            |   Train     : %-30s   |
            |   Date      : %-30s   |
            |   Status    : %-30s   |
            |                                                |
            +------------------------------------------------+
            |   Have a safe and smooth journey!              |
            +------------------------------------------------+
            """, i, ticketId, userName, route,train.getTrainName() , dateOfTravel, status);
    }
}

