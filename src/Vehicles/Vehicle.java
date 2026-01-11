package Vehicles;

import Manager.FleetManager;
import exceptions.InvalidOperationException;
import interfaces.CargoCarrier;
import interfaces.FuelConsumable;
import interfaces.PassengerCarrier;

public abstract class Vehicle implements Comparable<Vehicle>{
    private String id;
    private String model;
    double maxspeed;
    private double currentmileage;
    private int mileagesinceMaintenance;
    private String status;

    public Vehicle(String id, String model, double maxspeed) throws InvalidOperationException {
        if (id == null || id.trim().isEmpty()) {
            throw new InvalidOperationException("ID cannot be empty");
        }
        if (maxspeed <= 0) {
            throw new InvalidOperationException("Max speed must be greater than 0");
        }
        this.id = id;
        this.model = model;
        this.maxspeed = maxspeed;
        this.currentmileage = 0.0;
        this.mileagesinceMaintenance = 0;
        this.status = "STOPPED";
    }

    protected FleetManager FleetManagerRef;
    public void bind(FleetManager fm){
        this.FleetManagerRef = fm;
    }


    // 1. ABSTRACT FUNCTIONS
    //------------------------------------------------------------------------------------------------------------------
    ///  this is the abstract move function that adds the distance passed as a parameter to vehicle's current milage and also adds
    /// it to the mileage since maintenance
    public abstract void move(double distance) throws InvalidOperationException, Exception;
    ///this is the abstract calculate fuel efficiency function that returns the fuel efficiency of the corresponding vehicle
    public abstract double calculateFuelEfficienecy();
    ///this is the abstract estimate journey time function that return the time taken to complete a certain distancee
    public abstract double estimatejourneytime(double distance);

    // 2. DISPLAY INFO
    //------------------------------------------------------------------------------------------------------------------
    ///  this functions displays the data of the vehicle
    public void displayInfo() {
        System.out.printf("Vehicle ID: %s, Model: %s, Max Speed: %.1f km/h, Mileage: %.2f km%n",
                id, model, maxspeed, currentmileage);

        if (this instanceof FuelConsumable) {
            FuelConsumable fuelUser = (FuelConsumable) this;
            System.out.printf("Fuel Level: %.2f L%n", fuelUser.getfuellevel());
        }

        if (this instanceof PassengerCarrier) {
            PassengerCarrier p = (PassengerCarrier) this;
            System.out.printf("Passengers: %d / %d%n", p.getcurrentpasssengers(), p.getpassengercapacity());
        }

        if (this instanceof CargoCarrier) {
            CargoCarrier c = (CargoCarrier) this;
            System.out.printf("Cargo: %.2f / %.2f kg%n", c.getcurrentcargo(), c.getcargocapacity());
        }

        if (this instanceof AirVehicle) {
            AirVehicle air = (AirVehicle) this;
            System.out.printf("Max Altitude: %.1f m%n", air.getmaxaltitude());
        }

        if (this instanceof WaterVehicle) {
            WaterVehicle water = (WaterVehicle) this;
            System.out.printf("Has Sail: %s%n", water.gethasSail() ? "Yes" : "No");
        }

        System.out.println("-------------------------");
    }


    // 3. GETTER FUNCTIONS
    /// these are all the getter functions that each return the specific values for the individual vehicle
    //------------------------------------------------------------------------------------------------------------------
    public double getcurrentmileage(){
        return currentmileage;
        }
    public String getId(){
        return id;
        }
    public String getmodel(){
        return model;
        }
    public double getmaxspeed(){
        return maxspeed;
        }
    public double getmileagesinceMaintenance(){
        return mileagesinceMaintenance;
    }
    public String getStatus(){return this.status; }


    // 4. SETTER/UPDATE FUNCTIONS
    ///  these include all the setters and update functions that take care of any values that needs to be changed at any
    /// point of the code's running
    //------------------------------------------------------------------------------------------------------------------
    public void updatemileagesinceMaintenance(double distance) { this.mileagesinceMaintenance += distance;}
    protected void updatedmileage(double distance) { this.currentmileage += distance;}
    public void resetMileageSinceMaintenance() {this.mileagesinceMaintenance = 0;}
    public void setCurrentMileage(double mileage) throws InvalidOperationException {
        if (mileage < 0) {
            throw new InvalidOperationException("Mileage cannot be negative");
        }
        this.currentmileage = mileage;
    }
    public void setStatusPaused(){ this.status = "PAUSED";}
    public void setStatusRunning(){ this.status = "RUNNING";}
    public void setStatusFuel(){ this.status = "INSUFFICIENT_FUEL";}
    public void setStatusStopped(){ this.status = "STOPPED";}

    @Override
    public int compareTo(Vehicle other) {
        return Double.compare(this.calculateFuelEfficienecy(), other.calculateFuelEfficienecy());
    }

}
