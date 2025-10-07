import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class ControladorLavadero {
    private final ModeloLavadero modelo;
    private final DateTimeFormatter formato = DateTimeFormatter.ISO_LOCAL_DATE;

    public ControladorLavadero(ModeloLavadero modelo) {
        this.modelo = modelo;
    }

    public java.util.List<Empleado> getEmpleados() {
        return modelo.getEmpleados();
    }

    public TipoServicio[] getTiposServicio() {
        return TipoServicio.values();
    }

    public TipoVehiculo[] getTiposVehiculo() {
        return TipoVehiculo.values();
    }

    public String agregarRegistro(String fechaTexto, TipoServicio servicio, TipoVehiculo vehiculo, Empleado empleado) {
        try {
            LocalDate fecha = LocalDate.parse(fechaTexto, formato);
            double precio = modelo.precioDe(servicio, vehiculo);
            modelo.agregarRegistro(new RegistroServicio(fecha, servicio, vehiculo, empleado, precio));
            return null;
        } catch (DateTimeParseException e) {
            return "Fecha inválida. Use formato YYYY-MM-DD.";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public boolean eliminarRegistro(String fechaTexto, String servicioTexto, String empleadoId) {
        try {
            LocalDate fecha = LocalDate.parse(fechaTexto, formato);
            return modelo.eliminarRegistro(fecha, servicioTexto, empleadoId);
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public List<RegistroServicio> registrosEntre(String desde, String hasta) throws DateTimeParseException {
        LocalDate d = LocalDate.parse(desde, formato);
        LocalDate h = LocalDate.parse(hasta, formato);
        return modelo.registrosEntre(d, h);
    }

    public Map<TipoServicio, Double> reportePorServicio(String desde, String hasta) throws DateTimeParseException {
        LocalDate d = LocalDate.parse(desde, formato);
        LocalDate h = LocalDate.parse(hasta, formato);
        return modelo.produccionPorServicio(d, h);
    }

    public Map<Empleado, Double> reportePorEmpleado(String desde, String hasta) throws DateTimeParseException {
        LocalDate d = LocalDate.parse(desde, formato);
        LocalDate h = LocalDate.parse(hasta, formato);
        return modelo.produccionPorEmpleado(d, h);
    }
}
