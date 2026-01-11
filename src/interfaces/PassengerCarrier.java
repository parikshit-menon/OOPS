package interfaces;

import exceptions.InvalidOperationException;
import exceptions.OverloadException;

public interface PassengerCarrier {
    void boardpassengers(int count) throws OverloadException;
    void disembarkpassengers(int count) throws InvalidOperationException;
    int getpassengercapacity();
    int getcurrentpasssengers();
}
