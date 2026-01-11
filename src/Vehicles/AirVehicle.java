package Vehicles;

import exceptions.InvalidOperationException;

public abstract class AirVehicle extends Vehicle {
    private double maxaltitude;
    public AirVehicle(String id, String model, double maxspeed, double maxaltitude) throws InvalidOperationException {
        super(id, model, maxspeed);
        this.maxaltitude = maxaltitude;
    }
    @Override
    public double estimatejourneytime(double distance) {
        return (distance/getmaxspeed())*0.95;
    }
    public double getmaxaltitude() {
        return maxaltitude;
    }
}
