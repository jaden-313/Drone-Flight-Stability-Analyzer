import java.util.List;

public class StabilityCalculator {

    // Constants from the PDF
    private static final double GRAVITY = 9.81;
    private static final double A_NORM = 0.5;   // A
    private static final double G_NORM = 5.0;   // G
    private static final double W_A = 0.5;      // weight for accel
    private static final double W_OMEGA = 0.5;  // weight for gyro

    public static double[] computeStabilityAndComponents(DroneFlight df) {
        List<Double> times = df.getTimestamps();
        List<Double> speeds = df.getSpeeds();
        List<Double> pitches = df.getPitches();

        int n = times.size();
        if (n == 0 || speeds.size() != n || pitches.size() != n) {
            // fallback: return zero stability and zero RMS values
            return new double[]{0.0, 0.0, 0.0};
        }

        // Trim: remove first and last ~10% of samples
        int trim = Math.max(1, n / 10); // at least 1 sample trimmed if possible
        int start = trim;
        int end = n - trim; // exclusive

        if (end - start < 1) {
            // not enough data after trimming
            return new double[]{0.0, 0.0, 0.0};
        }

        // Compute accel-proxy (approx acceleration) as dv/dt absolute, and pitch rate (deg/s) absolute
        double sumAccSq = 0.0;
        double sumPitchRateSq = 0.0;
        int count = 0;

        for (int i = start; i < end; i++) {
            // use previous index for dv/dt if possible; if i==0 skip — but trimmed ensures i>0
            int prev = i - 1;
            double dt = times.get(i) - times.get(prev);
            if (dt <= 0) continue;

            double dv = speeds.get(i) - speeds.get(prev);
            double accelProxy = Math.abs(dv / dt); // m/s^2 approximation

            // pitch rate: compute minimal signed angle difference between pitches[i] and pitches[prev]
            double pitchDiff = shortestAngleDeg(pitches.get(i), pitches.get(prev));
            double pitchRate = Math.abs(pitchDiff / dt); // degrees per second

            sumAccSq += accelProxy * accelProxy;
            sumPitchRateSq += pitchRate * pitchRate;
            count++;
        }

        if (count == 0) {
            return new double[]{0.0, 0.0, 0.0};
        }

        double accelRMS = Math.sqrt(sumAccSq / count);
        double pitchRateRMS = Math.sqrt(sumPitchRateSq / count);

        // Normalize to [0,1] stability components per PDF formulas
        double sa = 1.0 - Math.min(accelRMS / A_NORM, 1.0);
        double sw = 1.0 - Math.min(pitchRateRMS / G_NORM, 1.0);

        double stability = W_A * sa + W_OMEGA * sw;

        // Clamp stability to [0,1] just in case
        if (stability < 0) stability = 0;
        if (stability > 1) stability = 1;

        return new double[]{stability, accelRMS, pitchRateRMS};
    }

    // shortest angular difference in degrees between a and b (result in [-180,180])
    private static double shortestAngleDeg(double a, double b) {
        double diff = a - b;
        // normalize to [-180,180)
        diff = ((diff + 540.0) % 360.0) - 180.0;
        return diff;
    }
}
