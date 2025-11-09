import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class BarChartPanel extends JPanel {
    private Map<String, Double> data;
    private String title = "";

    public BarChartPanel() {
        setPreferredSize(new Dimension(600, 300));
    }

    public void setData(Map<String, Double> data, String title) {
        this.data = data;
        this.title = title;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data == null || data.isEmpty()) {
            g.drawString("No hay datos para mostrar", 20, 20);
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        int w = getWidth(), h = getHeight();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // titulo
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14f));
        g2.drawString(title, 10, 20);

        double max = data.values().stream().mapToDouble(d -> d).max().orElse(1.0);
        int paddingTop = 30, paddingBottom = 40, paddingLeft = 80, paddingRight = 20;
        int chartW = w - paddingLeft - paddingRight;
        int chartH = h - paddingTop - paddingBottom;

        int n = data.size();
        int barWidth = Math.max(10, chartW / (n * 2));
        int gap = Math.max(6, (chartW - n * barWidth) / (n + 1));

        int x = paddingLeft + gap;
        g2.setFont(g2.getFont().deriveFont(12f));
        for (Map.Entry<String, Double> e : data.entrySet()) {
            int barH = (int) Math.round((e.getValue() / max) * chartH);
            int y = paddingTop + (chartH - barH);
            g2.setColor(new Color(100, 150, 220));
            g2.fillRect(x, y, barWidth, barH);
            g2.setColor(Color.BLACK);
            g2.drawRect(x, y, barWidth, barH);

            // etiqueta valor encima
            String val = String.format("%.2f", e.getValue());
            int sw = g2.getFontMetrics().stringWidth(val);
            g2.drawString(val, x + (barWidth - sw) / 2, y - 4);

            // etiqueta ciudad
            String city = e.getKey();
            int tx = x + barWidth / 2;
            g2.drawString(city, tx - g2.getFontMetrics().stringWidth(city)/2, paddingTop + chartH + 15);

            x += barWidth + gap;
        }

        // eje y con marcas
        g2.drawLine(paddingLeft - 5, paddingTop, paddingLeft - 5, paddingTop + chartH);
        for (int i = 0; i <= 5; i++) {
            int yy = paddingTop + chartH - (i * chartH / 5);
            double label = max * i / 5.0;
            String lab = String.format("%.1f", label);
            int sw = g2.getFontMetrics().stringWidth(lab);
            g2.drawString(lab, paddingLeft - 10 - sw, yy + 4);
            g2.drawLine(paddingLeft - 7, yy, paddingLeft - 3, yy);
        }
    }
}