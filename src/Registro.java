import java.time.LocalDate;

public class Registro {
    public final String ciudad;
    public final LocalDate fecha;
    public final double temperatura;

    public Registro(String ciudad, LocalDate fecha, double temperatura) {
        this.ciudad = ciudad;
        this.fecha = fecha;
        this.temperatura = temperatura;
    }

    @Override
    public String toString() {
        return ciudad + "," + fecha + "," + temperatura;
    }
}