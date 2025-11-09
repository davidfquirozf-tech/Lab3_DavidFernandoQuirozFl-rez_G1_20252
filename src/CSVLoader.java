import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class CSVLoader {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Carga CSV; lanza IOException si no existe o falla
    public static ListaEnlazada<Registro> cargar(String ruta) throws IOException {
        Path p = Paths.get(ruta);
        if (!Files.exists(p)) throw new FileNotFoundException("Archivo no encontrado: " + p.toAbsolutePath());
        ListaEnlazada<Registro> lista = new ListaEnlazada<>();
        try (BufferedReader br = Files.newBufferedReader(p)) {
            String line = br.readLine(); // cabecera
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] pz = line.split(",", -1);
                if (pz.length < 3) continue;
                String ciudad = pz[0].trim();
                LocalDate fecha = LocalDate.parse(pz[1].trim(), FMT);
                double temp = Double.parseDouble(pz[2].trim().replace(",", "."));
                lista.add(new Registro(ciudad, fecha, temp));
            }
        }
        return lista;
    }
}