import java.time.LocalDate;
import java.util.*;

/**
 * Clase de utilidades para analizar una ListaEnlazada<Registro>.
 * Contiene: promedios por ciudad en un rango, extremos por fecha,
 * histórico por ciudad, listado de ciudades, min/max fecha y
 * método para imprimir una gráfica ASCII en consola.
 */
public class AnalisisConLista {

    // Devuelve Map<ciudad, promedio> para registros dentro del rango [inicio, fin]
    public static Map<String, Double> promedioPorCiudad(ListaEnlazada<Registro> datos, LocalDate inicio, LocalDate fin){
        ListaEnlazada<Registro> filtrada = datos.filter(r -> !r.fecha.isBefore(inicio) && !r.fecha.isAfter(fin));

        class Acum { double suma=0; int cnt=0; }

        Map<String, Acum> map = filtrada.reduce(new HashMap<String, Acum>(), (acc, r) -> {
            Acum a = acc.get(r.ciudad);
            if (a == null) { a = new Acum(); acc.put(r.ciudad, a); }
            a.suma += r.temperatura; a.cnt++;
            return acc;
        });

        Map<String, Double> promedios = new TreeMap<>(); // orden alfabético para presentación
        for (Map.Entry<String, Acum> e : map.entrySet()) {
            promedios.put(e.getKey(), e.getValue().suma / e.getValue().cnt);
        }
        return promedios;
    }

    // Devuelve Optional<Registro> con la ciudad más calurosa en la fecha dada
    public static Optional<Registro> masCalurosaEnFecha(ListaEnlazada<Registro> datos, LocalDate fecha){
        ListaEnlazada<Registro> porFecha = datos.filter(r -> r.fecha.equals(fecha));
        return porFecha.reduce(Optional.empty(), (opt, r) -> {
            if (!opt.isPresent() || r.temperatura > opt.get().temperatura) return Optional.of(r);
            return opt;
        });
    }

    // Devuelve Optional<Registro> con la ciudad más fría en la fecha dada
    public static Optional<Registro> masFriaEnFecha(ListaEnlazada<Registro> datos, LocalDate fecha){
        ListaEnlazada<Registro> porFecha = datos.filter(r -> r.fecha.equals(fecha));
        return porFecha.reduce(Optional.empty(), (opt, r) -> {
            if (!opt.isPresent() || r.temperatura < opt.get().temperatura) return Optional.of(r);
            return opt;
        });
    }

    // Devuelve lista de registros de una ciudad ordenados por fecha (ascendente) y filtrados por rango
    public static List<Registro> historicoCiudad(ListaEnlazada<Registro> datos, String ciudad, LocalDate inicio, LocalDate fin){
        ListaEnlazada<Registro> filtrada = datos.filter(r -> r.ciudad.equalsIgnoreCase(ciudad)
                && !r.fecha.isBefore(inicio) && !r.fecha.isAfter(fin));
        List<Registro> out = filtrada.toList();
        out.sort(Comparator.comparing(r -> r.fecha));
        return out;
    }

    // Obtener conjunto de ciudades en los datos (ordenado)
    public static Set<String> ciudades(ListaEnlazada<Registro> datos){
        Set<String> s = new TreeSet<>();
        datos.forEachNode(r -> s.add(r.ciudad));
        return s;
    }

    // Obtener min y max fecha en datos
    public static Optional<LocalDate> minFecha(ListaEnlazada<Registro> datos){
        return datos.reduce(Optional.empty(), (opt, r) -> {
            if (!opt.isPresent() || r.fecha.isBefore(opt.get())) return Optional.of(r.fecha);
            return opt;
        });
    }
    public static Optional<LocalDate> maxFecha(ListaEnlazada<Registro> datos){
        return datos.reduce(Optional.empty(), (opt, r) -> {
            if (!opt.isPresent() || r.fecha.isAfter(opt.get())) return Optional.of(r.fecha);
            return opt;
        });
    }

    // -----------------------------------------------------
    // Método adicional: imprimir gráfico ASCII en consola
    // -----------------------------------------------------
    public static void imprimirGraficaASCII(Map<String, Double> promedios) {
        if (promedios == null || promedios.isEmpty()) {
            System.out.println("No hay datos para mostrar en este rango.");
            return;
        }

        System.out.println("\nGráfica de barras (promedio de temperatura por ciudad):");
        double max = promedios.values().stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
        if (max <= 0.0) { // evitar división por cero
            for (Map.Entry<String, Double> entry : promedios.entrySet()) {
                System.out.printf("%-15s | %.2f°C%n", entry.getKey(), entry.getValue());
            }
            return;
        }

        for (Map.Entry<String, Double> entry : promedios.entrySet()) {
            String ciudad = entry.getKey();
            double valor = entry.getValue();
            int barras = (int) Math.round((valor / max) * 40); // escala: 40 caracteres = valor máximo
            if (barras < 1) barras = 1;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < barras; i++) sb.append('*'); // usamos '*' para máxima compatibilidad
            System.out.printf("%-15s | %-40s %6.2f°C%n", ciudad, sb.toString(), valor);
        }
    }
}