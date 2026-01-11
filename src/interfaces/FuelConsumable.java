package interfaces;

import exceptions.InsufficientFuelException;
import exceptions.InvalidOperationException;

public interface FuelConsumable {
    void refuel(double amount) throws InvalidOperationException;
    double getfuellevel();
    double consumeFuel(double distance) throws InsufficientFuelException;
}
