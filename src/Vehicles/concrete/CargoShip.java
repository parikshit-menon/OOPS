package Vehicles.concrete;

import Vehicles.WaterVehicle;
import exceptions.InsufficientFuelException;
import exceptions.InvalidOperationException;
import exceptions.OverloadException;
import interfaces.CargoCarrier;
import interfaces.FuelConsumable;
import interfaces.Maintainable;

public class CargoShip extends WaterVehicle implements Runnable, CargoCarrier, Maintainable, FuelConsumable {
    private double cargoCapacity = 50000;
    private double currentCargo = 0;
    private boolean maintenanceNeeded = false;
    private double fuelLevel = 0;

    public CargoShip(String id, String model, double maxSpeed, boolean hasSail) throws InvalidOperationException {
        super(id, model, maxSpeed, hasSail);
    }
    /// move function, overriden so that the case matches up to the Cargo and any and all condition to the Cargo are taken care of
    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative");

        if (!gethasSail()) {
            double fuelNeeded = distance / calculateFuelEfficienecy();
            if (fuelLevel < fuelNeeded) {
                throw new InsufficientFuelException("Insufficient fuel for journey");
            }
            consumeFuel(distance);
        }

        System.out.println("Sailing with cargo...");
        System.out.printf("The time taken to move " +distance+", is %.2f%n",estimatejourneytime(distance));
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

            if (!gethasSail()) {
                double fuelReq = 1 / calculateFuelEfficienecy();

                if (fuelLevel < fuelReq) {
                    setStatusFuel();
                    break;
                }
                consumeFuel(1);
            }

            updatedmileage(1);
            updatemileagesinceMaintenance(1);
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
        if (!gethasSail()){return 4.0;}
        return 0;
    }
    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (gethasSail()) throw new InvalidOperationException("Sailing ships don't need fuel");
        if (amount <= 0) throw new InvalidOperationException("Fuel amount must be positive");
        fuelLevel += amount;
    }
    @Override
    public double getfuellevel() { return fuelLevel; }
    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        if (gethasSail()) return 0;
        double consumed = distance / calculateFuelEfficienecy();
        if (fuelLevel < consumed) throw new InsufficientFuelException("Not enough fuel");
        fuelLevel -= consumed;
        return consumed;
    }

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
        System.out.println("Cargo ship maintenance completed for " + getId());
    }


}