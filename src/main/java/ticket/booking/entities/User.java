package ticket.booking.entities;

import java.util.List;

public class User {
    private String name;
    private String password;
    private String hashPassword;
    private static List<Ticket> ticketsBooked;
    private String userId;

    public User(String name) {
        this.name = name;
    }

    public User(String name, String password, String hashPassword, List<Ticket> ticketsBooked, String userId) {
        this.name = name;
        this.password = password;
        this.hashPassword = hashPassword;
        User.ticketsBooked = ticketsBooked;
        this.userId = userId;
    }

    public User() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getHashPassword() {
        return hashPassword;
    }

    public void setHashPassword(String hashPassword) {
        this.hashPassword = hashPassword;
    }

    public List<Ticket> getTicketsBooked() {
        return ticketsBooked;
    }

    public static void printTickets() {
        if (ticketsBooked.isEmpty()) System.out.println("No tickets booked");
        for (Ticket ticket : ticketsBooked) {
            int i=ticket.getTicketId();
            System.out.println(ticket.getTicketInfo(i));
        }
    }

    public  void setTicketsBooked(List<Ticket> ticketsBooked) {
        this.ticketsBooked = ticketsBooked;
    }

    public void setTicketBooked(Ticket ticket) {
        User.ticketsBooked.add(ticket);
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
