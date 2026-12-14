import javax.swing.*;
import java.awt.*;

/**
 * A custom component that renders comparison bar charts for Greedy and DP metrics.
 * Designed with a premium dark dashboard aesthetic.
 */
public class ModernChartPanel extends JPanel {

    private AllocationResult greedyResult;
    private AllocationResult dpResult;

    // Theme Colors
    private static final Color BG_COLOR = new Color(30, 30, 36);
    private static final Color CARD_BG = new Color(24, 24, 28);
    private static final Color GRID_COLOR = new Color(45, 45, 52);
    private static final Color TEXT_PRIMARY = new Color(243, 244, 246);
    private static final Color TEXT_MUTED = new Color(156, 163, 175);
    
    // Bar Colors
    private static final Color GREEDY_BAR_START = new Color(59, 130, 246); // Blue
    private static final Color GREEDY_BAR_END = new Color(29, 78, 216);
    private static final Color DP_BAR_START = new Color(139, 92, 246);    // Purple
    private static final Color DP_BAR_END = new Color(109, 40, 217);

    public ModernChartPanel() {
        setBackground(BG_COLOR);
        setPreferredSize(new Dimension(800, 500));
    }

    public void setResults(AllocationResult greedy, AllocationResult dp) {
        this.greedyResult = greedy;
        this.dpResult = dp;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g;
        // Enable high-quality anti-aliased rendering
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // If no results are available, show a placeholder
        if (greedyResult == null || dpResult == null) {
            drawPlaceholder(g2d, width, height);
            return;
        }

        // Layout parameters
        int padding = 20;
        int cardWidth = (width - padding * 3) / 2;
        int cardHeight = (height - padding * 3) / 2;

        // Draw 4 Comparison Cards
        // 1. Top-Left: Execution Time
        drawChartCard(g2d, padding, padding, cardWidth, cardHeight, 
                "Execution Time", 
                greedyResult.getExecutionTimeNano(), 
                dpResult.getExecutionTimeNano(), 
                MetricType.TIME);

        // 2. Top-Right: Memory Usage
        drawChartCard(g2d, padding * 2 + cardWidth, padding, cardWidth, cardHeight, 
                "Memory Usage", 
                greedyResult.getMemoryUsedBytes(), 
                dpResult.getMemoryUsedBytes(), 
                MetricType.MEMORY);

        // 3. Bottom-Left: Operations Count
        drawChartCard(g2d, padding, padding * 2 + cardHeight, cardWidth, cardHeight, 
                "Operations Count", 
                greedyResult.getOperationsCount(), 
                dpResult.getOperationsCount(), 
                MetricType.COUNT);

        // 4. Bottom-Right: Resource Utilization
        drawChartCard(g2d, padding * 2 + cardWidth, padding * 2 + cardHeight, cardWidth, cardHeight, 
                "Resource Utilization", 
                greedyResult.getResourceUtilization(), 
                dpResult.getResourceUtilization(), 
                MetricType.PERCENT);
    }

    private void drawPlaceholder(Graphics2D g2d, int w, int h) {
        g2d.setColor(TEXT_MUTED);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 18));
        String text = "Please enter disaster data and run the allocation simulation.";
        int strW = g2d.getFontMetrics().stringWidth(text);
        g2d.drawString(text, (w - strW) / 2, h / 2);
    }

    private enum MetricType {
        TIME, MEMORY, COUNT, PERCENT
    }

    private void drawChartCard(Graphics2D g2d, int x, int y, int w, int h, 
                              String title, double greedyVal, double dpVal, MetricType type) {
        // Draw card background
        g2d.setColor(CARD_BG);
        g2d.fillRoundRect(x, y, w, h, 15, 15);
        g2d.setColor(GRID_COLOR);
        g2d.drawRoundRect(x, y, w, h, 15, 15);

        // Title
        g2d.setColor(TEXT_PRIMARY);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString(title, x + 15, y + 25);

        // Chart area setup
        int chartX = x + 30;
        int chartY = y + 45;
        int chartW = w - 60;
        int chartH = h - 80;

        // Draw grid lines
        g2d.setColor(GRID_COLOR);
        g2d.drawLine(chartX, chartY + chartH, chartX + chartW, chartY + chartH); // Baseline
        g2d.drawLine(chartX, chartY, chartX, chartY + chartH); // Y-axis

        // Determine scaling
        double maxVal = Math.max(greedyVal, dpVal);
        if (maxVal == 0) maxVal = 1.0;

        // Bar layout parameters
        int barGap = 15;
        int barHeight = (chartH - barGap * 3) / 2;

        // 1. Draw Greedy Bar (Top Bar)
        int greedyBarW = (int) ((greedyVal / maxVal) * chartW);
        if (greedyBarW < 4 && greedyVal > 0) greedyBarW = 4; // minimum visible bar
        
        int greedyBarY = chartY + barGap;
        GradientPaint greedyGrad = new GradientPaint(
                chartX, greedyBarY, GREEDY_BAR_START,
                chartX + greedyBarW, greedyBarY + barHeight, GREEDY_BAR_END);
        g2d.setPaint(greedyGrad);
        g2d.fillRoundRect(chartX, greedyBarY, greedyBarW, barHeight, 5, 5);

        // Greedy Value Text
        g2d.setColor(TEXT_PRIMARY);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        String greedyStr = formatVal(greedyVal, type) + " (Greedy)";
        g2d.drawString(greedyStr, chartX + 5, greedyBarY - 3);

        // 2. Draw DP Bar (Bottom Bar)
        int dpBarW = (int) ((dpVal / maxVal) * chartW);
        if (dpBarW < 4 && dpVal > 0) dpBarW = 4;

        int dpBarY = chartY + barGap * 2 + barHeight;
        GradientPaint dpGrad = new GradientPaint(
                chartX, dpBarY, DP_BAR_START,
                chartX + dpBarW, dpBarY + barHeight, DP_BAR_END);
        g2d.setPaint(dpGrad);
        g2d.fillRoundRect(chartX, dpBarY, dpBarW, barHeight, 5, 5);

        // DP Value Text
        g2d.setColor(TEXT_PRIMARY);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        String dpStr = formatVal(dpVal, type) + " (Dynamic Programming)";
        g2d.drawString(dpStr, chartX + 5, dpBarY - 3);
    }

    private String formatVal(double val, MetricType type) {
        switch (type) {
            case TIME:
                if (val < 1000) {
                    return String.format("%.0f ns", val);
                } else if (val < 1000000) {
                    return String.format("%.2f µs", val / 1000.0);
                } else {
                    return String.format("%.2f ms", val / 1000000.0);
                }
            case MEMORY:
                if (val < 1024) {
                    return String.format("%.0f B", val);
                } else if (val < 1048576) {
                    return String.format("%.2f KB", val / 1024.0);
                } else {
                    return String.format("%.2f MB", val / 1048576.0);
                }
            case PERCENT:
                return String.format("%.2f%%", val);
            case COUNT:
            default:
                return String.format("%,.0f ops", val);
        }
    }
}
