import java.time.LocalDate;

public class RegistroServicio {
    private final LocalDate fecha;
    private final TipoServicio tipoServicio;
    private final TipoVehiculo tipoVehiculo;
    private final Empleado empleado;
    private final double precio;

    public RegistroServicio(LocalDate fecha, TipoServicio tipoServicio, TipoVehiculo tipoVehiculo, Empleado empleado, double precio) {
        this.fecha = fecha;
        this.tipoServicio = tipoServicio;
        this.tipoVehiculo = tipoVehiculo;
        this.empleado = empleado;
        this.precio = precio;
    }

    public java.time.LocalDate getFecha() {
        return fecha;
    }

    public TipoServicio getTipoServicio() {
        return tipoServicio;
    }

    public TipoVehiculo getTipoVehiculo() {
        return tipoVehiculo;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public double getPrecio() {
        return precio;
    }
}
