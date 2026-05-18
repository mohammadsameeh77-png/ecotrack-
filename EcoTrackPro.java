package com.greenpulse.ecotrack;

import java.util.Scanner;

/**
 * Console entry point for EcoTrack Pro.
 * Merges: EcoTrackPro.java, InputValidator.java
 *
 * Demonstrates the Procedural paradigm: linear menu-driven control flow
 * with stateless input-validation helper methods.
 *
 * @author  Green-Pulse Analytics - EcoTrack Pro Team
 * @version 2.0
 */
public class EcoTrackPro {

    private static final String BANNER =
            "==============================================\n" +
            "  EcoTrack Pro - Smart Building Monitoring   \n" +
            "  Green-Pulse Analytics  v2.0                \n" +
            "==============================================";

    public static void main(String[] args) {
        System.out.println(BANNER);

        // --- Event-driven layer ---
        AlertEvent.Manager alertManager = new AlertEvent.Manager();

        // Listener 1: console printer (concrete inner class)
        alertManager.addListener(new ConsoleAlertListener());

        // Listener 2: simulated email gateway (lambda - event-driven paradigm)
        alertManager.addListener(event ->
            System.out.println("  [EMAIL-GATEWAY] sent to facilities@greenpulse.com -> "
                    + event.getSensorType() + " in " + event.getZoneName()));

        // --- OOP layer ---
        BuildingZone zone = new BuildingZone("Floor 3 - East Wing", alertManager);
        zone.addSensor(new Sensor.TemperatureSensor("T-101",   "Window side"));
        zone.addSensor(new Sensor.CO2Sensor        ("CO2-205", "Meeting room"));
        zone.addSensor(new Sensor.HumiditySensor   ("H-310",   "Corridor"));

        // --- Procedural / console UI ---
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = InputValidator.readInt(scanner, "Choose an option: ", 1, 4);
                switch (choice) {
                    case 1: collectReadings(scanner, zone); break;
                    case 2: zone.printZoneStatus();         break;
                    case 3: runAnalysis(zone);              break;
                    case 4: running = false;                break;
                    default: break;
                }
            }
        }

        System.out.println("EcoTrack Pro shutting down. Goodbye.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("---- MAIN MENU ----");
        System.out.println("1) Enter sensor readings");
        System.out.println("2) Show zone status");
        System.out.println("3) Run analysis & raise alerts");
        System.out.println("4) Exit");
    }

    private static void collectReadings(Scanner scanner, BuildingZone zone) {
        for (Sensor s : zone.getSensors()) {
            double min = 0.0;
            double max = 10000.0;
            if (s instanceof Sensor.TemperatureSensor) { min = -20; max = 60;  }
            if (s instanceof Sensor.HumiditySensor)    { min = 0;   max = 100; }

            double value = InputValidator.readDouble(
                scanner,
                String.format("Enter reading for %s (%s) in %s: ",
                              s.getSensorType(), s.getSensorId(), s.getUnit()),
                min, max);
            try {
                s.addReading(value);
            } catch (IllegalArgumentException ex) {
                System.out.println("Rejected by sensor validation: " + ex.getMessage());
            }
        }
    }

    private static void runAnalysis(BuildingZone zone) {
        System.out.println("\nRunning environmental analysis...");
        int alerts = zone.analyseAndRaiseAlerts();
        System.out.println("Analysis complete - " + alerts + " alert(s) raised.");
    }

    /**
     * Originally: the ConsoleAlertListener inner class from EcoTrackPro.
     * Concrete implementation of AlertEvent.Listener that prints to console.
     */
    private static class ConsoleAlertListener implements AlertEvent.Listener {
        @Override
        public void onAlert(AlertEvent event) {
            System.out.println();
            System.out.println("  !!! ALERT [" + event.getSeverity() + "] !!!");
            System.out.println("  " + event.toString());
        }
    }

    // =========================================================================
    // Originally: InputValidator.java
    // Stateless procedural helpers for reading and validating console input.
    // =========================================================================

    public static final class InputValidator {

        private InputValidator() {
            throw new AssertionError("Utility class - do not instantiate");
        }

        /**
         * Reads a double from the console, re-prompting until valid.
         * Empty input, non-numeric input, and out-of-range values are rejected.
         */
        public static double readDouble(Scanner scanner, String prompt, double min, double max) {
            while (true) {
                System.out.print(prompt);
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    System.out.println("ERROR: Input cannot be empty. Try again.");
                    continue;
                }
                try {
                    double value = Double.parseDouble(line);
                    if (value < min || value > max) {
                        System.out.printf(
                            "ERROR: Value must be between %.2f and %.2f. Try again.%n", min, max);
                        continue;
                    }
                    return value;
                } catch (NumberFormatException ex) {
                    System.out.println("ERROR: '" + line + "' is not a valid number. Try again.");
                }
            }
        }

        /**
         * Reads an integer from the console within [min, max], re-prompting until valid.
         */
        public static int readInt(Scanner scanner, String prompt, int min, int max) {
            while (true) {
                System.out.print(prompt);
                String line = scanner.nextLine().trim();
                try {
                    int value = Integer.parseInt(line);
                    if (value < min || value > max) {
                        System.out.printf(
                            "ERROR: Value must be between %d and %d. Try again.%n", min, max);
                        continue;
                    }
                    return value;
                } catch (NumberFormatException ex) {
                    System.out.println("ERROR: '" + line + "' is not a valid integer.");
                }
            }
        }

        /**
         * Reads a non-empty trimmed string from the console.
         */
        public static String readNonEmptyString(Scanner scanner, String prompt) {
            while (true) {
                System.out.print(prompt);
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) return line;
                System.out.println("ERROR: Input cannot be empty.");
            }
        }
    }
}
