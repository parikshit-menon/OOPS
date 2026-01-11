package Vehicles.concrete;

import Vehicles.AirVehicle;
import exceptions.InsufficientFuelException;
import exceptions.InvalidOperationException;
import exceptions.OverloadException;
import interfaces.CargoCarrier;
import interfaces.FuelConsumable;
import interfaces.Maintainable;
import interfaces.PassengerCarrier;

public class Airplane extends AirVehicle implements FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable, Runnable {
    private double fuelLevel = 0;
    private int passengerCapacity = 200;
    private int currentPassengers = 0;
    private double cargoCapacity = 10000;
    private double currentCargo = 0;
    private boolean maintenanceNeeded = false;

    public Airplane(String id, String model, double maxSpeed, double maxAltitude) throws InvalidOperationException {
        super(id, model, maxSpeed, maxAltitude);
    }
    /// move function, overriden so that the case matches up to the Airplane and any and all condition to the airplane are taken care of
    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative");

        double fuelNeeded = distance / calculateFuelEfficienecy();
        if (fuelLevel < fuelNeeded) {
            throw new InsufficientFuelException("Insufficient fuel for journey");
        }

        System.out.println("Flying at " + getmaxaltitude() + " meters...");
        System.out.printf("The time taken to move " +distance+", is %.2f%n",estimatejourneytime(distance));
        consumeFuel(distance);
        updatedmileage(distance);
        updatemileagesinceMaintenance(distance);
    }
    @Override
    public void run() {
        while (!FleetManagerRef.isStopped()) {
            while (FleetManagerRef.isPaused()) {
                setStatusPaused();
                try { Thread.sleep(200); } catch(Exception ignored){}
            }
            setStatusRunning();

            double fuelReq = 1 / calculateFuelEfficienecy();
            if (this instanceof FuelConsumable f && f.getfuellevel() < fuelReq) {
                setStatusFuel();        // show empty state
                break;
            }

            updatedmileage(1);
            updatemileagesinceMaintenance(1);
            if (this instanceof FuelConsumable f) f.consumeFuel(1);

            try { Thread.sleep(1000); } catch (Exception ignored){}
        }
        if (!getStatus().equals("INSUFFICIENT_FUEL")) {
            setStatusStopped();
        }
    }


    // 1. FUEL FUNCTIONS
    ///these functions are overriden amd made to return values specific for the vehicle. It handles all exceptions that
    /// are necessary for each function
    //------------------------------------------------------------------------------------------------------------------
    @Override
    public double calculateFuelEfficienecy() {
        return 5.0;
    }
    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Fuel amount must be positive");
        fuelLevel += amount;
    }
    @Override
    public double getfuellevel() { return fuelLevel; }
    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        double consumed = distance / calculateFuelEfficienecy();
        if (fuelLevel < consumed) throw new InsufficientFuelException("Not enough fuel");
        fuelLevel -= consumed;
        return consumed;
    }

    // 2. PASSENGER FUNCTIONS
    /// these are the functions that are specific to the passengers and handles any and all necessary exceptions
    /// that may take place
    //------------------------------------------------------------------------------------------------------------------
    @Override
    public void boardpassengers(int count) throws OverloadException {
        if (currentPassengers + count > passengerCapacity) {
            throw new OverloadException("Passenger capacity exceeded");
        }
        currentPassengers += count;
    }
    @Override
    public void disembarkpassengers(int count) throws InvalidOperationException {
        if (count > currentPassengers) {
            throw new InvalidOperationException("Cannot disembark more passengers than currently aboard");
        }
        currentPassengers -= count;
    }
    @Override
    public int getpassengercapacity() { return passengerCapacity; }
    @Override
    public int getcurrentpasssengers() {return currentPassengers;}

    // 3. CARGO FUNCTIONS
    /// these are the functions that are specific to the cargo and handles any and all necessary exceptions
    /// that may take place
    //------------------------------------------------------------------------------------------------------------------
    @Override
    public void loadCargo(double weight) throws OverloadException {
        if (currentCargo + weight > cargoCapacity) {
            throw new OverloadException("Cargo capacity exceeded");
        }
        currentCargo += weight;
    }
    @Override
    public void unloadCargo(double weight) throws InvalidOperationException {
        if (weight > currentCargo) {
            throw new InvalidOperationException("Cannot unload more cargo than currently loaded");
        }
        currentCargo -= weight;
    }
    @Override
    public double getcargocapacity() { return cargoCapacity; }
    @Override
    public double getcurrentcargo() { return currentCargo; }

    // 4. MAINTENANCE
    /// these are the functions that are specific to the maintenance and handles any and all necessary exceptions
    /// that may take place
    //------------------------------------------------------------------------------------------------------------------
    @Override
    public void schedulemaintenance() { maintenanceNeeded = true; }
    @Override
    public boolean needsmaintenance() { return getmileagesinceMaintenance() > 10000 || maintenanceNeeded; }
    @Override
    public void performmaintenance() {
        maintenanceNeeded = false;
        resetMileageSinceMaintenance();
        System.out.println("Airplane maintenance completed for " + getId());
    }
}