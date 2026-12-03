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
        if (trainList == null) {
            trainList = loadTrains();
        }
    }

    public List<Train> loadTrains() throws IOException {
        File trains = new File(TRAIN_DB_PATH);
        if (!trains.exists() || trains.length() == 0) {
            return new ArrayList<>();
        }
        List<Train> loaded = objectMapper.readValue(trains, new TypeReference<List<Train>>() {});
        return loaded != null ? loaded : new ArrayList<>();
    }

    public void saveTrainListToFile() throws IOException {
        File file = new File(TRAIN_DB_PATH);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        objectMapper.writeValue(file, trainList);
    }

    public void updateTrainSeats(Train updatedTrain) throws IOException {
        if (updatedTrain == null || trainList == null) {
            return;
        }
        for (int i = 0; i < trainList.size(); i++) {
            if (trainList.get(i).getTrainId() == updatedTrain.getTrainId()) {
                trainList.get(i).setSeats(updatedTrain.getSeats());
                break;
            }
        }
        saveTrainListToFile();
    }

    public List<Train> getTrains(String src, String dest) {
        return trainList.stream().filter(train -> validTrain(train, src, dest)).collect(Collectors.toList());
    }

    public List<Train> getTrains() {
        return new ArrayList<>(trainList);
    }

    public Optional<Train> getTrainById(int trainId) {
        return trainList.stream()
                .filter(train -> train.getTrainId() == trainId)
                .findFirst();
    }

    public void printCoachSeats3x2(List<List<Integer>> seats) {
        System.out.println("\n================ COACH SEAT MAP (3-2) ================");
        System.out.println("Legend:  [ ] = Available    [X] = Booked");
        System.out.println("         --- LEFT (3) ---         --- RIGHT (2) ---");
        System.out.println("Row     S0      S1      S2     ||     S3          S4");
        System.out.println("------------------------------------------------------");

        for (int r = 0; r < seats.size(); r++) {
            List<Integer> rowSeats = seats.get(r);
            System.out.printf(" %-2d   ", r);

            for (int s = 0; s < rowSeats.size(); s++) {
                if (s == 3) {
                    System.out.print("  ||  ");
                }

                boolean isBooked = rowSeats.get(s) != null && rowSeats.get(s) == 1;
                String cell = isBooked ? "[X]" : "[ ]";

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
        if (train == null || source == null || destination == null) {
            return false;
        }
        List<String> stationOrder = train.getStations();
        if (stationOrder == null || stationOrder.isEmpty()) {
            return false;
        }

        String normalizedSource = source.trim().toLowerCase();
        String normalizedDest = destination.trim().toLowerCase();

        int sourceIndex = -1;
        int destinationIndex = -1;
        for (int i = 0; i < stationOrder.size(); i++) {
            String st = stationOrder.get(i);
            if (st == null) continue;
            String lowerSt = st.toLowerCase();
            if (lowerSt.equals(normalizedSource)) {
                sourceIndex = i;
            }
            if (lowerSt.equals(normalizedDest)) {
                destinationIndex = i;
            }
        }

        return sourceIndex != -1 && destinationIndex != -1 && sourceIndex < destinationIndex;
    }
}