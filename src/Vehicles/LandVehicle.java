package Vehicles;

import exceptions.InvalidOperationException;

public abstract class LandVehicle extends Vehicle {
    private int Numwheels;

    public LandVehicle(String id, String model, double maxspeed, int i) throws InvalidOperationException {
        super(id, model, maxspeed);
        this.Numwheels = Numwheels;
    }
    @Override
    public double estimatejourneytime(double distance) {
        return (distance/getmaxspeed())*1.1;
    }
    public int getNumwheels() {
        return Numwheels;
    }
}