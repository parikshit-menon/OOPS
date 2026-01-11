package Vehicles;

import exceptions.InvalidOperationException;

public abstract class WaterVehicle extends Vehicle {
    public boolean hasSail;
    public WaterVehicle(String id, String model, double maxspeed, boolean hasSail) throws InvalidOperationException {
        super(id, model, maxspeed);
        this.hasSail = hasSail;
    }
    @Override
    public double estimatejourneytime(double distance){
        return (distance/getmaxspeed())*1.15;
    }
    public boolean gethasSail() { return hasSail; }
}
