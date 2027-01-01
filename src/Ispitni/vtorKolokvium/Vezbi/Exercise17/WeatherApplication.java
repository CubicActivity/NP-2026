package Ispitni.vtorKolokvium.Vezbi.Exercise17;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

interface WeatherDisplay {
    void update(float temperature, float humidity, float pressure);
}

class WeatherDispatcher {
    // Keeps removed displays as false, so a re-registered one returns to its original position
    private final Map<WeatherDisplay, Boolean> displays = new LinkedHashMap<>();

    public void register(WeatherDisplay display) {
        displays.put(display, true);
    }

    public void remove(WeatherDisplay display) {
        displays.replace(display, false);
    }

    public void setMeasurements(float temperature, float humidity, float pressure) {
        displays.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .forEach(display -> display.update(temperature, humidity, pressure));
        System.out.println();
    }
}

class CurrentConditionsDisplay implements WeatherDisplay {

    public CurrentConditionsDisplay(WeatherDispatcher dispatcher) {
        dispatcher.register(this);
    }

    @Override
    public void update(float temperature, float humidity, float pressure) {
        System.out.println("Temperature: " + temperature + "F");
        System.out.println("Humidity: " + humidity + "%");
    }
}

class ForecastDisplay implements WeatherDisplay {
    private float lastPressure = 0.0f;

    public ForecastDisplay(WeatherDispatcher dispatcher) {
        dispatcher.register(this);
    }

    @Override
    public void update(float temperature, float humidity, float pressure) {
        int comparison = Float.compare(pressure, lastPressure);
        String forecast = comparison > 0 ? "Improving" : comparison < 0 ? "Cooler" : "Same";
        System.out.println("Forecast: " + forecast);
        lastPressure = pressure;
    }
}

public class WeatherApplication {

    public static void main(String[] args) {
        WeatherDispatcher weatherDispatcher = new WeatherDispatcher();

        CurrentConditionsDisplay currentConditions = new CurrentConditionsDisplay(weatherDispatcher);
        ForecastDisplay forecastDisplay = new ForecastDisplay(weatherDispatcher);

        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNext()) {
            String line = scanner.nextLine();
            String[] parts = line.split("\\s+");
            weatherDispatcher.setMeasurements(Float.parseFloat(parts[0]), Float.parseFloat(parts[1]), Float.parseFloat(parts[2]));
            if(parts.length > 3) {
                int operation = Integer.parseInt(parts[3]);
                if(operation==1) {
                    weatherDispatcher.remove(forecastDisplay);
                }
                if(operation==2) {
                    weatherDispatcher.remove(currentConditions);
                }
                if(operation==3) {
                    weatherDispatcher.register(forecastDisplay);
                }
                if(operation==4) {
                    weatherDispatcher.register(currentConditions);
                }

            }
        }
    }
}