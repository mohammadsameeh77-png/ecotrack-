package com.greenpulse.ecotrack;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Self-contained alert subsystem for EcoTrack Pro.
 * Merges: AlertEvent.java, AlertListener.java, AlertManager.java
 *
 * Demonstrates the Event-Driven paradigm via the Observer pattern.
 * AlertManager dispatches AlertEvent objects to registered AlertListeners,
 * decoupling producers (sensors/zones) from consumers (UI, email, HVAC).
 *
 * @author  Green-Pulse Analytics - EcoTrack Pro Team
 * @version 2.0
 */
public class AlertEvent {

    /** Categorisation of the alert severity. */
    public enum Severity { INFO, WARNING, CRITICAL }

    private final String        zoneName;
    private final String        sensorType;
    private final double        averageValue;
    private final double        threshold;
    private final String        unit;
    private final Severity      severity;
    private final LocalDateTime timestamp;

    public AlertEvent(String zoneName,
                      String sensorType,
                      double averageValue,
                      double threshold,
                      String unit,
                      Severity severity) {
        this.zoneName     = zoneName;
        this.sensorType   = sensorType;
        this.averageValue = averageValue;
        this.threshold    = threshold;
        this.unit         = unit;
        this.severity     = severity;
        this.timestamp    = LocalDateTime.now();
    }

    public String        getZoneName()     { return zoneName;     }
    public String        getSensorType()   { return sensorType;   }
    public double        getAverageValue() { return averageValue; }
    public double        getThreshold()    { return threshold;    }
    public String        getUnit()         { return unit;         }
    public Severity      getSeverity()     { return severity;     }
    public LocalDateTime getTimestamp()    { return timestamp;    }

    @Override
    public String toString() {
        return String.format(
            "[%s] %s alert in zone '%s' - %s average %.2f %s exceeds threshold %.2f %s",
            timestamp, severity, zoneName, sensorType,
            averageValue, unit, threshold, unit);
    }

    // =========================================================================
    // Originally: AlertListener.java
    // Functional interface - the event-driven hook for any alert consumer.
    // =========================================================================

    /**
     * Any component that wants to be notified when an AlertEvent is fired
     * implements this interface (console logger, email gateway, HVAC, GUI...).
     */
    @FunctionalInterface
    public interface Listener {
        void onAlert(AlertEvent event);
    }

    // =========================================================================
    // Originally: AlertManager.java
    // Central dispatcher implementing the Observer design pattern.
    // =========================================================================

    /**
     * Maintains a list of Listeners and notifies all of them whenever
     * a new AlertEvent is fired. An exception in one listener never
     * stops the others from receiving the event.
     */
    public static class Manager {

        private final List<Listener> listeners = new ArrayList<>();

        public void addListener(Listener listener) {
            if (listener != null && !listeners.contains(listener)) {
                listeners.add(listener);
            }
        }

        public void removeListener(Listener listener) {
            listeners.remove(listener);
        }

        public void fireAlert(AlertEvent event) {
            if (event == null) return;
            for (Listener listener : listeners) {
                try {
                    listener.onAlert(event);
                } catch (Exception ex) {
                    System.err.println("Listener failed while handling alert: " + ex.getMessage());
                }
            }
        }

        public int getListenerCount() {
            return listeners.size();
        }
    }
}
