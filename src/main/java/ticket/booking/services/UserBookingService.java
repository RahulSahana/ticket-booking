package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Ticket;
import ticket.booking.entities.TicketStatus;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class UserBookingService {
    private User user;
    private List<User> userList = new ArrayList<>();
    private static final String USERS_PATH = "src/main/java/ticket/booking/localDb/user.json";
    private ObjectMapper objectMapper = new ObjectMapper();

    public List<User> loadUsers() throws IOException {
        File users = new File(USERS_PATH);

        if (!users.exists() || users.length() == 0) {
            return new ArrayList<>();
        }

        List<User> usersFromFile = objectMapper.readValue(
                users,
                new TypeReference<List<User>>() {}
        );

        return usersFromFile != null
                ? usersFromFile
                : new ArrayList<>();
    }

    public UserBookingService(User user) throws IOException {
        this.user = user;
        this.userList = loadUsers();
    }

    public UserBookingService() throws IOException {
        this.userList = loadUsers();
    }

    public Optional<User> getAuthenticatedUser() {
        if (user == null || user.getName() == null || user.getPassword() == null) {
            return Optional.empty();
        }
        return userList.stream()
                .filter(u -> u.getName().equals(user.getName())
                        && UserServiceUtil.checkPassword(user.getPassword(), u.getHashPassword()))
                .findFirst();
    }

    public Boolean login() {
        Optional<User> foundUser = getAuthenticatedUser();
        foundUser.ifPresent(matched -> this.user = matched);
        return foundUser.isPresent();
    }

    public Boolean signUp(User user1) {
        try {
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        } catch (IOException e) {
            return Boolean.FALSE;
        }
    }

    private void saveUserListToFile() throws IOException {
        File file = new File(USERS_PATH);

        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        objectMapper.writeValue(file, userList);
    }

    public Boolean bookTrainSeat(User user1, Train train, int row, int seat, String src, String dest, String dateOfTravel) {
        if (train == null || train.getSeats() == null) {
            return Boolean.FALSE;
        }
        List<List<Integer>> seats = train.getSeats();
        if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
            if (seats.get(row).get(seat) == 0) {
                seats.get(row).set(seat, 1);
                train.setSeats(seats);
                User targetUser = userList.stream()
                        .filter(u -> u.getName().equals(user1.getName()))
                        .findFirst()
                        .orElse(user1);
                addTicket(targetUser, train, row, seat, src, dest, dateOfTravel);
                try {
                    new TrainService().updateTrainSeats(train);
                    saveUserListToFile();
                } catch (IOException e) {
                    seats.get(row).set(seat, 0);
                    return Boolean.FALSE;
                }
                return Boolean.TRUE;
            } else {
                return Boolean.FALSE;
            }
        } else {
            return Boolean.FALSE;
        }
    }

    public void addTicket(User user1, Train train, int row, int seat, String src, String dest, String dateOfTravel) {
        Ticket ticket = new Ticket();
        int nextId = (user1.getTicketsBooked() == null) ? 0 : user1.getTicketsBooked().size();
        ticket.setTicketId(nextId);
        ticket.setUserName(user1.getName());
        ticket.setSrc(src);
        ticket.setDest(dest);
        ticket.setDateOfTravel(dateOfTravel);
        ticket.setTrain(train);
        ticket.setRow(row);
        ticket.setSeat(seat);
        ticket.setStatus(TicketStatus.ACTIVE);
        user1.setTicketBooked(ticket);
    }

    public void cancelBooking(int tId) {
        if (user == null || user.getTicketsBooked() == null) {
            return;
        }
        for (Ticket ticket : user.getTicketsBooked()) {
            if (ticket.getTicketId() == tId) {
                if (ticket.getStatus() == TicketStatus.ACTIVE) {
                    ticket.cancelTicket();
                    releaseSeatForTicket(ticket);
                    System.out.println("Ticket has been cancelled successfully");
                    try {
                        saveUserListToFile();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                break;
            }
        }
    }

    private void releaseSeatForTicket(Ticket ticket) {
        if (ticket == null || ticket.getTrain() == null) {
            return;
        }
        try {
            TrainService trainService = new TrainService();
            Optional<Train> matchedTrainOpt = trainService.getTrainById(ticket.getTrain().getTrainId());
            if (matchedTrainOpt.isEmpty()) {
                return;
            }
            Train matchedTrain = matchedTrainOpt.get();
            List<List<Integer>> seats = matchedTrain.getSeats();
            int r = ticket.getRow();
            int s = ticket.getSeat();
            if (seats != null && r >= 0 && r < seats.size() && s >= 0 && s < seats.get(r).size()) {
                seats.get(r).set(s, 0);
                matchedTrain.setSeats(seats);
                if (ticket.getTrain().getSeats() != null
                        && r < ticket.getTrain().getSeats().size()
                        && s < ticket.getTrain().getSeats().get(r).size()) {
                    ticket.getTrain().getSeats().get(r).set(s, 0);
                }
                trainService.updateTrainSeats(matchedTrain);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}