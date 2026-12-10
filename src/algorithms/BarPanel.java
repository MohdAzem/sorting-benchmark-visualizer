package visualizer;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Dimension;
/**
 * Bar Panel (graphical representation of the array).
 * Idea:
 *   1. Represent every array element as a vertical bar.
 *   2. Calculate the height of each bar based on its value.
 *   3. Highlight elements during comparisons and swaps.
 *   4. Mark elements that reach their final sorted positions.
 *   5. Repaint the panel after every sorting operation.
 * Colors:
 *   Blue   - normal element
 *   Yellow - elements being compared
 *   Red    - elements being swapped or written
 *   Orange - pivot element (Quick Sort)
 *   Green  - element in its final sorted position
 * Drawing time  O(n) - visits every element in the array
 * Space         O(n) - stores values and sorted positions
 * This class only handles drawing and visual updates.
 * The actual sorting is performed by the algorithm classes.
 * Owner: Abdullah Salah Alshatti
 */
public class BarPanel extends JPanel {
    private int[] array;
    private boolean[] sorted;
    private int first = -1;
    private int second = -1;
    private int pivot = -1;
    private Color highlightColor = Color.YELLOW;
    public BarPanel() {
        this(new int[0]);
    }
    public BarPanel(int[] array) {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 400));
        setArray(array);
    }
    public void setArray(int[] array) {
        this.array = array.clone();
        this.sorted = new boolean[array.length];
        first = -1;
        second = -1;
        pivot = -1;
        repaint();
    }
    public void compare(int i, int j) {
        first = i;
        second = j;
        highlightColor = Color.YELLOW;
        repaint();
    }
    public void swap(int i, int j) {
        int temp = array[i];
        array[i] = array[j];
        array[j] = temp;
        if (pivot == i) {
            pivot = j;
        } else if (pivot == j) {
            pivot = i;
        }
        first = i;
        second = j;
        highlightColor = Color.RED;
        repaint();
    }
    public void write(int index, int value) {
        array[index] = value;
        first = index;
        second = -1;
        highlightColor = Color.RED;
        repaint();
    }
    public void setPivot(int index) {
        pivot = index;
        first = -1;
        second = -1;
        repaint();
    }
    public void markSorted(int index) {
        sorted[index] = true;
        if (pivot == index) {
            pivot = -1;
        }
        first = -1;
        second = -1;
        repaint();
    }
    public void markAllSorted() {
        for (int i = 0; i < sorted.length; i++) {
            sorted[i] = true;
        }
        first = -1;
        second = -1;
        pivot = -1;
        repaint();
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (array.length == 0) {
            return;
        }
        int width = getWidth();
        int height = getHeight();
        double barWidth = (double) width / array.length;
        int max = 1;
        for (int value : array) {
            if (value > max) {
                max = value;
            }
        }
        for (int i = 0; i < array.length; i++) {
            
            int barHeight = (int) (
                (double) array[i] / max * (height - 20)
            );

            barHeight = Math.max(0, barHeight);

            int x = (int) (i * barWidth);
            int y = height - barHeight;
            if (sorted[i]) {
                g.setColor(new Color(46, 160, 67));
            } else if (i == first || i == second) {
                g.setColor(highlightColor);
            } else if (i == pivot) {
                g.setColor(Color.ORANGE);
            } else {
                g.setColor(new Color(65, 105, 225));
            }

            g.fillRect(
                x, y,
                Math.max(1, (int) barWidth - 2),
                barHeight
            );
        }
    }
}