package app;

import DashBoard.HighwayManagerWindow;
import Manager.FleetManager;
import Vehicles.*;
import Vehicles.concrete.*;
import exceptions.InvalidOperationException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final FleetManager fleetManager = new FleetManager();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            displayMainMenu();
            try {
                String choiceInput = scanner.nextLine().trim();
                if (choiceInput.isEmpty()) continue;

                int choice = Integer.parseInt(choiceInput);
                handleMainChoice(choice);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (RuntimeException e) {
                if (!"exit_option".equals(e.getMessage()))
                    System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void displayMainMenu() {
        System.out.println("\n==================================");
        System.out.println("        FLEET MANAGEMENT SYSTEM");
        System.out.println("==================================");
        System.out.println("1. Add Vehicle");
        System.out.println("2. Remove Vehicle");
        System.out.println("3. Journey Functions");
        System.out.println("4. Maintenance Functions");
        System.out.println("5. Search by Vehicle Type");
        System.out.println("6. Sorting Functions");
        System.out.println("7. Generating Functions");
        System.out.println("8. Embarking and Disembarking Functions");
        System.out.println("9. Generate Report");
        System.out.println("10. Save Fleet");
        System.out.println("11. Load Fleet");
        System.out.println("0. Exit");
        System.out.print("Enter your choice (0–11): ");
    }

    private static void handleMainChoice(int choice) {
        switch (choice) {
            case 1 -> addVehicle();
            case 2 -> removeVehicle();
            case 3 -> journeyFunctions();
            case 4 -> maintenanceFunctions();
            case 5 -> searchByType();
            case 6 -> sortFleet();
            case 7 -> generatingFunctions();
            case 8 -> passengerCargoFunctions();
            case 9 -> {
                System.out.println(fleetManager.generateReport());
                fleetManager.displayFastestAndSlowest();
            }
            case 10 -> saveFleet();
            case 11 -> loadFleet();
            case 0 -> {
                System.out.println("Exiting Fleet Management System. Goodbye!");
                System.exit(0);
            }
            default -> System.out.println("Invalid option, please try again.");
        }
    }
    //------------------------------------------------------------------------------------------------------------------
    /// prompt function is a function that allows the user to exit the current running option and choose another one if
    /// they have selected the wrong option
    private static String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("Returning to main menu...");
            throw new RuntimeException("exit_option");
        }
        return input;
    }


    // 1. ADD/REMOVE VEHICLE
    //------------------------------------------------------------------------------------------------------------------
    ///  addVehicle function takes care of adding a new vehicle in an existing or new fleet by user prompted inputs,
    /// checking any and all input parameters and error handling repectively for each vehicle type
    private static void addVehicle() {
        try {
            System.out.println("\n--- ADD VEHICLE ---");
            System.out.println("Types: 1. Car  2. Truck  3. Bus  4. Airplane  5. CargoShip");

            int type = Integer.parseInt(prompt("Enter type (1–5): "));
            String id = prompt("Enter vehicle ID (press ENTER to cancel): ");
            String model = prompt("Enter model name: ");
            double maxSpeed = Double.parseDouble(prompt("Enter max speed (km/h): "));

            Vehicle vehicle = null;

            switch (type) {
                case 1 -> vehicle = new Car(id, model, maxSpeed);
                case 2 -> vehicle = new Truck(id, model, maxSpeed);
                case 3 -> vehicle = new Bus(id, model, maxSpeed);
                case 4 -> {
                    double maxAltitude = Double.parseDouble(prompt("Enter max altitude (m): "));
                    vehicle = new Airplane(id, model, maxSpeed, maxAltitude);
                }
                case 5 -> {
                    boolean hasSail = Boolean.parseBoolean(prompt("Does it have a sail? (true/false): "));
                    vehicle = new CargoShip(id, model, maxSpeed, hasSail);
                }
                default -> {
                    System.out.println("Invalid type.");
                    return;
                }
            }

            fleetManager.addVehicle(vehicle);
            System.out.println("Vehicle added successfully.");

        } catch (InvalidOperationException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered.");
        } catch (RuntimeException e) {
            if (!"exit_option".equals(e.getMessage())) throw e;
        }
    }
    /// removeVehicle function removes a vehicle from the fleet using the vehicle ID that is inputted by the user
    private static void removeVehicle() {
        try {
            String id = prompt("Enter vehicle ID to remove (press ENTER to cancel): ");
            fleetManager.removeVehicle(id);
            System.out.println("Vehicle removed successfully.");
        } catch (InvalidOperationException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (RuntimeException e) {
            if (!"exit_option".equals(e.getMessage())) throw e;
        }
    }


    // 3. JOURNEY FUNCTIONS
    /// journeyFunctions is function called when the user want to perform function that re related to movement. It handles:
    /// starting journey for all the vehicles, using fleet's start journey and handles any errors that might take place
    /// the fuel consumption for the distance that the vehicles have covered, using fleet's fuel consumption
    //------------------------------------------------------------------------------------------------------------------
    private static void journeyFunctions() {
        System.out.println("\n--- JOURNEY FUNCTIONS ---");
        System.out.println("1. Start journey for all vehicles");
        System.out.println("2. Start journey for a specific vehicle");
        System.out.println("3. Refuel all vehicles");
        System.out.println("4. Refuel a specific vehicle");
        System.out.println("5. Estimate total fuel consumption");
        System.out.println("6. Display Highway manager dashboard");
        System.out.print("Enter choice (1–6 or press Enter to go back): ");

        String choiceInput = scanner.nextLine().trim();
        if (choiceInput.isEmpty()) return;

        try {
            int choice = Integer.parseInt(choiceInput);
            switch (choice) {
                case 1 -> {
                    String distStr = prompt("Enter journey distance (km): ");
                    if (distStr == null) return;
                    double distance = Double.parseDouble(distStr);
                    fleetManager.startAllJourneys(distance);
                }

                case 2 -> {
                    String id = prompt("Enter Vehicle ID: ");
                    if (id == null) return;
                    String distStr = prompt("Enter journey distance (km): ");
                    if (distStr == null) return;
                    double distance = Double.parseDouble(distStr);
                    fleetManager.startJourneyForOne(id, distance);
                }

                case 3 -> {
                    String amtStr = prompt("Enter fuel amount to add to all vehicles (L): ");
                    if (amtStr == null) return;
                    double amount = Double.parseDouble(amtStr);
                    fleetManager.refuelAll(amount);
                }

                case 4 -> {
                    String id = prompt("Enter Vehicle ID: ");
                    if (id == null) return;
                    String amtStr = prompt("Enter amount of fuel to add (L): ");
                    if (amtStr == null) return;
                    double amount = Double.parseDouble(amtStr);
                    fleetManager.refuelById(id, amount);
                }

                case 5 -> {
                    String distStr = prompt("Enter journey distance (km): ");
                    if (distStr == null) return;
                    double distance = Double.parseDouble(distStr);
                    fleetManager.getTotalFuelConsumption(distance);
                }

                case 6 -> {
                    new HighwayManagerWindow(fleetManager);
                }
                default -> System.out.println("Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }




    // 4. MAINTENANCE FUNCTIONS
    /// the maintenance functions are all the functions that are related to maintaining a vehicle. It handles:
    /// perform maintenance on all vehicles, using fleet's perform maintenance
    /// show vehicles that need mainatenance using fleet's function
    /// schedule maintenance for a specific vehicle using the ID
    //------------------------------------------------------------------------------------------------------------------
    private static void maintenanceFunctions() {
        System.out.println("\n--- MAINTENANCE FUNCTIONS ---");
        System.out.println("1. Perform maintenance on all vehicles");
        System.out.println("2. Show vehicles needing maintenance");
        System.out.println("3. Schedule maintenance for a specific vehicle");

        try {
            int choice = Integer.parseInt(prompt("Enter choice (1–3): "));
            switch (choice) {
                case 1 -> fleetManager.maintainAll();
                case 2 -> {
                    List<Vehicle> needing = fleetManager.getVehiclesNeedingMaintenance();
                    if (needing.isEmpty()) System.out.println("No vehicles need maintenance.");
                    else needing.forEach(Vehicle::displayInfo);
                }
                case 3 -> {
                    String id = prompt("Enter vehicle ID to schedule maintenance: ");
                    fleetManager.scheduleMaintenanceById(id);
                }
                default -> System.out.println("Invalid choice.");
            }
        } catch (RuntimeException e) {
            if (!"exit_option".equals(e.getMessage())) throw e;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    // 5. SEARCH BY TYPE
    //------------------------------------------------------------------------------------------------------------------
    /// this is the simple functions that searches and prints all the vehicles that are the same type as the user input
    private static void searchByType() {
        System.out.println("\nSearch Types:");
        System.out.println("1. Car  2. Truck  3. Bus  4. Airplane  5. CargoShip");
        try {
            int choice = Integer.parseInt(prompt("Enter type (1–5): "));
            Class<?> searchClass = switch (choice) {
                case 1 -> Car.class;
                case 2 -> Truck.class;
                case 3 -> Bus.class;
                case 4 -> Airplane.class;
                case 5 -> CargoShip.class;
                default -> null;
            };

            if (searchClass == null) {
                System.out.println("Invalid option.");
                return;
            }

            List<Vehicle> results = fleetManager.searchByType(searchClass);
            if (results.isEmpty()) System.out.println("No vehicles found of this type.");
            else results.forEach(Vehicle::displayInfo);

        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        } catch (RuntimeException e) {
            if (!"exit_option".equals(e.getMessage())) throw e;
        }
    }


    // 6. SORTING FUNCTIONS
    /// the sortFleet() functions handles all the functions that are related to sorting the fleet. It handles;
    /// sorting the fleet by Fuel Efficiency
    /// sorting the fleet by speed
    /// sorting the fleet by model
    //------------------------------------------------------------------------------------------------------------------
    private static void sortFleet() {
        try {
            System.out.println("\n--- SORTING OPTIONS ---");
            System.out.println("1. By Fuel Efficiency");
            System.out.println("2. By Max Speed");
            System.out.println("3. By Model (Alphabetical)");
            int factor = Integer.parseInt(prompt("Enter choice (1–3): "));

            switch (factor) {
                case 1 -> fleetManager.sortFleetByEfficiency();
                case 2 -> fleetManager.sortFleetBySpeed();
                case 3 -> fleetManager.sortFleetByModel();
                default -> System.out.println("Invalid number entered.");
            }

            for (Vehicle v : fleetManager.getFleet()) {
                System.out.printf("%s (ID: %s) → Efficiency: %.2f km/l%n",
                        v.getClass().getSimpleName(), v.getId(), v.calculateFuelEfficienecy());
            }
        } catch (RuntimeException e) {
            if (!"exit_option".equals(e.getMessage())) throw e;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    // 7. GENERATING FUNCTIONS
    ///  these are all the functions that are related to generating. IT includes:
    /// displaying the fastest and the slowest vehicles
    /// showing the unique model in the current fleet
    /// showing the sorted models in the current fleet
    //------------------------------------------------------------------------------------------------------------------
    private static void generatingFunctions() {
        System.out.println("\n--- GENERATING FUNCTIONS ---");
        System.out.println("1. Display fastest and slowest vehicles");
        System.out.println("2. Show unique models");
        System.out.println("3. Show sorted models");
        System.out.print("Enter choice (1–3): ");

        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            switch (choice) {
                case 1 -> fleetManager.displayFastestAndSlowest();
                case 2 -> {
                    System.out.println("\n--- UNIQUE MODELS ---");
                    fleetManager.getUniqueModels().forEach(model -> System.out.println("- " + model));
                }
                case 3 -> {
                    System.out.println("\n--- SORTED MODELS ---");
                    fleetManager.getSortedModels().forEach(model -> System.out.println("- " + model));
                }
                default -> System.out.println("Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        } catch (RuntimeException e) {
            if (!"exit_option".equals(e.getMessage())) throw e;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    // 8. PASSENGER / CARGO FUNCTIONS
    ///  these are all the functions that are related to passengers or cargo
    /// It allows you to either board or unboard cargo
    /// It also allows you to embark and disembark passengers
    //------------------------------------------------------------------------------------------------------------------
    private static void passengerCargoFunctions() {
        System.out.println("\n--- PASSENGER AND CARGO FUNCTIONS ---");
        System.out.println("1. Board Passengers");
        System.out.println("2. Disembark Passengers");
        System.out.println("3. Load Cargo");
        System.out.println("4. Unload Cargo");
        System.out.print("Enter your choice (1–4): ");

        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            switch (choice) {
                case 1 -> {
                    String id = prompt("Enter vehicle ID to board passengers (press ENTER to cancel): ");
                    Vehicle v = getVehicleById(id);
                    if (v instanceof interfaces.PassengerCarrier passengerVehicle) {
                        int count = Integer.parseInt(prompt("Enter number of passengers to board: "));
                        passengerVehicle.boardpassengers(count);
                        System.out.println(count + " passengers boarded successfully.");
                    } else {
                        System.out.println("This vehicle cannot carry passengers.");
                    }
                }

                case 2 -> {
                    String id = prompt("Enter vehicle ID to disembark passengers (press ENTER to cancel): ");
                    Vehicle v = getVehicleById(id);
                    if (v instanceof interfaces.PassengerCarrier passengerVehicle) {
                        int count = Integer.parseInt(prompt("Enter number of passengers to disembark: "));
                        passengerVehicle.disembarkpassengers(count);
                        System.out.println(count + " passengers disembarked successfully.");
                    } else {
                        System.out.println("This vehicle cannot carry passengers.");
                    }
                }

                case 3 -> {
                    String id = prompt("Enter vehicle ID to load cargo (press ENTER to cancel): ");
                    Vehicle v = getVehicleById(id);
                    if (v instanceof interfaces.CargoCarrier cargoVehicle) {
                        double weight = Double.parseDouble(prompt("Enter cargo weight to load (kg): "));
                        cargoVehicle.loadCargo(weight);
                        System.out.printf("Loaded %.2f kg of cargo.%n", weight);
                    } else {
                        System.out.println("This vehicle cannot carry cargo.");
                    }
                }

                case 4 -> {
                    String id = prompt("Enter vehicle ID to unload cargo (press ENTER to cancel): ");
                    Vehicle v = getVehicleById(id);
                    if (v instanceof interfaces.CargoCarrier cargoVehicle) {
                        double weight = Double.parseDouble(prompt("Enter cargo weight to unload (kg): "));
                        cargoVehicle.unloadCargo(weight);
                        System.out.printf("Unloaded %.2f kg of cargo.%n", weight);
                    } else {
                        System.out.println("This vehicle cannot carry cargo.");
                    }
                }

                default -> System.out.println("Invalid option selected.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter numbers where required.");
        } catch (RuntimeException e) {
            if (!"exit_option".equals(e.getMessage())) throw e;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /// this is a helper functions that gets a vehicle by the ID as a parameter
    //------------------------------------------------------------------------------------------------------------------
    private static Vehicle getVehicleById(String id) {
        for (Vehicle v : fleetManager.getFleet()) {
            if (v.getId().equalsIgnoreCase(id)) {
                return v;
            }
        }
        System.out.println("Vehicle with ID " + id + " not found.");
        throw new RuntimeException("exit_option");
    }


    // 9–11. FILE OPERATIONS
    //------------------------------------------------------------------------------------------------------------------
    ///  this is the file handing or file I/O that connects to the persistance pacakge and allows the fleet array to be
    /// correctly saved in a csv file, and has the function that corrects loads from a csv file
    private static void saveFleet() {
        String filename = prompt("Enter filename to save (with .csv): ");
        fleetManager.saveToFile(filename);
    }
    private static void loadFleet() {
        String filename = prompt("Enter filename to load (with .csv): ");
        fleetManager.loadFromFile(filename);
    }
}
