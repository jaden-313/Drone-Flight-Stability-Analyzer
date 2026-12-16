public class FlightData {
    private final String fileName;
    private final double stability;
    private final long insertOrder;
    private final double accelRMS;
    private final double pitchRateRMS;

    public FlightData(String fileName, double stability, long insertOrder, double accelRMS, double pitchRateRMS) {
        this.fileName = fileName;
        this.stability = stability;
        this.insertOrder = insertOrder;
        this.accelRMS = accelRMS;
        this.pitchRateRMS = pitchRateRMS;
    }

    public String getFileName() { return fileName; }
    public double getStability() { return stability; }
    public long getInsertOrder() { return insertOrder; }
    public double getAccelRMS() { return accelRMS; }
    public double getPitchRateRMS() { return pitchRateRMS; }

    @Override
    public String toString() {
        return String.format("%-30s | Stability: %.6f | accelRMS: %.6f | pitchRateRMS: %.6f | ord=%d",
                fileName, stability, accelRMS, pitchRateRMS, insertOrder);
    }
}
