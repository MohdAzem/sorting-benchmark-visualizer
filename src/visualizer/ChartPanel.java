package visualizer;

import benchmark.BenchmarkResult;
import data.InputGenerator.Pattern;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Line chart of benchmark results: input size (x) vs average time in ms (y),
 * one line per algorithm, for one input pattern at a time.
 *
 * "Log-log scale" checkbox: on a log-log chart, a running time of c * n^k
 * becomes a STRAIGHT line with slope k. So:
 *   - O(n^2) algorithms (Insertion Sort, Quick Sort on sorted input) rise with slope ~2
 *   - O(n log n) algorithms rise with slope just above 1
 * This lets you read the growth rate straight off the graph, which is exactly
 * the "compare measured growth with expected complexity" part of the report.
 *
 * Owner: Mohammad Atef Azem
 */
public class ChartPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    /** One colour per algorithm, same order as SortAlgorithm.all(). */
    private static final Map<String, Color> COLORS = new LinkedHashMap<>();
    static {
        COLORS.put("Insertion Sort", new Color(0xD8, 0x5A, 0x30));
        COLORS.put("Merge Sort", new Color(0x37, 0x8A, 0xDD));
        COLORS.put("Quick Sort", new Color(0x7F, 0x77, 0xDD));
        COLORS.put("Heap Sort", new Color(0x1D, 0x9E, 0x75));
    }

    private static final int LEFT = 80, RIGHT = 170, TOP = 40, BOTTOM = 60;

    private final transient List<BenchmarkResult> results;
    private Pattern pattern = Pattern.RANDOM;
    private boolean logScale = false;

    public ChartPanel(List<BenchmarkResult> results) {
        this.results = new ArrayList<>(results);
        setPreferredSize(new Dimension(900, 520));
        setBackground(Color.WHITE);
    }

    public void setPattern(Pattern pattern) {
        this.pattern = pattern;
        repaint();
    }

    public void setLogScale(boolean logScale) {
        this.logScale = logScale;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Group this pattern's results by algorithm
        Map<String, List<BenchmarkResult>> lines = new LinkedHashMap<>();
        for (String name : COLORS.keySet()) {
            lines.put(name, new ArrayList<>());
        }
        double maxN = 1, maxT = 0, minN = Double.MAX_VALUE, minT = Double.MAX_VALUE;
        for (BenchmarkResult r : results) {
            if (r.getPattern() != pattern) {
                continue;
            }
            lines.computeIfAbsent(r.getAlgorithm(), k -> new ArrayList<>()).add(r);
            maxN = Math.max(maxN, r.getSize());
            minN = Math.min(minN, r.getSize());
            maxT = Math.max(maxT, r.getAverageMs());
            minT = Math.min(minT, Math.max(r.getAverageMs(), 0.001));
        }

        int w = getWidth() - LEFT - RIGHT;
        int h = getHeight() - TOP - BOTTOM;

        g2.setColor(Color.DARK_GRAY);
        g2.setFont(getFont().deriveFont(Font.BOLD, 15f));
        g2.drawString("Average sorting time vs input size - " + pattern + " input"
                + (logScale ? "  (log-log)" : ""), LEFT, 24);

        if (maxT == 0) {
            g2.setFont(getFont().deriveFont(13f));
            g2.drawString("No results for this pattern.", LEFT, TOP + 30);
            return;
        }

        Axis x = logScale ? Axis.log(minN, maxN) : Axis.linear(0, maxN);
        Axis y = logScale ? Axis.log(minT, maxT) : Axis.linear(0, maxT);

        drawAxes(g2, x, y, w, h);

        // One line + dots per algorithm
        g2.setStroke(new BasicStroke(2.2f));
        int legendY = TOP + 10;
        for (Map.Entry<String, List<BenchmarkResult>> e : lines.entrySet()) {
            List<BenchmarkResult> pts = e.getValue();
            if (pts.isEmpty()) {
                continue;
            }
            pts.sort((a, b) -> Integer.compare(a.getSize(), b.getSize()));
            Color c = COLORS.getOrDefault(e.getKey(), Color.BLACK);
            g2.setColor(c);

            int prevX = -1, prevY = -1;
            for (BenchmarkResult r : pts) {
                int px = LEFT + (int) Math.round(x.position(r.getSize()) * w);
                int py = TOP + h - (int) Math.round(y.position(Math.max(r.getAverageMs(), 0.001)) * h);
                if (prevX >= 0) {
                    g2.drawLine(prevX, prevY, px, py);
                }
                g2.fillOval(px - 4, py - 4, 8, 8);
                prevX = px;
                prevY = py;
            }

            // Legend entry
            int lx = getWidth() - RIGHT + 20;
            g2.fillRect(lx, legendY - 9, 14, 10);
            g2.setColor(Color.DARK_GRAY);
            g2.setFont(getFont().deriveFont(13f));
            g2.drawString(e.getKey(), lx + 20, legendY);
            legendY += 22;
        }
    }

    private void drawAxes(Graphics2D g2, Axis x, Axis y, int w, int h) {
        g2.setFont(getFont().deriveFont(11f));
        FontMetrics fm = g2.getFontMetrics();

        // Grid lines + tick labels
        for (double t : y.ticks()) {
            int py = TOP + h - (int) Math.round(y.position(t) * h);
            g2.setColor(new Color(0xEE, 0xEE, 0xEE));
            g2.drawLine(LEFT, py, LEFT + w, py);
            g2.setColor(Color.GRAY);
            String s = formatNumber(t);
            g2.drawString(s, LEFT - 8 - fm.stringWidth(s), py + 4);
        }
        for (double t : x.ticks()) {
            int px = LEFT + (int) Math.round(x.position(t) * w);
            g2.setColor(new Color(0xEE, 0xEE, 0xEE));
            g2.drawLine(px, TOP, px, TOP + h);
            g2.setColor(Color.GRAY);
            String s = formatNumber(t);
            g2.drawString(s, px - fm.stringWidth(s) / 2, TOP + h + 18);
        }

        // Axis lines
        g2.setColor(Color.DARK_GRAY);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawLine(LEFT, TOP + h, LEFT + w, TOP + h);
        g2.drawLine(LEFT, TOP, LEFT, TOP + h);

        // Axis titles (with units, as the report requires)
        g2.setFont(getFont().deriveFont(13f));
        String xTitle = "Input size n (number of elements)";
        g2.drawString(xTitle, LEFT + w / 2 - g2.getFontMetrics().stringWidth(xTitle) / 2, TOP + h + 45);
        Graphics2D rotated = (Graphics2D) g2.create();
        rotated.rotate(-Math.PI / 2);
        String yTitle = "Average time (ms)";
        rotated.drawString(yTitle, -(TOP + h / 2) - g2.getFontMetrics().stringWidth(yTitle) / 2, 22);
        rotated.dispose();
    }

    private static String formatNumber(double v) {
        if (v >= 1_000_000 && v % 1_000_000 == 0) {
            return (long) (v / 1_000_000) + "M";
        }
        if (v >= 1_000 && v % 1_000 == 0) {
            return (long) (v / 1_000) + "k";
        }
        if (v >= 1) {
            return String.format("%,.0f", v);
        }
        // e.g. 0.1, 0.01 - rounded to 3 significant digits, trailing zeros removed
        return java.math.BigDecimal.valueOf(v).round(new java.math.MathContext(3))
                .stripTrailingZeros().toPlainString();
    }

    /** Maps data values to positions 0..1 on an axis, linear or logarithmic. */
    private static final class Axis {
        private final double min, max;
        private final boolean log;

        private Axis(double min, double max, boolean log) {
            this.min = min;
            this.max = max;
            this.log = log;
        }

        static Axis linear(double min, double max) {
            double step = niceStep(max - min);
            return new Axis(min, Math.ceil(max / step) * step, false);
        }

        static Axis log(double min, double max) {
            return new Axis(Math.pow(10, Math.floor(Math.log10(min))),
                            Math.pow(10, Math.ceil(Math.log10(max))), true);
        }

        double position(double v) {
            if (log) {
                return (Math.log10(v) - Math.log10(min)) / (Math.log10(max) - Math.log10(min));
            }
            return (v - min) / (max - min);
        }

        List<Double> ticks() {
            List<Double> t = new ArrayList<>();
            if (log) {
                for (double v = min; v <= max * 1.0001; v *= 10) {
                    t.add(v);
                }
            } else {
                double step = niceStep(max - min);
                for (double v = min; v <= max + step / 2; v += step) {
                    t.add(v);
                }
            }
            return t;
        }

        /** A "nice" tick step (1, 2 or 5 times a power of ten) giving about 5-10 ticks. */
        private static double niceStep(double range) {
            if (range <= 0) {
                return 1;
            }
            double raw = range / 6;
            double mag = Math.pow(10, Math.floor(Math.log10(raw)));
            double f = raw / mag;
            double nice = f < 1.5 ? 1 : f < 3 ? 2 : f < 7 ? 5 : 10;
            return nice * mag;
        }
    }

    /** Opens the chart in its own window with pattern and scale controls. */
    public static void show(List<BenchmarkResult> results) {
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.out.println("No screen available - open results/benchmark_results.csv in Excel instead.");
            return;
        }
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Benchmark results - CCS 270");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            ChartPanel chart = new ChartPanel(results);
            JComboBox<Pattern> patternBox = new JComboBox<>(Pattern.values());
            patternBox.addActionListener(e -> chart.setPattern((Pattern) patternBox.getSelectedItem()));
            JCheckBox logBox = new JCheckBox("Log-log scale");
            logBox.addActionListener(e -> chart.setLogScale(logBox.isSelected()));

            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
            controls.add(new JLabel("Input pattern:"));
            controls.add(patternBox);
            controls.add(logBox);

            frame.setLayout(new BorderLayout());
            frame.add(controls, BorderLayout.NORTH);
            frame.add(chart, BorderLayout.CENTER);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
