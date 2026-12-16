from pathlib import Path
from codrone_edu.drone import *
import time, csv, statistics

#CONNECT TO DRONE
drone = Drone()
drone.pair()

print("Connected to drone")
print("Data collection will start in 2 seconds...")
time.sleep(2)

#DATA ARRAYS
timestamps = []
altitudes = []
ax_list = []
ay_list = []
az_list = []
pitches = []

start_time = time.time()

#Landing detection parameters
LAND_THRESHOLD_CM = 8
LAND_STABLE_TIME = 1.5
land_start = None
has_taken_off = False

print("Collecting data… press Ctrl+C to stop OR land for 1.5 seconds.")

#DATA COLLECTION LOOP
try:
    while True:
        now = time.time()
        t = now - start_time

        #SENSOR READS
        try:
            alt_cm = drone.get_height("cm")
            ax = drone.get_accel_x()
            ay = drone.get_accel_y()
            az = drone.get_accel_z()
            pitch = drone.get_angle_y()
        except Exception:
            print("[WARN] Sensor read failed, skipping sample.")
            land_start = None
            time.sleep(0.2)
            continue

        #RECORD DATA
        timestamps.append(t)
        altitudes.append(alt_cm)
        ax_list.append(ax)
        ay_list.append(ay)
        az_list.append(az)
        pitches.append(pitch)

        print(f"{t:.2f}s | Alt(cm): {alt_cm:.1f} | "
              f"Ax:{ax:.2f} Ay:{ay:.2f} Az:{az:.2f} | Pitch:{pitch:.2f}")

        #LANDING DETECTION
        if 20 <= alt_cm <= 150:
            has_taken_off = True

        if has_taken_off and 0 < alt_cm < LAND_THRESHOLD_CM:
            if land_start is None:
                land_start = now
            elif (now - land_start) >= LAND_STABLE_TIME:
                print("\nDetected stable landing. Stopping data collection…")
                break
        else:
            land_start = None

        time.sleep(0.2)

except KeyboardInterrupt:
    print("\nManual stop detected (Ctrl+C).")

#SAVE AS CSV FILE
finally:
    fileName = input("Choose CSV filename: ")
    if not fileName.lower().endswith(".csv"):
        fileName += ".csv"

    data_dir = Path(__file__).resolve().parent / "data"
    data_dir.mkdir(exist_ok=True)
    fileName = data_dir / Path(fileName).name

    while fileName.exists():
        newName = input("File already exists. Choose another CSV filename: ")
        if not newName.lower().endswith(".csv"):
            newName += ".csv"
        fileName = data_dir / Path(newName).name

    with open(fileName, "x", newline="") as f:
        writer = csv.writer(f)
        writer.writerow([
            "time_s", "altitude_cm",
            "Ax_raw", "Ay_raw", "Az_raw",
            "pitch_deg"
        ])
        writer.writerows(zip(
            timestamps, altitudes,
            ax_list, ay_list, az_list,
            pitches
        ))

    if len(timestamps) > 1:
        flight_time = timestamps[-1] - timestamps[0]
        pitch_var = statistics.variance(pitches) if len(pitches) > 1 else 0

        print("\nFlight Summary:")
        print(f"Flight Time: {flight_time:.2f} seconds")
        print(f"Pitch Variance: {pitch_var:.4f}")

    drone.close()
    print("Drone connection closed.")
