
package com.greenpulse.ecotrack;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


 */
public class EcoTrackGUI {

    // ── Palette ───────────────────────────────────────────────────────
    static final Color BG_DARK   = new Color(22,  33,  48);
    static final Color BG_PANEL  = new Color(32,  45,  65);
    static final Color BG_ROW_A  = new Color(36,  50,  72);
    static final Color BG_ROW_B  = new Color(29,  41,  61);
    static final Color ACCENT    = new Color(46, 204, 113);
    static final Color ACCENT2   = new Color(52, 152, 219);
    static final Color WARN      = new Color(241, 196,  15);
    static final Color DANGER    = new Color(231,  76,  60);
    static final Color TEXT_MAIN = new Color(236, 240, 241);
    static final Color TEXT_DIM  = new Color(149, 165, 166);

    // ── Inner types ───────────────────────────────────────────────────
    enum Severity { INFO, WARNING, CRITICAL }

    static class SensorData {
        final String sensorType, sensorId, location, unit;
        final double threshold, minValid, maxValid;
        final List<Double> readings = new ArrayList<>();
        final List<String> alertLog  = new ArrayList<>();

        SensorData(String sensorType, String sensorId, String location,
                   String unit, double threshold, double minValid, double maxValid) {
            this.sensorType = sensorType;
            this.sensorId   = sensorId;
            this.location   = location;
            this.unit       = unit;
            this.threshold  = threshold;
            this.minValid   = minValid;
            this.maxValid   = maxValid;
        }

        boolean addReading(double value) {
            if (value < minValid || value > maxValid) return false;
            readings.add(value);
            return true;
        }

        double average() {
            if (readings.isEmpty()) return 0.0;
            double s = 0;
            for (double r : readings) s += r;
            return s / readings.size();
        }

        String status() {
            if (readings.isEmpty()) return "No Data";
            double avg = average();
            if (avg >= 1.5 * threshold) return "CRITICAL";
            if (avg > threshold)        return "WARNING";
            return "OK";
        }

        Color statusColor() {
            return switch (status()) {
                case "CRITICAL" -> DANGER;
                case "WARNING"  -> WARN;
                case "OK"       -> ACCENT;
                default         -> TEXT_DIM;
            };
        }
    }

    // ── App state ─────────────────────────────────────────────────────
    private final List<SensorData> sensors = new ArrayList<>();
    private JFrame launcherFrame;

    // ── Constructor: builds sensors + shows launcher ──────────────────
    public EcoTrackGUI() {
        sensors.add(new SensorData("Temperature", "T-101",   "Window side",  "°C",  25.0, -20,  60));
        sensors.add(new SensorData("CO2",         "CO2-205", "Meeting room", "ppm",1000.0,   0,  10000));
        sensors.add(new SensorData("Humidity",    "H-310",   "Corridor",     "%",   60.0,   0,  100));
        sensors.add(new SensorData("VOC",         "V-412",   "Lab area",     "ppb", 500.0,  0,  5000));

        showLauncher();
    }

    // ── Launcher Window ───────────────────────────────────────────────
    private void showLauncher() {
        launcherFrame = new JFrame("EcoTrack Pro");
        launcherFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        launcherFrame.setSize(420, 340);
        launcherFrame.setLocationRelativeTo(null);
        launcherFrame.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_DARK);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_PANEL);
        header.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("🌿  EcoTrack Pro");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ACCENT);

        JLabel sub = new JLabel("Smart Building Monitor  |  Floor 3 East Wing");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(TEXT_DIM);

        header.add(title, BorderLayout.CENTER);
        header.add(sub,   BorderLayout.SOUTH);

        // Buttons panel
        JPanel btnPanel = new JPanel(new GridLayout(3, 1, 0, 14));
        btnPanel.setBackground(BG_DARK);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(28, 48, 28, 48));

        JButton inputBtn  = bigButton("⬆   Input Readings",   ACCENT2);
        JButton reportBtn = bigButton("📋  Generate Report",   ACCENT);
        JButton exitBtn   = bigButton("✕   Exit",              DANGER);

        inputBtn .addActionListener(e -> showInputDialog());
        reportBtn.addActionListener(e -> showReport());
        exitBtn  .addActionListener(e -> System.exit(0));

        btnPanel.add(inputBtn);
        btnPanel.add(reportBtn);
        btnPanel.add(exitBtn);

        root.add(header,   BorderLayout.NORTH);
        root.add(btnPanel, BorderLayout.CENTER);

        launcherFrame.setContentPane(root);
        launcherFrame.setVisible(true);
    }

    // ── Input Dialog ──────────────────────────────────────────────────
    private void showInputDialog() {
        JDialog dialog = new JDialog(launcherFrame, "Input Sensor Readings", true);
        dialog.setSize(460, 320);
        dialog.setLocationRelativeTo(launcherFrame);
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));

        // Grid: sensor name | unit | field | valid range
        JPanel grid = new JPanel(new GridLayout(sensors.size() + 1, 4, 8, 8));
        grid.setBackground(BG_PANEL);
        grid.setBorder(titledBorder("Enter a value for each sensor (press Submit to save)"));

        JTextField[] fields = new JTextField[sensors.size()];

        // Headers
        for (String h : new String[]{"Sensor", "Unit", "Reading", "Valid Range"}) {
            JLabel lbl = new JLabel(h, SwingConstants.CENTER);
            lbl.setForeground(ACCENT2);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            grid.add(lbl);
        }

        for (int i = 0; i < sensors.size(); i++) {
            SensorData s = sensors.get(i);

            JLabel name = new JLabel(" " + s.sensorType + " [" + s.sensorId + "]");
            name.setForeground(TEXT_MAIN);
            name.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            JLabel unit = new JLabel(s.unit, SwingConstants.CENTER);
            unit.setForeground(TEXT_DIM);

            fields[i] = new JTextField();
            fields[i].setBackground(BG_DARK);
            fields[i].setForeground(TEXT_MAIN);
            fields[i].setCaretColor(ACCENT);
            fields[i].setBorder(BorderFactory.createLineBorder(ACCENT2));

            JLabel range = new JLabel(s.minValid + " – " + s.maxValid, SwingConstants.CENTER);
            range.setForeground(TEXT_DIM);
            range.setFont(new Font("Segoe UI", Font.PLAIN, 11));

            grid.add(name);
            grid.add(unit);
            grid.add(fields[i]);
            grid.add(range);
        }

        // Buttons
        JButton submitBtn = bigButton("⬆  Submit", ACCENT);
        JButton cancelBtn = bigButton("Cancel",     DANGER);

        submitBtn.addActionListener(e -> {
            int accepted = 0;
            for (int i = 0; i < sensors.size(); i++) {
                String raw = fields[i].getText().trim();
                if (raw.isEmpty()) continue;
                try {
                    double val = Double.parseDouble(raw);
                    boolean ok = sensors.get(i).addReading(val);
                    fields[i].setBorder(BorderFactory.createLineBorder(ok ? ACCENT : DANGER, ok ? 1 : 2));
                    if (ok) accepted++;
                } catch (NumberFormatException ex) {
                    fields[i].setBorder(BorderFactory.createLineBorder(DANGER, 2));
                }
            }
            JOptionPane.showMessageDialog(dialog,
                    accepted + " reading(s) accepted successfully.",
                    "Readings Saved", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel btns = new JPanel(new GridLayout(1, 2, 12, 0));
        btns.setBackground(BG_DARK);
        btns.setBorder(BorderFactory.createEmptyBorder(10, 60, 0, 60));
        btns.add(submitBtn);
        btns.add(cancelBtn);

        root.add(grid, BorderLayout.CENTER);
        root.add(btns, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setVisible(true);
    }

    // ── Report Window ─────────────────────────────────────────────────
    private void showReport() {
        JFrame report = new JFrame("EcoTrack Pro — Sensor Report");
        report.setSize(780, 400);
        report.setLocationRelativeTo(launcherFrame);
        report.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Title bar inside report
        JLabel heading = new JLabel(
                "  Report generated: " + LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss")));
        heading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        heading.setForeground(ACCENT);
        heading.setOpaque(true);
        heading.setBackground(BG_PANEL);
        heading.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Table
        String[] cols = {"Sensor", "ID", "Location", "Unit",
                         "Threshold", "Readings", "Average", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (SensorData s : sensors) {
            model.addRow(new Object[]{
                s.sensorType,
                s.sensorId,
                s.location,
                s.unit,
                s.threshold,
                s.readings.size(),
                s.readings.isEmpty() ? "—" : String.format("%.2f", s.average()),
                s.status()
            });
        }

        JTable table = new JTable(model);
        table.setBackground(BG_ROW_A);
        table.setForeground(TEXT_MAIN);
        table.setGridColor(new Color(50, 65, 85));
        table.setRowHeight(30);
        table.setFont(new Font("Consolas", Font.PLAIN, 13));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(52, 100, 170));

        // Colour Status column
        table.getColumnModel().getColumn(7).setCellRenderer(
                new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                        super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                        String v = val == null ? "" : val.toString();
                        setBackground(sel ? new Color(52, 100, 170)
                                         : (row % 2 == 0 ? BG_ROW_A : BG_ROW_B));
                        setForeground(switch (v) {
                            case "CRITICAL" -> DANGER;
                            case "WARNING"  -> WARN;
                            case "OK"       -> ACCENT;
                            default         -> TEXT_DIM;
                        });
                        setFont(new Font("Segoe UI", Font.BOLD, 13));
                        setHorizontalAlignment(SwingConstants.CENTER);
                        return this;
                    }
                });

        // Stripe all other columns
        DefaultTableCellRenderer stripe = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setBackground(sel ? new Color(52, 100, 170)
                                 : (row % 2 == 0 ? BG_ROW_A : BG_ROW_B));
                setForeground(TEXT_MAIN);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
        for (int c = 0; c < 7; c++) table.getColumnModel().getColumn(c).setCellRenderer(stripe);

        table.getTableHeader().setBackground(BG_DARK);
        table.getTableHeader().setForeground(ACCENT2);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(BG_ROW_A);
        scroll.setBorder(BorderFactory.createLineBorder(ACCENT2));

        // Summary bar
        long breaches = sensors.stream()
                .filter(s -> s.status().equals("WARNING") || s.status().equals("CRITICAL"))
                .count();
        JLabel summary = new JLabel(
                "  " + sensors.size() + " sensors  |  " + breaches + " threshold breach(es)");
        summary.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        summary.setForeground(breaches > 0 ? DANGER : ACCENT);
        summary.setOpaque(true);
        summary.setBackground(BG_PANEL);
        summary.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JButton closeBtn = bigButton("Close", DANGER);
        closeBtn.addActionListener(e -> report.dispose());
        closeBtn.setPreferredSize(new Dimension(120, 34));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BG_PANEL);
        bottom.add(summary,  BorderLayout.WEST);
        bottom.add(closeBtn, BorderLayout.EAST);

        root.add(heading, BorderLayout.NORTH);
        root.add(scroll,  BorderLayout.CENTER);
        root.add(bottom,  BorderLayout.SOUTH);

        report.setContentPane(root);
        report.setVisible(true);
    }

    // ── Helpers ───────────────────────────────────────────────────────
    private static JButton bigButton(String label, Color bg) {
        JButton btn = new JButton(label);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    private static TitledBorder titledBorder(String title) {
        TitledBorder b = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ACCENT2, 1), title);
        b.setTitleColor(ACCENT2);
        b.setTitleFont(new Font("Segoe UI", Font.BOLD, 11));
        return b;
    }

    // ── Entry point ───────────────────────────────────────────────────
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(EcoTrackGUI::new);
    }
}
