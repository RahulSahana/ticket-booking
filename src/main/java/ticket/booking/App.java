package ticket.booking;

import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.services.TrainService;
import ticket.booking.services.UserBookingService;
import ticket.booking.util.UserServiceUtil;

import java.io.IOException;
import java.util.*;

public class App {

    public static void main(String[] args) throws IOException {
        System.out.println("Running Train Ticket Booking System");
        Scanner scanner = new Scanner(System.in);
        int option = 0;
        UserBookingService userBookingService;
        try {
            userBookingService = new UserBookingService();
        } catch (IOException e) {
            System.out.println("There is something wrong Fuck you");
            e.printStackTrace();
            return;
        }
        while (option != 3) {
            System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
            System.out.println("Choose option");
            System.out.println("1. Sign up");
            System.out.println("2. Login");
            System.out.println("3. Exit the App");
            option = scanner.nextInt();
            switch (option) {
                case 1:
                    System.out.println("Enter the username to signup");
                    String nameToSignUp = scanner.next();
                    System.out.println("Enter the password to signup");
                    String passwordToSignUp = scanner.next();
                    User userToSignup = new User(
                            nameToSignUp,
                            passwordToSignUp,
                            UserServiceUtil.hashPassword(passwordToSignUp),
                            new ArrayList<>(),
                            UUID.randomUUID().toString()
                    );
                    userBookingService.signUp(userToSignup);
                    dashboard(userBookingService, userToSignup);
                    break;

                case 2:
                    System.out.println("Enter the username to Login");
                    String nameToLogin = scanner.next();
                    System.out.println("Enter the password to Login");
                    String passwordToLogin = scanner.next();
                    User userToLogin = new User();
                    userToLogin.setName(nameToLogin);
                    userToLogin.setPassword(passwordToLogin);

                    userBookingService = new UserBookingService(userToLogin);

                    if (userBookingService.login()) {
                        System.out.println("Login successful!");
                        User authenticatedUser = userBookingService.getAuthenticatedUser().orElse(userToLogin);
                        dashboard(userBookingService, authenticatedUser);
                    } else {
                        System.out.println("Invalid username or password!");
                    }
                    break;

                case 3:
                    System.out.println("App Terminated successfully!");
                    System.out.println("Thank you for using our service");
                    break;

                default:
                    System.out.println("Invalid option");
                    break;
            }
        }
    }

    public static void dashboard(UserBookingService userBookingService, User user) throws IOException {
        System.out.println("Running Train Ticket Booking System Dashboard");
        Scanner scanner = new Scanner(System.in);
        TrainService trainService = new TrainService();
        int op = 0;
        Optional<Train> trainSelectedForBooking = Optional.empty();
        String src = "", dest = "";
        String dateOfTravel = "";
        while (op != 5) {
            System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
            System.out.println("Choose option");
            System.out.println("1. Fetch Bookings");
            System.out.println("2. Search Trains");
            System.out.println("3. Book a Seat");
            System.out.println("4. Cancel my Booking");
            System.out.println("5. Log Out");
            op = scanner.nextInt();
            switch (op) {
                case 1:
                    System.out.println("Fetching your bookings");
                    printUserTickets(user);
                    break;

                case 2:
                    System.out.println("Type your source station");
                    src = scanner.next().trim().toLowerCase();
                    System.out.println("Type your destination station");
                    dest = scanner.next().trim().toLowerCase();
                    List<Train> trains = trainService.getTrains(src, dest);
                    System.out.println("Enter Date of Travel *format:dd/MM/yyyy");
                    dateOfTravel = scanner.next().trim();
                    System.out.println("--------------------------------------------------------------------------------");
                    System.out.printf("%-10s %-46s %-12s %-12s%n", "Train id", "Train name", "Src-time", "Dest-time");
                    System.out.println("--------------------------------------------------------------------------------");

                    for (Train t : trains) {
                        Map<String, String> stationTimes = t.getStationTimes();
                        String srcTime = stationTimes != null ? stationTimes.getOrDefault(src, "N/A") : "N/A";
                        String destTime = stationTimes != null ? stationTimes.getOrDefault(dest, "N/A") : "N/A";

                        System.out.printf("%-10s %-46s %-12s %-12s%n",
                                t.getTrainId(),
                                t.getTrainName(),
                                srcTime,
                                destTime);
                    }
                    System.out.println("--------------------------------------------------------------------------------");
                    System.out.println("Enter Train Id");
                    int st = scanner.nextInt();
                    trainSelectedForBooking = trainService.getTrainById(st);
                    break;

                case 3:
                    if (trainSelectedForBooking.isEmpty()) {
                        System.out.println("Please search and select a train first.");
                        break;
                    }
                    System.out.println("Select a seat out of these seats");
                    List<List<Integer>> seats = trainSelectedForBooking.get().getSeats();
                    trainService.printCoachSeats3x2(seats);
                    System.out.println("Select the seat by typing the row and column");
                    System.out.println("Enter the row");
                    int row = scanner.nextInt();
                    System.out.println("Enter the Seat");
                    int seat = scanner.nextInt();
                    System.out.println("Booking your seat....");
                    Boolean booked = userBookingService.bookTrainSeat(
                            user,
                            trainSelectedForBooking.get(),
                            row,
                            seat,
                            src,
                            dest,
                            dateOfTravel
                    );
                    if (Boolean.TRUE.equals(booked)) {
                        System.out.println("Booked! Enjoy your journey");
                    } else {
                        System.out.println("Can't book this seat");
                    }
                    break;

                case 4:
                    System.out.println("Ticket Cancellation Window");
                    System.out.println("Enter the Ticket Id to be Cancelled");
                    printUserTickets(user);
                    int tId = scanner.nextInt();
                    userBookingService.cancelBooking(tId);
                    break;

                case 5:
                    System.out.println("Logged out successfully!");
                    System.out.println("Thank you for using our service");
                    break;

                default:
                    System.out.println("There is no such option");
                    break;
            }
        }
    }

    private static void printUserTickets(User user) {
        List<Ticket> tickets = (user != null) ? user.getTicketsBooked() : null;
        if (tickets == null || tickets.isEmpty()) {
            System.out.println("No tickets booked");
            return;
        }
        for (Ticket ticket : tickets) {
            int id = ticket.getTicketId();
            System.out.println(ticket.getTicketInfo(id));
        }
    }
}