package com.greenpulse.ecotrack;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for all environmental sensors in EcoTrack Pro.
 * Merges: Sensor.java, TemperatureSensor.java, CO2Sensor.java, HumiditySensor.java
 *
 * Demonstrates OOP: abstraction, inheritance, polymorphism, Open/Closed Principle.
 *
 * @author  Green-Pulse Analytics - EcoTrack Pro Team
 * @version 2.0
 */
public abstract class Sensor {

    private final String sensorId;
    private final String location;
    private final List<Double> readings;

    protected Sensor(String sensorId, String location) {
        if (sensorId == null || sensorId.isBlank()) {
            throw new IllegalArgumentException("Sensor ID cannot be null or empty");
        }
        this.sensorId = sensorId;
        this.location = location;
        this.readings = new ArrayList<>();
    }

    public void addReading(double value) {
        if (!isValidReading(value)) {
            throw new IllegalArgumentException(
                "Invalid reading " + value + " for sensor " + sensorId);
        }
        readings.add(value);
    }

    public double calculateAverage() {
        if (readings.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (double reading : readings) {
            sum += reading;
        }
        return sum / readings.size();
    }

    public double getLatestReading() {
        return readings.isEmpty() ? 0.0 : readings.get(readings.size() - 1);
    }

    public String getSensorId()        { return sensorId; }
    public String getLocation()        { return location; }
    public List<Double> getReadings()  { return new ArrayList<>(readings); }

    public abstract String  getSensorType();
    public abstract String  getUnit();
    public abstract double  getThreshold();
    protected abstract boolean isValidReading(double value);

    @Override
    public String toString() {
        return String.format("%s Sensor [%s] @ %s - latest: %.2f %s",
                getSensorType(), sensorId, location, getLatestReading(), getUnit());
    }

    // =========================================================================
    // Concrete sensor types (originally separate files)
    // =========================================================================

    /**
     * Originally: TemperatureSensor.java
     * Ambient temperature in degrees Celsius. Alert threshold: 25 C.
     */
    public static class TemperatureSensor extends Sensor {
        private static final double TEMPERATURE_THRESHOLD = 25.0;
        private static final double MIN_VALID_TEMPERATURE = -20.0;
        private static final double MAX_VALID_TEMPERATURE = 60.0;

        public TemperatureSensor(String sensorId, String location) {
            super(sensorId, location);
        }

        @Override public String getSensorType() { return "Temperature"; }
        @Override public String getUnit()       { return "C"; }
        @Override public double getThreshold()  { return TEMPERATURE_THRESHOLD; }

        @Override
        protected boolean isValidReading(double value) {
            return value >= MIN_VALID_TEMPERATURE && value <= MAX_VALID_TEMPERATURE;
        }
    }

    /**
     * Originally: CO2Sensor.java
     * Atmospheric CO2 concentration in ppm. Alert threshold: 1000 ppm.
     */
    public static class CO2Sensor extends Sensor {
        private static final double CO2_THRESHOLD  = 1000.0;
        private static final double MIN_VALID_CO2  = 0.0;
        private static final double MAX_VALID_CO2  = 10000.0;

        public CO2Sensor(String sensorId, String location) {
            super(sensorId, location);
        }

        @Override public String getSensorType() { return "CO2"; }
        @Override public String getUnit()       { return "ppm"; }
        @Override public double getThreshold()  { return CO2_THRESHOLD; }

        @Override
        protected boolean isValidReading(double value) {
            return value >= MIN_VALID_CO2 && value <= MAX_VALID_CO2;
        }
    }

    /**
     * Originally: HumiditySensor.java
     * Relative humidity as a percentage. Alert threshold: 60%.
     */
    public static class HumiditySensor extends Sensor {
        private static final double HUMIDITY_THRESHOLD  = 60.0;
        private static final double MIN_VALID_HUMIDITY  = 0.0;
        private static final double MAX_VALID_HUMIDITY  = 100.0;

        public HumiditySensor(String sensorId, String location) {
            super(sensorId, location);
        }

        @Override public String getSensorType() { return "Humidity"; }
        @Override public String getUnit()       { return "%"; }
        @Override public double getThreshold()  { return HUMIDITY_THRESHOLD; }

        @Override
        protected boolean isValidReading(double value) {
            return value >= MIN_VALID_HUMIDITY && value <= MAX_VALID_HUMIDITY;
        }
    }
}
