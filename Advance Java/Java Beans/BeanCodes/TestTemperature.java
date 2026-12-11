public class TestTemperature {
    public static void main(String[] args) {
        TemperatureBean bean=new TemperatureBean();

        bean.addPropertyChangeListener(event->
            {
                System.out.println(
                    event.getPropertyName()
                    +" changed from "
                    +event.getOldValue()
                    +" to "
                    +event.getNewValue()
                );
            }
        );

        bean.setTemperature(25.5);
        bean.setTemperature(30.0);
    }
}
