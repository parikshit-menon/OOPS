package interfaces;

import exceptions.InvalidOperationException;
import exceptions.OverloadException;

public interface CargoCarrier {
    void loadCargo(double weight) throws OverloadException;
    void unloadCargo(double weight) throws InvalidOperationException;
    double getcargocapacity();
    double getcurrentcargo();
}
