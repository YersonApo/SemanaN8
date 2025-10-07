import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Map;

public class VistaLavadero extends JFrame {
    private final ControladorLavadero controlador;
    private final java.time.format.DateTimeFormatter formato = java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;

    private final JTextField txtFecha = new JTextField(formato.format(java.time.LocalDate.now()));
    private final JComboBox<TipoServicio> cbServicio = new JComboBox<>();
    private final JComboBox<TipoVehiculo> cbVehiculo = new JComboBox<>();
    private final JComboBox<Empleado> cbEmpleado = new JComboBox<>();
    private final JButton btnAgregar = new JButton("Agregar registro");

    private final JTextField txtDesde = new JTextField(formato.format(java.time.LocalDate.now().minusDays(7)));
    private final JTextField txtHasta = new JTextField(formato.format(java.time.LocalDate.now()));
    private final JButton btnVerRegistros = new JButton("Ver registros");
    private final JButton btnVerPorServicio = new JButton("Ver producción por servicio");
    private final JButton btnVerPorEmpleado = new JButton("Ver producción por empleado");
    private final JButton btnEliminar = new JButton("Eliminar registro seleccionado");

    private final DefaultTableModel modeloTabla = new DefaultTableModel(new String[]{"Fecha","Servicio","Vehículo","ID Empleado","Precio"}, 0);
    private final JTable tabla = new JTable(modeloTabla);

    public VistaLavadero(ControladorLavadero controlador) {
        this.controlador = controlador;
        setTitle("Centro de Lavado - La Estrella");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        iniciarInterfaz();
        cargarDatos();
        configurarEventos();
    }

    private void iniciarInterfaz() {
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Agregar registro"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.gridx = 0; c.gridy = 0; panelFormulario.add(new JLabel("Fecha (YYYY-MM-DD):"), c);
        c.gridx = 1; txtFecha.setColumns(10); panelFormulario.add(txtFecha, c);
        c.gridx = 0; c.gridy++; panelFormulario.add(new JLabel("Servicio:"), c);
        c.gridx = 1; panelFormulario.add(cbServicio, c);
        c.gridx = 0; c.gridy++; panelFormulario.add(new JLabel("Vehículo:"), c);
        c.gridx = 1; panelFormulario.add(cbVehiculo, c);
        c.gridx = 0; c.gridy++; panelFormulario.add(new JLabel("Empleado:"), c);
        c.gridx = 1; panelFormulario.add(cbEmpleado, c);
        c.gridx = 1; c.gridy++; panelFormulario.add(btnAgregar, c);

        JPanel panelReportes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelReportes.setBorder(BorderFactory.createTitledBorder("Consultas y reportes"));
        txtDesde.setColumns(10); txtHasta.setColumns(10);
        panelReportes.add(new JLabel("Desde:")); panelReportes.add(txtDesde);
        panelReportes.add(new JLabel("Hasta:")); panelReportes.add(txtHasta);
        panelReportes.add(btnVerRegistros);
        panelReportes.add(btnVerPorServicio);
        panelReportes.add(btnVerPorEmpleado);

        JScrollPane scrollTabla = new JScrollPane(tabla);
        tabla.setFillsViewportHeight(true);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Resultados"));

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelInferior.add(btnEliminar);

        panelPrincipal.add(panelFormulario);
        panelPrincipal.add(panelReportes);
        panelPrincipal.add(scrollTabla);
        panelPrincipal.add(panelInferior);

        getContentPane().add(panelPrincipal);
    }

    private void cargarDatos() {
        for (TipoServicio s : controlador.getTiposServicio()) cbServicio.addItem(s);
        for (TipoVehiculo v : controlador.getTiposVehiculo()) cbVehiculo.addItem(v);
        for (Empleado e : controlador.getEmpleados()) cbEmpleado.addItem(e);
        actualizarTablaRegistros();
    }

    private void configurarEventos() {
        btnAgregar.addActionListener((ActionEvent e) -> {
            String error = controlador.agregarRegistro(
                    txtFecha.getText().trim(),
                    (TipoServicio)cbServicio.getSelectedItem(),
                    (TipoVehiculo)cbVehiculo.getSelectedItem(),
                    (Empleado)cbEmpleado.getSelectedItem()
            );
            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Registro agregado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                actualizarTablaRegistros();
            }
        });

        btnVerRegistros.addActionListener(e -> actualizarTablaRegistros());
        btnVerPorServicio.addActionListener(e -> mostrarProduccionPorServicio());
        btnVerPorEmpleado.addActionListener(e -> mostrarProduccionPorEmpleado());
        btnEliminar.addActionListener(e -> eliminarRegistroSeleccionado());
    }

    private void actualizarTablaRegistros() {
        try {
            java.util.List<RegistroServicio> lista = controlador.registrosEntre(txtDesde.getText().trim(), txtHasta.getText().trim());
            modeloTabla.setRowCount(0);
            modeloTabla.setColumnIdentifiers(new String[]{"Fecha","Servicio","Vehículo","ID Empleado","Precio"});
            for (RegistroServicio r : lista) {
                modeloTabla.addRow(new Object[]{
                        r.getFecha().toString(),
                        r.getTipoServicio().toString(),
                        r.getTipoVehiculo().toString(),
                        r.getEmpleado().getId(),
                        String.format("%.2f", r.getPrecio())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Fechas inválidas o sin registros.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarProduccionPorServicio() {
        try {
            Map<TipoServicio, Double> datos = controlador.reportePorServicio(txtDesde.getText().trim(), txtHasta.getText().trim());
            modeloTabla.setRowCount(0);
            modeloTabla.setColumnIdentifiers(new String[]{"Servicio","Producción total"});
            for (TipoServicio s : TipoServicio.values()) {
                modeloTabla.addRow(new Object[]{s.toString(), String.format("%.2f", datos.getOrDefault(s, 0.0))});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al generar reporte.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarProduccionPorEmpleado() {
        try {
            Map<Empleado, Double> datos = controlador.reportePorEmpleado(txtDesde.getText().trim(), txtHasta.getText().trim());
            modeloTabla.setRowCount(0);
            modeloTabla.setColumnIdentifiers(new String[]{"ID Empleado","Producción total"});
            for (Empleado e : controlador.getEmpleados()) {
                modeloTabla.addRow(new Object[]{e.getId(), String.format("%.2f", datos.getOrDefault(e, 0.0))});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al generar reporte.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarRegistroSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String fecha = modeloTabla.getValueAt(fila, 0).toString();
        String servicio = modeloTabla.getValueAt(fila, 1).toString();
        String empleadoId = modeloTabla.getValueAt(fila, 3).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar el registro del empleado " + empleadoId + " (" + servicio + " en " + fecha + ")?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = controlador.eliminarRegistro(fecha, servicio, empleadoId);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Registro eliminado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                actualizarTablaRegistros();
            } else {
                JOptionPane.showMessageDialog(this, "No se encontró el registro.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
