# Drone Flight Stability Analyzer

This project analyzes flight data collected from a CoDrone EDU to determine how stable a drone is during flight. Python is used to collect and save sensor data, while Java is used to calculate stability scores and rank flights using an AVL tree.

Sample flight data is included in the repository, allowing the program to be tested without a physical drone.

## Technologies Used

- Java
- Python
- CoDrone EDU
- AVL Tree
- CSV

## Features

- Flight data collection and analysis
- Velocity and acceleration estimation
- Flight stability calculations
- Failed flight detection
- Flight ranking using an AVL tree
- Automatic landing detection

## Running the Program

A Java Development Kit (JDK) must be installed.

Open a terminal in the project directory and run the following commands:

```
mkdir out
javac -d out *.java
java -cp out DroneAnalyzer
```

The program automatically reads the CSV files in the `data` folder, calculates their stability scores, and displays the results in order from most stable to least stable.

Additional CSV files with the same format can be placed in the `data` folder to compare multiple flights.

## Flight Demonstration

[View Flight Demonstration](demo/flight-demo.mp4)

## Collecting New Flight Data (Optional)

This step is only necessary if you have a CoDrone EDU and want to collect new flight data.

Python 3 and the CoDrone EDU library are required.

```
pip install codrone-edu
```

Connect the drone controller and run:

```
python DataCollection.py
```

New flight data is saved in the `data` folder. Existing CSV files will not be overwritten.
