package ticket.booking.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class UserBookingService {
    private User user;
    private List<User> userList;
    private static final String USERS_PATH = "../localDb/user.json";
    private ObjectMapper objectMapper = new ObjectMapper();

    public List<User> loadUsers() throws IOException {
        File users = new File(USERS_PATH);
        return objectMapper.readValue(users, new TypeReference<List<User>>() {});
    }

    public UserBookingService(User user) throws IOException {
        this.user = user;
        userList = loadUsers();
    }

    public UserBookingService() throws IOException {
        loadUsers();
    }

    public Boolean login() {
        Optional<User> foundUser = userList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user1.getPassword(), user1.getHashPassword());
        }).findFirst();
        return foundUser.isPresent();
    }

    public Boolean signUp(User user1) {
        try {
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        }
        catch (IOException e) {
            return Boolean.FALSE;
        }
    }

    private void saveUserListToFile() throws IOException {
        File file = new File(USERS_PATH);
        objectMapper.writeValue(file, userList);
    }


    public Boolean bookTrainSeat(Train train, int row, int seat, String src, String dest) {
        List<List<Integer>> seats = train.getSeats();
        if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.size()) {
            if (seats.get(row).get(seat) == 0) {
                seats.get(row).set(seat, 1);
                train.setSeats(seats);
                return Boolean.TRUE; // seat booked successfully
            }else {
                return Boolean.FALSE; // seat already booked
            }
        }else {
            return Boolean.FALSE; // Invalid seat matrix
        }
    }


    public void cancelBooking(int tId) {
        Ticket ticket = new Ticket();
        ticket = user.getTicketsBooked().get(tId);
        ticket.cancelTicket();
    }
}
