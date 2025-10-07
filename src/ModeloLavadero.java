import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ModeloLavadero {
    private final List<Empleado> empleados = new ArrayList<>();
    private final List<RegistroServicio> registros = new ArrayList<>();
    private final Map<TipoServicio, Map<TipoVehiculo, Double>> tarifas = new EnumMap<>(TipoServicio.class);

    public ModeloLavadero() {
        empleados.add(new Empleado("E1", "Juan"));
        empleados.add(new Empleado("E2", "María"));
        empleados.add(new Empleado("E3", "Carlos"));

        for (TipoServicio s : TipoServicio.values()) {
            Map<TipoVehiculo, Double> mapa = new EnumMap<>(TipoVehiculo.class);
            switch (s) {
                case LAVADO_BASICO:
                    mapa.put(TipoVehiculo.AUTOMOVIL, 20000.0);
                    mapa.put(TipoVehiculo.CAMIONETA, 26000.0);
                    break;
                case LAVADO_ESPECIAL:
                    mapa.put(TipoVehiculo.AUTOMOVIL, 35000.0);
                    mapa.put(TipoVehiculo.CAMIONETA, 45500.0);
                    break;
                case DESINFECCION_BASICA:
                    mapa.put(TipoVehiculo.AUTOMOVIL, 15000.0);
                    mapa.put(TipoVehiculo.CAMIONETA, 19500.0);
                    break;
                case DESINFECCION_AVANZADA:
                    mapa.put(TipoVehiculo.AUTOMOVIL, 30000.0);
                    mapa.put(TipoVehiculo.CAMIONETA, 39000.0);
                    break;
                case COMBO_1:
                    mapa.put(TipoVehiculo.AUTOMOVIL, 40000.0);
                    mapa.put(TipoVehiculo.CAMIONETA, 52000.0);
                    break;
                case COMBO_2:
                    mapa.put(TipoVehiculo.AUTOMOVIL, 50000.0);
                    mapa.put(TipoVehiculo.CAMIONETA, 65000.0);
                    break;
                case COMBO_3:
                    mapa.put(TipoVehiculo.AUTOMOVIL, 65000.0);
                    mapa.put(TipoVehiculo.CAMIONETA, 84500.0);
                    break;
            }
            tarifas.put(s, mapa);
        }

        registros.add(new RegistroServicio(LocalDate.now().minusDays(2), TipoServicio.LAVADO_BASICO, TipoVehiculo.AUTOMOVIL, empleados.get(0), precioDe(TipoServicio.LAVADO_BASICO, TipoVehiculo.AUTOMOVIL)));
        registros.add(new RegistroServicio(LocalDate.now().minusDays(1), TipoServicio.COMBO_1, TipoVehiculo.CAMIONETA, empleados.get(1), precioDe(TipoServicio.COMBO_1, TipoVehiculo.CAMIONETA)));
        registros.add(new RegistroServicio(LocalDate.now(), TipoServicio.DESINFECCION_AVANZADA, TipoVehiculo.AUTOMOVIL, empleados.get(2), precioDe(TipoServicio.DESINFECCION_AVANZADA, TipoVehiculo.AUTOMOVIL)));
    }

    public List<Empleado> getEmpleados() {
        return Collections.unmodifiableList(empleados);
    }

    public void agregarRegistro(RegistroServicio r) {
        registros.add(r);
    }

    public boolean eliminarRegistro(java.time.LocalDate fecha, String servicioTexto, String empleadoId) {
        for (Iterator<RegistroServicio> it = registros.iterator(); it.hasNext();) {
            RegistroServicio r = it.next();
            if (r.getFecha().equals(fecha)
                    && r.getTipoServicio().toString().equals(servicioTexto)
                    && r.getEmpleado().getId().equals(empleadoId)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public double precioDe(TipoServicio s, TipoVehiculo v) {
        return tarifas.get(s).get(v);
    }

    public List<RegistroServicio> registrosEntre(LocalDate desde, LocalDate hasta) {
        return registros.stream()
                .filter(r -> !r.getFecha().isBefore(desde) && !r.getFecha().isAfter(hasta))
                .collect(Collectors.toList());
    }

    public Map<TipoServicio, Double> produccionPorServicio(LocalDate desde, LocalDate hasta) {
        return registrosEntre(desde, hasta).stream()
                .collect(Collectors.groupingBy(RegistroServicio::getTipoServicio, Collectors.summingDouble(RegistroServicio::getPrecio)));
    }

    public Map<Empleado, Double> produccionPorEmpleado(LocalDate desde, LocalDate hasta) {
        return registrosEntre(desde, hasta).stream()
                .collect(Collectors.groupingBy(RegistroServicio::getEmpleado, Collectors.summingDouble(RegistroServicio::getPrecio)));
    }
}
