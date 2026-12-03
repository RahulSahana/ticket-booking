package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Train;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class TrainService {
    private static List<Train> trainList;
    private ObjectMapper objectMapper = new ObjectMapper();
    private static final String TRAIN_DB_PATH = "src/main/java/ticket/booking/localDb/train.json";

    public TrainService() throws IOException {
        File trains = new File(TRAIN_DB_PATH);
        trainList = objectMapper.readValue(trains, new TypeReference<List<Train>>() {});
    }

    public List<Train> getTrains(String src, String dest) {
        return trainList.stream().filter(train -> validTrain(train, src, dest)).collect(Collectors.toList());
    }

    // Get all available trains
    public List<Train> getTrains() {
        return new ArrayList<>(trainList);
    }

    // Get a specific train using its trainId
    public Optional<Train> getTrainById(int trainId) {
        return trainList.stream()
                .filter(train -> train.getTrainId() == (trainId))
                .findFirst();
    }

    public  void printCoachSeats3x2(List<List<Integer>> seats) {
        System.out.println("\n================ COACH SEAT MAP (3-2) ================");
        System.out.println("Legend:  [ ] = Available    [X] = Booked");
        System.out.println("         --- LEFT (3) ---         --- RIGHT (2) ---");
        System.out.println("Row     S0      S1      S2     ||     S3          S4");
        System.out.println("------------------------------------------------------");

        for (int r = 0; r < seats.size(); r++) {
            List<Integer> rowSeats = seats.get(r);
            System.out.printf(" %-2d   ", r);

            for (int s = 0; s < rowSeats.size(); s++) {
                // Insert aisle separator after the 3-seat side (index 2)
                if (s == 3) {
                    System.out.print("  ||  ");
                }

                boolean isBooked = rowSeats.get(s) != null && rowSeats.get(s) == 1;
                String cell = isBooked ? "[X]" : "[ ]";

                // Extra spacing on the 2-seat side so both blocks align cleanly
                if (s < 3) {
                    System.out.printf("%-8s", cell);
                } else {
                    System.out.printf("%-12s", cell);
                }
            }
            System.out.println();
        }
        System.out.println("======================================================\n");
    }

    private boolean validTrain(Train train, String source, String destination) {
        List<String> stationOrder = train.getStations();

        int sourceIndex = stationOrder.indexOf(source.toLowerCase());
        int destinationIndex = stationOrder.indexOf(destination.toLowerCase());

        return sourceIndex != -1 && destinationIndex != -1 && sourceIndex < destinationIndex;
    }
}
