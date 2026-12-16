import java.io.File;
import java.io.IOException;
import java.util.List;

public class DroneAnalyzer {

    public static void main(String[] args) {
        System.out.println("=== Drone Flight Stability Analyzer (AVL Tree Sort) ===");

        String folderPath = args.length > 0 ? args[0] : "data";
        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            System.out.println("Error: folder not found -> " + folderPath);
            return;
        }

        File[] files = folder.listFiles((d, name) -> name.toLowerCase().endsWith(".csv"));
        if (files == null || files.length == 0) {
            System.out.println("No CSV files found in: " + folderPath);
            return;
        }

        //AVLTree use
        AVLTree tree = new AVLTree();
        long insertCounter = 0L;

        for (File f : files) {
            try {
                DroneFlight df = new DroneFlight(f.getAbsolutePath());
                df.loadData();

                if (df.isFailedFlight()) {
                    System.out.printf("Skipping (failed flight): %s%n", f.getName());
                    continue;
                }

                double[] res = StabilityCalculator.computeStabilityAndComponents(df);
                double stability = res[0];
                double accelRMS = res[1];
                double pitchRateRMS = res[2];

                FlightData fd = new FlightData(f.getName(), stability, insertCounter++, accelRMS, pitchRateRMS);

                // Insert into AVL Tree
                tree.insert(fd);

                System.out.printf("Loaded %-30s | Stability: %.6f | accelRMS: %.6f | pitchRateRMS: %.6f | ord=%d%n",
                        f.getName(), stability, accelRMS, pitchRateRMS, fd.getInsertOrder());

            } catch (IOException e) {
                System.out.println("Error reading file " + f.getName() + " -> " + e.getMessage());
            } catch (Exception ex) {
                System.out.println("Unexpected error processing " + f.getName() + " -> " + ex.getMessage());
            }
        }

        System.out.println("\n=== Ranked Flights (most stable first) ===");

        // Get sorted list from AVL Tree
        List<FlightData> sortedFlights = tree.getSortedList();

        int rank = 1;
        for (FlightData fd : sortedFlights) {
            System.out.printf("%2d) %s%n", rank++, fd.toString());
        }

        System.out.println("\nAnalysis complete.");
    }
}
