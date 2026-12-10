package visualizer;
import algorithms.SortAlgorithm;
import algorithms.SortListener;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
/**
 * Sorting Visualizer (Java Swing graphical interface).
 * Idea:
 *   1. Generate an array containing random integer values.
 *   2. Allow the user to select a sorting algorithm.
 *   3. Run the algorithm with a SortListener to record steps.
 *   4. Replay the recorded steps using a Swing Timer.
 *   5. Update the BarPanel after each operation.
 * All four algorithms use the same SortAlgorithm interface,
 * so the visualizer does not need separate sorting methods.
 * The listener records comparisons, swaps, writes, pivots
 * and elements that reach their final sorted positions.
 * A Swing Timer controls the animation speed without
 * freezing the graphical interface during playback.
 * Execution time is measured separately without animation
 * so that drawing and delays do not affect the result.
 * The open() method is called by Main to display the
 * visualizer in a separate window.
 * Owner: Abdullah Salah Alshatti
 */
public class SortVisualizer extends JPanel {
    private int[] array;
    private final BarPanel barPanel;
    private final JComboBox<String> algorithmBox;
    private final JButton generateButton;
    private final JButton sortButton;
    private final JSlider sizeSlider;
    private final JSlider speedSlider;
    private final JLabel statusLabel;
    private final JLabel timeLabel;
    private final JLabel complexityLabel;
    private final List<SortAlgorithm> algorithms;
    private Timer timer;
    public SortVisualizer() {
        
        setLayout(new BorderLayout());

        algorithms = SortAlgorithm.all();

        // Create the algorithm selection menu.
        algorithmBox = new JComboBox<>();

        for (SortAlgorithm algorithm : algorithms) {
            algorithmBox.addItem(algorithm.getName());
        }
        
        generateButton = new JButton("Generate Array");
        sortButton = new JButton("Start Sorting");
        sizeSlider = new JSlider(10, 150, 50);
        speedSlider = new JSlider(1, 100, 50);
        statusLabel = new JLabel("Ready");
        timeLabel = new JLabel("Execution Time: --");
        complexityLabel = new JLabel();
        barPanel = new BarPanel();
        JPanel controls = new JPanel(new FlowLayout());
        controls.add(new JLabel("Algorithm:"));
        controls.add(algorithmBox);
        controls.add(generateButton);
        controls.add(sortButton);
        controls.add(new JLabel("Size:"));
        controls.add(sizeSlider);
        controls.add(new JLabel("Speed:"));
        controls.add(speedSlider);
        JPanel info = new JPanel(new GridLayout(3, 1));
        info.add(statusLabel);
        info.add(timeLabel);
        info.add(complexityLabel);
        add(controls, BorderLayout.NORTH);
        add(barPanel, BorderLayout.CENTER);
        add(info, BorderLayout.SOUTH);

        generateButton.addActionListener(e -> generateArray());
        sortButton.addActionListener(e -> startSorting());
        algorithmBox.addActionListener(e -> updateComplexity());
        sizeSlider.addChangeListener(e -> {
            if (!sizeSlider.getValueIsAdjusting()) {
                generateArray();
            }
        });
        speedSlider.addChangeListener(e -> {
            if (timer != null) {
                timer.setDelay(getDelay());
            }
        });
        generateArray();
        updateComplexity();
    }
    
    private void generateArray() {
        Random random = new Random();
        array = new int[sizeSlider.getValue()];
        for (int i = 0; i < array.length; i++) {
            array[i] = random.nextInt(100) + 1;
        }
        
        barPanel.setArray(array);

        statusLabel.setText(
            "Ready - " + array.length + " elements"
        );

        timeLabel.setText("Execution Time: --");
    }

    private void updateComplexity() {

        SortAlgorithm algorithm =
            algorithms.get(algorithmBox.getSelectedIndex());

        complexityLabel.setText(
            algorithm.getTimeComplexity()
            + " | Space " + algorithm.getSpaceComplexity()
        );
    }
    
    private int getDelay() {
        return 101 - speedSlider.getValue();
    }

    private void startSorting() {

        SortAlgorithm algorithm =
            algorithms.get(algorithmBox.getSelectedIndex());

        int[] benchmarkArray = array.clone();

        long start = System.nanoTime();

        algorithm.sort(benchmarkArray);

        long end = System.nanoTime();

        double milliseconds = (end - start) / 1000000.0;

        timeLabel.setText(
            String.format("Execution Time: %.4f ms", milliseconds)
        );

        int[] workingArray = array.clone();

        List<Runnable> steps = new ArrayList<>();

        SortListener listener = new SortListener() {

            @Override
            public void onCompare(int i, int j) {
                steps.add(() -> barPanel.compare(i, j));
            }

            @Override
            public void onSwap(int i, int j) {
                steps.add(() -> barPanel.swap(i, j));
            }

            @Override
            public void onWrite(int index, int value) {
                steps.add(() -> barPanel.write(index, value));
            }

            @Override
            public void onPivot(int index) {
                steps.add(() -> barPanel.setPivot(index));
            }

            @Override
            public void onSorted(int index) {
                steps.add(() -> barPanel.markSorted(index));
            }
        };

        algorithm.sort(workingArray, listener);

        barPanel.setArray(array);
        generateButton.setEnabled(false);
        sortButton.setEnabled(false);
        algorithmBox.setEnabled(false);
        sizeSlider.setEnabled(false);

        statusLabel.setText(
            "Sorting using " + algorithm.getName()
        );

        final int[] stepIndex = {0};

        timer = new Timer(getDelay(), e -> {

            if (stepIndex[0] < steps.size()) {

                steps.get(stepIndex[0]).run();
                stepIndex[0]++;

            } else {

                timer.stop();

                array = workingArray;

                barPanel.setArray(array);
                barPanel.markAllSorted();

                statusLabel.setText("Sorting completed!");

                generateButton.setEnabled(true);
                sortButton.setEnabled(true);
                algorithmBox.setEnabled(true);
                sizeSlider.setEnabled(true);
            }
        });

        timer.start();
    }

    public static void open() {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame(
                "Sorting Algorithm Benchmark Visualizer"
            );

            SortVisualizer visualizer = new SortVisualizer();

            frame.setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
            );

            frame.setContentPane(visualizer);
            frame.setSize(1200, 600);
            frame.setLocationRelativeTo(null);
            frame.addWindowListener(new WindowAdapter() {

                @Override
                public void windowClosed(WindowEvent e) {
                    if (visualizer.timer != null) {
                        visualizer.timer.stop();
                    }
                }
            });

            frame.setVisible(true);
        });
    }
}