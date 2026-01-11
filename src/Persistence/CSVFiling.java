package Persistence;

import Vehicles.*;
import Vehicles.concrete.*;
import exceptions.InvalidOperationException;
import interfaces.*;

import java.io.*;
import java.util.*;

public class CSVFiling {


    // SAVE TO FILE (TABLE FORMAT)
    ///  this function is to save the fleet array to a csv File
    public static void saveToFile(List<Vehicle> fleet, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {

            // Header that sets the space for each column in the table and the heading of each of those columns
            writer.printf("%-10s %-10s %-25s %6s %10s %10s %15s %20s %-10s %-8s%n", "Type", "ID", "Model", "Speed", "Mileage", "Fuel", "Passengers", "Cargo", "Extra", "Maintenance");
            // line of = to separate the heading from the values
            writer.println("=".repeat(150));

            // Each Vehicle each accessed and parsed and assigned to the respective heading
            for (Vehicle v : fleet) {

                String type = v.getClass().getSimpleName();
                String id = v.getId();
                String model = v.getmodel();
                double speed = v.getmaxspeed();
                double mileage = v.getcurrentmileage();

                double fuel = (v instanceof FuelConsumable f) ? f.getfuellevel() : 0; // checks if it requires fuel

                String passengerInfo = (v instanceof PassengerCarrier p)
                        ? String.format("%d/%d", p.getcurrentpasssengers(), p.getpassengercapacity()) // give info on the passengers and has input like currentpassengers/ totalpassengers
                        : "-";

                String cargoInfo = (v instanceof CargoCarrier c)
                        ? String.format("%.1f/%.1fkg", c.getcurrentcargo(), c.getcargocapacity()) // give info on the passengers and has input like currentcargo/ totalcargo
                        : "-";

                String extra = "-";  // - if the value is not assigned
                if (v instanceof AirVehicle air) {
                    extra = String.format("%.0fm", air.getmaxaltitude()); // sets the max altitude
                } else if (v instanceof WaterVehicle water) {
                    extra = water.gethasSail() ? "Sail" : "NoSail"; //set if sip has sail or not
                }

                boolean maintenance = false;
                if (v instanceof Maintainable m) {
                    maintenance = m.needsmaintenance(); // sets the need of maintenance
                }

                // Data with strict spacing for each of the values that are stored
                writer.printf("%-10s %-10s %-25s %6.1f %10.1f %10.1f %15s %20s %-10s %-8s%n", type, id, model, speed, mileage, fuel, passengerInfo, cargoInfo, extra, maintenance ? "YES" : "NO");
            }

            System.out.println("Fleet saved successfully to: " + filename);

        } catch (IOException e) {
            System.out.println("Error saving fleet: " + e.getMessage());
        }
    }



    // LOAD FROM FILE
    /// this is the function that reads the csv file and trims it, the storing all values of the vehicle into a fleet array list
    public static List<Vehicle> loadFromFile(String filename) {
        List<Vehicle> fleet = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            boolean inData = false;   // to see if we are in the header or not

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                // Skip until after the header
                if (line.startsWith("Type")) {
                    inData = true;
                    continue;
                }
                if (!inData || line.isEmpty() || line.startsWith("=") || line.startsWith("-")) {
                    continue;
                }

                // Split by whitespace using the \\s+
                String[] parts = line.split("\\s+");
                if (parts.length < 10) {
                    System.out.println("Skipping malformed line: " + line);
                    continue;
                }
                ; // skip malformed lines

                try {
                    // Extract columns and sets each value stored in an index for the specific vehicle to a variable
                    String type = parts[0];
                    String id = parts[1];
                    String model = parts[2];
                    double maxSpeed = Double.parseDouble(parts[3]);
                    double mileage = Double.parseDouble(parts[4]);

                    // Fuel field — may be like "50.0L" or "-"
                    double fuelLevel = 0;
                    if (!parts[5].equals("-")) {
                        fuelLevel = Double.parseDouble(parts[5].replace("L", ""));
                    }

                    // Passenger field — may be like "3/5" or "-"
                    int currentPassengers = 0, passengerCapacity = 0;
                    if (!parts[6].equals("-") && parts[6].contains("/")) {
                        String[] pass = parts[6].split("/");
                        currentPassengers = Integer.parseInt(pass[0]);
                        passengerCapacity = Integer.parseInt(pass[1]);
                    }

                    // Cargo field — may be like "500.0/2000.0kg" or "-"
                    double currentCargo = 0, cargoCapacity = 0;
                    if (!parts[7].equals("-") && parts[7].contains("/")) {
                        String cargoPart = parts[7].replace("kg", "");
                        String[] cSplit = cargoPart.split("/");
                        currentCargo = Double.parseDouble(cSplit[0]);
                        cargoCapacity = Double.parseDouble(cSplit[1]);
                    }

                    // Sail or Altitude field — "Sail", "No", or "12000m"
                    boolean hasSail = false;
                    double altitude = 0;
                    if (parts[8].equalsIgnoreCase("Sail")) hasSail = true;
                    else if (parts[8].toLowerCase().contains("m")) {
                        altitude = Double.parseDouble(parts[8].replace("m", ""));
                    }

                    // Maintenance field — "YES" or "NO"
                    boolean needsMaint = parts[9].equalsIgnoreCase("YES");

                    // Create vehicle based on type
                    Vehicle v = null;
                    switch (type.toLowerCase()) {
                        case "car" -> v = new Car(id, model, maxSpeed);
                        case "truck" -> v = new Truck(id, model, maxSpeed);
                        case "bus" -> v = new Bus(id, model, maxSpeed);
                        case "airplane" -> v = new Airplane(id, model, maxSpeed, altitude);
                        case "cargoship" -> v = new CargoShip(id, model, maxSpeed, hasSail);
                        default -> {
                            System.out.println("Unknown vehicle type: " + type);
                            continue;
                        }
                    }

                    if (v == null) continue;
                    v.setCurrentMileage(mileage);


                    // Restore fuel
                    FuelConsumable f = (FuelConsumable) v;
                    if (fuelLevel > 0) f.refuel(fuelLevel);

                    // Restore passengers
                    if (v instanceof PassengerCarrier p) {
                        if (currentPassengers > 0) p.boardpassengers(currentPassengers);
                    }

                    // Restore cargo
                    if (v instanceof CargoCarrier c) {
                        if (currentCargo > 0) c.loadCargo(currentCargo);
                    }

                    // Restore maintenance status
                    if (v instanceof Maintainable m && needsMaint) {
                        m.schedulemaintenance();
                        v.resetMileageSinceMaintenance();
                    }
                    v.updatemileagesinceMaintenance(mileage%10000);
                    fleet.add(v);

                } catch (Exception ex) {
                    System.out.println("Error parsing line: " + line);
                    System.out.println("Reason: " + ex.getMessage());
                }
            }

            System.out.println("Fleet data loaded successfully from: " + filename);

        } catch (IOException e) {
            System.out.println("Error loading fleet: " + e.getMessage());
        }

        return fleet;
    }
}
