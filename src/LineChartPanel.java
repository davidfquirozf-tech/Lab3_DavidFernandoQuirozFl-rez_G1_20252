import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LineChartPanel extends JPanel {
    private java.util.List<Registro> data;
    private String title = "";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public LineChartPanel() {
        setPreferredSize(new Dimension(600, 300));
    }

    public void setData(List<Registro> data, String title) {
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

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14f));
        g2.drawString(title, 10, 20);

        int paddingTop = 30, paddingBottom = 40, paddingLeft = 60, paddingRight = 20;
        int chartW = w - paddingLeft - paddingRight;
        int chartH = h - paddingTop - paddingBottom;

        double minT = data.stream().mapToDouble(r -> r.temperatura).min().orElse(0);
        double maxT = data.stream().mapToDouble(r -> r.temperatura).max().orElse(1);

        int n = data.size();
        double stepX = n == 1 ? chartW / 2.0 : (double) chartW / (n - 1);

        // Draw axes
        g2.drawLine(paddingLeft, paddingTop, paddingLeft, paddingTop + chartH);
        g2.drawLine(paddingLeft, paddingTop + chartH, paddingLeft + chartW, paddingTop + chartH);

        // plot points and lines
        int prevX = -1, prevY = -1;
        g2.setColor(new Color(200, 80, 80));
        for (int i = 0; i < n; i++) {
            Registro r = data.get(i);
            int x = paddingLeft + (int) Math.round(i * stepX);
            int y = paddingTop + (int) Math.round((maxT - r.temperatura) / (maxT - minT) * chartH);
            g2.fillOval(x - 3, y - 3, 6, 6);
            if (prevX != -1) {
                g2.drawLine(prevX, prevY, x, y);
            }
            prevX = x; prevY = y;
            String df = r.fecha.format(FMT);
            int sw = g2.getFontMetrics().stringWidth(df);
            g2.drawString(df, x - sw/2, paddingTop + chartH + 15);
        }

        // y axis labels
        g2.setColor(Color.BLACK);
        for (int i = 0; i <= 5; i++) {
            int yy = paddingTop + chartH - (i * chartH / 5);
            double label = minT + (maxT - minT) * i / 5.0;
            String lab = String.format("%.1f", label);
            int sw = g2.getFontMetrics().stringWidth(lab);
            g2.drawString(lab, paddingLeft - sw - 8, yy + 4);
        }
    }
}