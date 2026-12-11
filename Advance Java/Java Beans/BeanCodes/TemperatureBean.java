import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class TemperatureBean
{
 private double temperature;

 private final PropertyChangeSupport pcs=new PropertyChangeSupport(this);

 public double getTemperature()
 {
    return temperature;
 }

 public void setTemperature(double newTemperature)
 {
    double oldTemperature=this.temperature;
    this.temperature=newTemperature;

    pcs.firePropertyChange("temperature", oldTemperature, newTemperature);
 }

 public void addPropertyChangeListener(PropertyChangeListener listener)
 {
    pcs.addPropertyChangeListener(listener);
 }

 public void removePropertyChangeListener(PropertyChangeListener listener)
 {
    pcs.removePropertyChangeListener(listener);
 }
}