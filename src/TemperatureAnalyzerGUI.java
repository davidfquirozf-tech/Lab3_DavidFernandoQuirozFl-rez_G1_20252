import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class TemperatureAnalyzerGUI extends JFrame {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ListaEnlazada<Registro> datos = new ListaEnlazada<>();

    private JSpinner spinnerInicio;
    private JSpinner spinnerFin;
    private JTextField txtCiudad;
    private JComboBox<String> comboCiudades;
    private JButton btnMostrar;

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextArea txtResumen;

    private BarChartPanel barPanel;
    private LineChartPanel linePanel;

    public TemperatureAnalyzerGUI() {
        super("Analizador de Temperaturas - Corregido");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        try {
            datos = CSVLoader.cargar("temperaturas.csv");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo cargar 'temperaturas.csv':\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            datos = new ListaEnlazada<>();
        }

        buildUI();
        mostrarHistorial();
    }

    private void buildUI() {
        LocalDate min = AnalisisConLista.minFecha(datos).orElse(LocalDate.now());
        LocalDate max = AnalisisConLista.maxFecha(datos).orElse(LocalDate.now());
        if (max.isBefore(min)) { LocalDate t = min; min = max; max = t; }

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        spinnerInicio = createDateSpinner(min, min, max);
        spinnerFin = createDateSpinner(max, min, max);

        spinnerInicio.addChangeListener(e -> ensureInicioLeFin());
        spinnerFin.addChangeListener(e -> ensureInicioLeFin());

        top.add(new JLabel("Inicio:"));
        top.add(spinnerInicio);
        top.add(new JLabel("Fin:"));
        top.add(spinnerFin);

        txtCiudad = new JTextField(14);
        comboCiudades = new JComboBox<>();
        comboCiudades.addItem("Todas");
        AnalisisConLista.ciudades(datos).forEach(comboCiudades::addItem);
        comboCiudades.addActionListener(e -> {
            String sel = (String) comboCiudades.getSelectedItem();
            if (sel != null && !sel.equals("Todas")) txtCiudad.setText(sel);
            else txtCiudad.setText("");
        });

        top.add(new JLabel("Ciudad:"));
        top.add(txtCiudad);
        top.add(new JLabel("O elegir:"));
        top.add(comboCiudades);

        btnMostrar = new JButton("Mostrar historial");
        btnMostrar.addActionListener(e -> mostrarHistorial());
        top.add(btnMostrar);

        tableModel = new DefaultTableModel(new Object[]{"Ciudad","Fecha","Temperatura"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(480, 300));
        tableScroll.setBorder(BorderFactory.createTitledBorder("Tabla (filtrada)"));

        txtResumen = new JTextArea();
        txtResumen.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        txtResumen.setEditable(false);
        JScrollPane resumenScroll = new JScrollPane(txtResumen);
        resumenScroll.setPreferredSize(new Dimension(480, 300));
        resumenScroll.setBorder(BorderFactory.createTitledBorder("Resumen (texto)"));

        JPanel left = new JPanel(new GridLayout(2,1,6,6));
        left.add(tableScroll);
        left.add(resumenScroll);

        barPanel = new BarChartPanel();
        linePanel = new LineChartPanel();
        barPanel.setBorder(BorderFactory.createTitledBorder("Promedio por ciudad"));
        linePanel.setBorder(BorderFactory.createTitledBorder("Histórico"));

        JPanel right = new JPanel(new GridLayout(2,1,6,6));
        right.add(barPanel);
        right.add(linePanel);

        JPanel center = new JPanel(new BorderLayout(10,10));
        center.add(left, BorderLayout.CENTER);
        center.add(right, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int r = table.getSelectedRow();
                    if (r >= 0) {
                        String ciudad = (String) tableModel.getValueAt(r, 0);
                        txtCiudad.setText(ciudad);
                        comboCiudades.setSelectedItem(ciudad);
                        mostrarHistorial();
                    }
                }
            }
        });
    }

    private JSpinner createDateSpinner(LocalDate value, LocalDate min, LocalDate max) {
        Date v = java.util.Date.from(value.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date mn = java.util.Date.from(min.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date mx = java.util.Date.from(max.atStartOfDay(ZoneId.systemDefault()).toInstant());
        SpinnerDateModel model = new SpinnerDateModel(v, mn, mx, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        return spinner;
    }

    private void ensureInicioLeFin() {
        LocalDate inicio = spinnerToLocalDate(spinnerInicio);
        LocalDate fin = spinnerToLocalDate(spinnerFin);
        if (inicio.isAfter(fin)) {
            setSpinnerDate(spinnerFin, inicio);
        }
    }

    private void setSpinnerDate(JSpinner spinner, LocalDate date) {
        Date d = java.util.Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        spinner.setValue(d);
    }

    private LocalDate spinnerToLocalDate(JSpinner spinner) {
        Date d = (Date) spinner.getValue();
        return Instant.ofEpochMilli(d.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void mostrarHistorial() {
        LocalDate inicio = spinnerToLocalDate(spinnerInicio);
        LocalDate fin = spinnerToLocalDate(spinnerFin);
        if (fin.isBefore(inicio)) {
            LocalDate tmp = inicio; inicio = fin; fin = tmp;
            setSpinnerDate(spinnerInicio, inicio);
            setSpinnerDate(spinnerFin, fin);
        }

        final LocalDate start = inicio;
        final LocalDate end = fin;

        String ciudadFilter = txtCiudad.getText().trim();
        boolean filtrarCiudad = !ciudadFilter.isEmpty();

        List<Registro> filtrados = datos.filter(r -> {
            boolean enRango = !r.fecha.isBefore(start) && !r.fecha.isAfter(end);
            if (!enRango) return false;
            if (!filtrarCiudad) return true;
            return r.ciudad.toLowerCase().contains(ciudadFilter.toLowerCase());
        }).toList();

        tableModel.setRowCount(0);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Registros entre %s y %s (total: %d)%n", start.format(FMT), end.format(FMT), filtrados.size()));
        sb.append("------------------------------------------------------------\n");
        for (Registro r : filtrados) {
            tableModel.addRow(new Object[]{ r.ciudad, r.fecha.format(FMT), String.format("%.2f", r.temperatura) });
            sb.append(String.format("%-12s %10s %8.2f°C%n", r.ciudad, r.fecha.format(FMT), r.temperatura));
        }
        txtResumen.setText(sb.toString());

        Map<String, Double> proms = AnalisisConLista.promedioPorCiudad(datos, start, end);
        barPanel.setData(proms, String.format("Promedio por ciudad (%s - %s)", start.format(FMT), end.format(FMT)));

        String comboSel = (String) comboCiudades.getSelectedItem();
        List<Registro> serie = new ArrayList<>();

        if (comboSel != null && !comboSel.equals("Todas") && (ciudadFilter.isEmpty() || comboSel.equalsIgnoreCase(ciudadFilter))) {
            serie = AnalisisConLista.historicoCiudad(datos, comboSel, start, end);
        } else if (filtrarCiudad) {
            Map<LocalDate, Double> porFecha = new TreeMap<>();
            LocalDate d = start;
            while (!d.isAfter(end)) {
                final LocalDate cur = d;
                List<Registro> regs = datos.filter(r -> r.fecha.equals(cur) && r.ciudad.toLowerCase().contains(ciudadFilter.toLowerCase())).toList();
                if (!regs.isEmpty()) {
                    double avg = regs.stream().mapToDouble(r -> r.temperatura).average().orElse(Double.NaN);
                    porFecha.put(cur, avg);
                }
                d = d.plusDays(1);
            }
            for (Map.Entry<LocalDate, Double> e : porFecha.entrySet()) serie.add(new Registro("Promedio", e.getKey(), e.getValue()));
        } else {
            Map<LocalDate, Double> porFecha = new TreeMap<>();
            LocalDate d = start;
            while (!d.isAfter(end)) {
                final LocalDate cur = d;
                List<Registro> regs = datos.filter(r -> r.fecha.equals(cur)).toList();
                if (!regs.isEmpty()) {
                    double avg = regs.stream().mapToDouble(r -> r.temperatura).average().orElse(Double.NaN);
                    porFecha.put(cur, avg);
                }
                d = d.plusDays(1);
            }
            for (Map.Entry<LocalDate, Double> e : porFecha.entrySet()) serie.add(new Registro("Promedio", e.getKey(), e.getValue()));
        }

        linePanel.setData(serie, "Histórico (" + (filtrarCiudad ? ciudadFilter : "Todas") + ") " + String.format("(%s - %s)", start.format(FMT), end.format(FMT)));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TemperatureAnalyzerGUI g = new TemperatureAnalyzerGUI();
            g.setVisible(true);
        });
    }
}