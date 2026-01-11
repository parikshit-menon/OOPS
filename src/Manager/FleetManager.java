package Manager;

import Persistence.CSVFiling;
import Vehicles.*;
import Vehicles.concrete.*;
import exceptions.InvalidOperationException;
import interfaces.FuelConsumable;
import interfaces.Maintainable;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;


public class FleetManager {
    private List<Vehicle> fleet = new ArrayList<>();
    private Set<String> uniqueModels = new HashSet<>();
    private Set<String> sortedModels = new TreeSet<>();
    private Set<String> vehicleIds = new HashSet<>();
    private List<Thread> threads = new ArrayList<>();
    private final ReentrantLock lock = new ReentrantLock();
    private boolean threadsStarted = false;
    private boolean paused = false;
    private boolean stopped = false;
    private double highwayDistanceCounter = 0.0;

    // ADD / REMOVE VEHICLES
    //------------------------------------------------------------------------------------------------------------------
    ///adding vehicles to the Fleet Array list, after checking the Hashset contains all existing IDs to make sure
    ///that there are no duplicates, the also updates the other sets that take note of the unique models
    public void addVehicle(Vehicle v) throws InvalidOperationException {
        if (vehicleIds.contains(v.getId())) {
            throw new InvalidOperationException("Vehicle with ID " + v.getId() + " already exists");
        }
        fleet.add(v);
        vehicleIds.add(v.getId());
        updateModelSets(v);
    }
    /// removes a vehicle from the fleet, checking if the IDs are the same and also resets the Model sets if ID is found
    public void removeVehicle(String id) throws InvalidOperationException {
        Vehicle toRemove = null;
        for (Vehicle v : fleet) {
            if (v.getId().equals(id)) {
                toRemove = v;
                break;
            }
        }
        if (toRemove == null)
            throw new InvalidOperationException("Vehicle with ID " + id + " not found");

        fleet.remove(toRemove);
        rebuildModelSets();
    }



    // JOURNEY MANAGEMENT
    //------------------------------------------------------------------------------------------------------------------
    /// the startALLJourneys, uses the move() to move all vehicles to update the distance on all vehicles in fleet
    public void startAllJourneys(double distance) {

        for (Vehicle vehicle : fleet) {
            try {
                vehicle.move(distance);
                System.out.printf("%s (ID: %s) completed journey. New mileage: %.2f km%n", vehicle.getClass().getSimpleName(), vehicle.getId(), vehicle.getcurrentmileage());
            } catch (Exception e) {
                System.out.println("Error moving vehicle " + vehicle.getId() + ": " + e.getMessage());
            }
        }
    }
    /// This gets the total fuel consumed by all vehicles by adding the (distance/fuel efficiency) of each vehicle in fleet
    public double getTotalFuelConsumption(double distance) {
        double total = 0;
        for (int i = 0; i < fleet.size(); i++) {
            Vehicle vehicle = fleet.get(i);
            if (vehicle instanceof FuelConsumable) {
                try {
                    double efficiency = vehicle.calculateFuelEfficienecy();
                    if (efficiency > 0) {
                        total += distance / efficiency;
                    }
                } catch (Exception e) {
                    System.out.println("Error calculating fuel for " + vehicle.getId() + ": " + e.getMessage());
                }
            }
        }
        return total;
    }
    /// This function starts journey for one vehicle using the move() function
    public void startJourneyForOne(String id, double distance) throws InvalidOperationException {
        Vehicle vehicle = findVehicleById(id);
        if (vehicle == null) {
            throw new InvalidOperationException("Vehicle not found: " + id);
        }

        try {
            vehicle.move(distance);
            System.out.printf("Journey completed for %s (ID: %s). New mileage: %.2f km%n",
                    vehicle.getClass().getSimpleName(), vehicle.getId(), vehicle.getcurrentmileage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    /// refuel all the vehicles in fleet
    public void refuelAll(double amount) {
        for (Vehicle vehicle : fleet) {
            if (vehicle instanceof FuelConsumable fuelUser) {
                try {
                    fuelUser.refuel(amount);
                    System.out.printf("%s (ID: %s) refueled. Current Fuel: %.2f L%n",
                            vehicle.getClass().getSimpleName(), vehicle.getId(), fuelUser.getfuellevel());
                } catch (Exception e) {
                    System.out.println("Error refueling " + vehicle.getId() + ": " + e.getMessage());
                }
            }
        }
    }
    /// refuels a single vehicle using the user inputted ID as parameter
    public void refuelById(String id, double amount) throws InvalidOperationException {
        Vehicle vehicle = findVehicleById(id);
        if (vehicle == null) {
            throw new InvalidOperationException("Vehicle not found: " + id);
        }

        if (!(vehicle instanceof FuelConsumable fuelUser)) {
            throw new InvalidOperationException("This vehicle type cannot be refueled.");
        }

        try {
            fuelUser.refuel(amount);
            System.out.printf("Vehicle %s (ID: %s) refueled successfully → New Fuel Level: %.2f L%n",
                    vehicle.getClass().getSimpleName(), vehicle.getId(), fuelUser.getfuellevel());
        } catch (Exception e) {
            System.out.println("Error refueling vehicle " + id + ": " + e.getMessage());
        }
    }
    /// Utility function to find a vehicle by ID
    public Vehicle findVehicleById(String id) {
        for (Vehicle v : fleet) {
            if (v.getId().equalsIgnoreCase(id)) {
                return v;
            }
        }
        return null;
    }


    // MAINTENANCE
    //------------------------------------------------------------------------------------------------------------------
    /// this function goes over all vehicles in fleet and performs maintenance if maintenance is needed
    public void maintainAll() {
        for (int i = 0; i < fleet.size(); i++) {
            Vehicle vehicle = fleet.get(i);
            if (vehicle instanceof Maintainable maintainable) {
                if (maintainable.needsmaintenance()) {
                    maintainable.performmaintenance();
                }
            }
        }
    }
    /// this gives a list of all vehicles that needs maintenance my checking the boolean value of the needsmaintenance
    public List<Vehicle> getVehiclesNeedingMaintenance() {
        List<Vehicle> result = new ArrayList<>();
        for (int i = 0; i < fleet.size(); i++) {
            Vehicle vehicle = fleet.get(i);
            if (vehicle instanceof Maintainable) {
                if (((Maintainable) vehicle).needsmaintenance()) {
                    result.add(vehicle);
                }
            }
        }
        return result;
    }
    /// schedules maintenance after asking the user with ID
    public void scheduleMaintenanceById(String id) throws InvalidOperationException {
        boolean found = false;
        for (Vehicle v : fleet) {
            if (v.getId().equalsIgnoreCase(id)) {
                if (v instanceof Maintainable maintainable) {
                    maintainable.schedulemaintenance();
                    System.out.println("Maintenance scheduled for Vehicle ID: " + id);
                } else {
                    System.out.println("This vehicle type does not support maintenance scheduling.");
                }
                found = true;
                break;
            }
        }
        if (!found) throw new InvalidOperationException("Vehicle with ID " + id + " not found");
    }


    // SEARCH / SORTING
    //------------------------------------------------------------------------------------------------------------------
    /// searches vehicles by type
    public List<Vehicle> searchByType(Class<?> type) {
        List<Vehicle> result = new ArrayList<>();
        for (int i = 0; i < fleet.size(); i++) {
            Vehicle vehicle = fleet.get(i);
            if (type.isInstance(vehicle)) {
                result.add(vehicle);
            }
        }
        return result;
    }
    /// it sorts the fleet by Fuel efficiency using the comparator function
    public void sortFleetByEfficiency() {
        fleet.sort(Comparator.comparingDouble(Vehicle::calculateFuelEfficienecy).reversed());
        System.out.println("Fleet sorted by fuel efficiency.");
    }
    /// it sorts the fleet by Speed using the comparator function
    public void sortFleetBySpeed() {
        fleet.sort(Comparator.comparingDouble(Vehicle::getmaxspeed).reversed());
        System.out.println("Fleet sorted by max speed.");
    }
    /// it sorts the fleet by Model using the comparator function
    public void sortFleetByModel() {
        fleet.sort(Comparator.comparing(Vehicle::getmodel));
        System.out.println("Fleet sorted alphabetically by model.");
    }


    // MODEL MANAGEMENT
    //------------------------------------------------------------------------------------------------------------------
    /// the unique models are displayed using a hash set, since a set only inputs unique values, the hashset also gives
    /// unique values, the value here is the models
    public Set<String> getUniqueModels() {
        return new HashSet<>(uniqueModels);
    }
    /// the sorted models are displayed using a tree set, since a set only inputs unique values, the treeset also gives
    /// unique values, the value here is the models and tree automatically sorts these values
    public Set<String> getSortedModels() {
        return new TreeSet<>(sortedModels);
    }
    /// this displays the fastest and slowest vehicles in the fleet, using collections.min() and collections.max()
    public void displayFastestAndSlowest() {
        if (fleet.isEmpty()) {
            System.out.println("No vehicles available.");
            return;
        }
        Vehicle fastest = Collections.max(fleet, Comparator.comparingDouble(Vehicle::getmaxspeed));
        Vehicle slowest = Collections.min(fleet, Comparator.comparingDouble(Vehicle::getmaxspeed));

        System.out.println("Fastest Vehicle:");
        fastest.displayInfo();
        System.out.println("Slowest Vehicle:");
        slowest.displayInfo();
    }
    ///  this is  helper function that updates the models after certain changes are made to the fleet array list like add
    public void updateModelSets(Vehicle v) {
        uniqueModels.add(v.getmodel());
        sortedModels.add(v.getmodel());
    }
    ///  this is another helper function that rebuilds the sets after an element is removed from fleet
    private void rebuildModelSets() {
        uniqueModels.clear();
        sortedModels.clear();
        for (Vehicle v : fleet) {
            uniqueModels.add(v.getmodel());
            sortedModels.add(v.getmodel());
        }
    }

    // FLEET INSIGHT / REPORTING
    //------------------------------------------------------------------------------------------------------------------
    ///  this is the generate report function that generates a small summary about the fleet like models, number of vehicles
    /// number of vehicles that need maintenance, etc
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("FLEET REPORT----------------------------\n");
        report.append("Total Vehicles: ").append(fleet.size()).append("\n");

        // Counters for each type
        int carCount = 0, truckCount = 0, busCount = 0, airplaneCount = 0, cargoShipCount = 0;
        double totalMileage = 0;
        double totalEfficiency = 0;
        int fuelVehicleCount = 0;

        for (int i = 0; i < fleet.size(); i++) {
            Vehicle vehicle = fleet.get(i);

            if (vehicle instanceof Car) carCount++;
            else if (vehicle instanceof Truck) truckCount++;
            else if (vehicle instanceof Bus) busCount++;
            else if (vehicle instanceof Airplane) airplaneCount++;
            else if (vehicle instanceof CargoShip) cargoShipCount++;

            totalMileage += vehicle.getcurrentmileage();

            if (vehicle instanceof FuelConsumable) {
                double efficiency = vehicle.calculateFuelEfficienecy();
                if (efficiency > 0) {
                    totalEfficiency += efficiency;
                    fuelVehicleCount++;
                }
            }
        }
        report.append("Unique Models: ").append(getUniqueModels()).append("\n");
        report.append("Sorted Models: ").append(getSortedModels()).append("\n");

        report.append("Cars: ").append(carCount).append("\n");
        report.append("Trucks: ").append(truckCount).append("\n");
        report.append("Buses: ").append(busCount).append("\n");
        report.append("Airplanes: ").append(airplaneCount).append("\n");
        report.append("CargoShips: ").append(cargoShipCount).append("\n");

        report.append("Total Mileage: ").append(String.format("%.2f", totalMileage)).append(" km\n");

        if (fuelVehicleCount > 0) {
            double E = totalEfficiency / fuelVehicleCount;
            report.append("Average Fuel Efficiency (All fuel-based vehicles): ")
                    .append(String.format("%.2f", E)).append(" km/l\n");
        }

        List<Vehicle> needingMaintenance = getVehiclesNeedingMaintenance();
        report.append("Vehicles needing maintenance: ").append(needingMaintenance.size()).append("\n");
        return report.toString();

    }


    // FILE HANDLING
    ///  this is the file handing or file I/O that connects to the persistance pacakge and allows the fleet array to be
    /// correctly saved in a csv file, and has the function that corrects loads from a csv file
    //------------------------------------------------------------------------------------------------------------------
    public void saveToFile(String filename) {
        CSVFiling.saveToFile(fleet, filename);
        fleet.clear();
    }
    public void loadFromFile(String filename) {
        this.fleet = CSVFiling.loadFromFile(filename);
        rebuildModelSets();
    }

    /// this is a general function that creates a new fleet
    public List<Vehicle> getFleet() {
        return new ArrayList<>(fleet);
    }

    public List<Vehicle> getCurretFleet(){
        return fleet;
    }

    // DASHBOARD BUTTON FUNCTIONS
    /// these are the functions that each button in HighwayWindow calls through action listener
    //------------------------------------------------------------------------------------------------------------------
    public void startJourney(){
        lock.lock();
        try {
            if (threadsStarted && !stopped){
                paused=false;
                fleet.forEach(v->v.setStatusRunning());
                return;
            }

            threads.clear();

            for(Vehicle v: fleet){
                v.bind(this);
                Thread t=new Thread((Runnable) v);
                threads.add(t);
                t.start();
            }
            paused=false;
            stopped=false;
            threadsStarted=true;

        } finally {lock.unlock();}
    }


    public void pauseVehicles() {
        lock.lock();
        try {
            if (!threadsStarted || stopped) return;
            paused = true;
            for (Vehicle v : fleet) {
                v.setStatusPaused();
            }
        } finally {
            lock.unlock();
        }
    }


    public void resumeVehicles() {
        lock.lock();
        try {
            if (!threadsStarted || stopped) return;
            paused = false;
            for (Vehicle v : fleet) {
                v.setStatusRunning();
            }
        } finally {
            lock.unlock();
        }
    }


    public void stopVehicles() {
        lock.lock();
        try {
            if (!threadsStarted || stopped) return;
            stopped = true;
            paused = false;
            for (Vehicle v : fleet) {
                v.setStatusStopped();
            }
        } finally {
            lock.unlock();
        }
        // join() outside the lock to avoid blocking other operations
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                System.out.println("Thread stop interrupted");
            }
        }
        System.out.println("All vehicle threads have stopped.");
    }

    public boolean isPaused() {
        lock.lock();
        try { return paused; }
        finally { lock.unlock(); }
    }

    public boolean isStopped() {
        lock.lock();
        try { return stopped; }
        finally { lock.unlock(); }
    }

}
