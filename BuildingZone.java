package com.greenpulse.ecotrack;

import java.util.ArrayList;
import java.util.List;

/**
 * Aggregate root representing a single zone inside a building.
 * Merges: BuildingZone.java, ThresholdChecker.java
 *
 * This class is the meeting point of all three paradigms:
 *   OOP        - encapsulates sensors and zone behaviour.
 *   Procedural - ThresholdChecker methods are stateless pure functions.
 *   Event-driven - publishes AlertEvents through AlertEvent.Manager.
 *
 * @author  Green-Pulse Analytics - EcoTrack Pro Team
 * @version 2.0
 */
public class BuildingZone {

    private final String            zoneName;
    private final List<Sensor>      sensors;
    private final AlertEvent.Manager alertManager;

    public BuildingZone(String zoneName, AlertEvent.Manager alertManager) {
        if (zoneName == null || zoneName.isBlank()) {
            throw new IllegalArgumentException("Zone name cannot be null or blank");
        }
        if (alertManager == null) {
            throw new IllegalArgumentException("AlertManager cannot be null");
        }
        this.zoneName     = zoneName;
        this.alertManager = alertManager;
        this.sensors      = new ArrayList<>();
    }

    /**
     * Adds any Sensor subtype to this zone.
     * New sensor types (Light, Occupancy...) can be added without touching
     * this class - Open/Closed Principle.
     */
    public void addSensor(Sensor sensor) {
        if (sensor == null) {
            throw new IllegalArgumentException("Sensor cannot be null");
        }
        sensors.add(sensor);
    }

    /**
     * Analyses every sensor and fires an AlertEvent for each breach.
     * Uses ThresholdChecker (procedural) for the comparison logic.
     *
     * @return number of alerts dispatched
     */
    public int analyseAndRaiseAlerts() {
        int alertsRaised = 0;
        for (Sensor sensor : sensors) {
            double average = sensor.calculateAverage();
            if (ThresholdChecker.isThresholdExceeded(sensor, average)) {
                AlertEvent event = new AlertEvent(
                        zoneName,
                        sensor.getSensorType(),
                        average,
                        sensor.getThreshold(),
                        sensor.getUnit(),
                        decideSeverity(sensor, average));
                alertManager.fireAlert(event);
                alertsRaised++;
            }
        }
        return alertsRaised;
    }

    private AlertEvent.Severity decideSeverity(Sensor sensor, double average) {
        double t = sensor.getThreshold();
        if (average >= 1.5 * t) return AlertEvent.Severity.CRITICAL;
        if (average >  t)       return AlertEvent.Severity.WARNING;
        return AlertEvent.Severity.INFO;
    }

    public void printZoneStatus() {
        System.out.println("=========================================");
        System.out.println("Zone : " + zoneName);
        System.out.println("Sensors registered : " + sensors.size());
        System.out.println("-----------------------------------------");
        for (Sensor s : sensors) {
            System.out.printf("  %-12s [%s] @ %-18s avg = %7.2f %s%n",
                    s.getSensorType(), s.getSensorId(), s.getLocation(),
                    s.calculateAverage(), s.getUnit());
        }
        System.out.println("=========================================");
    }

    public String       getZoneName() { return zoneName; }
    public List<Sensor> getSensors()  { return new ArrayList<>(sensors); }

    // =========================================================================
    // Originally: ThresholdChecker.java
    // Stateless procedural helpers - no hidden state, pure functions.
    // =========================================================================

    public static final class ThresholdChecker {

        private ThresholdChecker() {
            throw new AssertionError("Utility class - do not instantiate");
        }

        /**
         * Returns true when averageValue exceeds the sensor's configured threshold.
         */
        public static boolean isThresholdExceeded(Sensor sensor, double averageValue) {
            if (sensor == null) return false;
            return averageValue > sensor.getThreshold();
        }

        /**
         * Builds a human-readable warning string.
         */
        public static String buildWarningMessage(Sensor sensor, double averageValue) {
            return String.format(
                "WARNING: %s average is %.2f %s which exceeds the safe threshold of %.2f %s",
                sensor.getSensorType(), averageValue, sensor.getUnit(),
                sensor.getThreshold(), sensor.getUnit());
        }

        /**
         * Prints the warning message to stdout.
         */
        public static void printWarning(Sensor sensor, double averageValue) {
            System.out.println(buildWarningMessage(sensor, averageValue));
        }
    }
}
