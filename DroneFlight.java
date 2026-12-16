import java.io.*;
import java.nio.file.*;
import java.util.*;

public class DroneFlight {

    private final String fileName; // String that directs what csv file we want to open
    private final List<Double> timestamps = new ArrayList<>(); // Time in seconds
    private final List<Double> altitudes_m = new ArrayList<>(); // Altitude
    private final List<Double> speeds = new ArrayList<>(); // Estimated speed
    private final List<Double> pitches = new ArrayList<>(); // Pitch in degrees

    // Drone flight constructor
    public DroneFlight(String fileName) {
        this.fileName = fileName;
    }

    public void loadData() throws IOException { // Loads the csv file
        List<String> lines = Files.readAllLines(Paths.get(fileName)); // Reads all of the lines at once

        if (lines.size() <= 1) { // If empty or a header
            System.out.println("No valid data in " + fileName);
            return;
        }

        List<Double> axList = new ArrayList<>(); // Acceleration x
        List<Double> ayList = new ArrayList<>(); // Acceleration y
        List<Double> timeList = new ArrayList<>(); // Time series we parse first

        for (int i = 1; i < lines.size(); i++) { // Go through each flight data row
            String[] parts = lines.get(i).split(","); // Split columns with a comma

            if (parts.length < 6) // Not enough columns to use when less than 6
            {
                continue;
            }

            try {
                double t = Double.parseDouble(parts[0].trim()); // Time in seconds
                double alt = Double.parseDouble(parts[1].trim()) * 0.01; // Convert cm to meters
                double ax = Double.parseDouble(parts[2].trim()) * 0.1; // Convert raw acceleration to m/s^2
                double ay = Double.parseDouble(parts[3].trim()) * 0.1; // Convert raw acceleration to m/s^2
                double pitch = Double.parseDouble(parts[5].trim()); // Pitch in degrees

                if (!timeList.isEmpty() && t <= timeList.get(timeList.size() - 1)) {
                    continue;
                }

                timeList.add(t); // Save time
                axList.add(ax); // Save acceleration x
                ayList.add(ay); // Save acceleration y
                altitudes_m.add(alt); // Saves altitude
                pitches.add(pitch); // Save pitch
            }

            catch (NumberFormatException e) {
                System.out.println("Bad data: " + lines.get(i)); //Prints bad data
            }
        }

        if (timeList.isEmpty()) // If the time list is empty
        {
            return;
        }

        timestamps.addAll(timeList); // Saves timestamps

        double biasAx = 0, biasAy = 0;
        int biasCount = 0;

        // Using the first second to figure out how wrong the accel is
        for (int i = 0; i < timeList.size(); i++) {

            if (timeList.get(i) - timeList.get(0) <= 1.0) { // Within 1 second
                biasAx += axList.get(i); // Add acceleration x
                biasAy += ayList.get(i); // Add acceleration y
                biasCount++; // Counting how many are added
            }

            else
            {
                break; // Stop after 1 second, collecting information as normal
            }
        }

        if (biasCount > 0) {
            biasAx /= biasCount; // Average x bias
            biasAy /= biasCount; // Average y bias
        }

        double vx = 0, vy = 0;
        speeds.clear();
        speeds.add(0.0); // Starts speed at 0

        for (int i = 1; i < timeList.size(); i++) {
            double dt = timeList.get(i) - timeList.get(i - 1); // Delta time, change in time difference
            if (dt <= 0) // Skip if no time passed
            {
                continue;
            }

            double ax = axList.get(i) - biasAx; // Fixed acceleration x (subtracting the offset)
            double ay = ayList.get(i) - biasAy; // Fixed acceleration y (subtracting the offset)

            // Using acceleration and time to update and calculate velocity
            vx += 0.5 * (ax + (axList.get(i - 1) - biasAx)) * dt;
            vy += 0.5 * (ay + (ayList.get(i - 1) - biasAy)) * dt;

            double speed = Math.sqrt(vx * vx + vy * vy); // Speed at this moment
            speeds.add(speed); // Stores speed
        }

        // Smooth speed with a small moving average
        int window = 5; // Take 5 speed samples and average them
        if (speeds.size() > window) {

            List<Double> smooth = new ArrayList<>(); // Smooth output

            for (int i = 0; i < speeds.size(); i++) {
                int start = Math.max(0, i - window + 1); // Start of the window
                double sum = 0;

                for (int j = start; j <= i; j++)
                {
                    sum += speeds.get(j); // Sums the speed in window
                }
                smooth.add(sum / (i - start + 1)); // The window average
            }

            speeds.clear(); // Clearing speeds
            speeds.addAll(smooth); // Replacing speed with smooth speed
        }
    }

    public boolean isFailedFlight() {
        // Check whether the drone reached a valid flight altitude
        return altitudes_m.stream().noneMatch(a -> a >= 0.20 && a <= 1.50);
    }

    // Getters
    public List<Double> getTimestamps() {
        return timestamps;
    }

    public List<Double> getAltitudes_m() {
        return altitudes_m;
    }

    public List<Double> getSpeeds() {
        return speeds;
    }

    public List<Double> getPitches() {
        return pitches;
    }

    public String getFileName() {
        return fileName;
    }
}
