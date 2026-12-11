package ejercicioactividad6;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class CrudContactos extends JFrame {
    private final ContactoDAO dao = new ContactoDAO("contactos.txt");

    private final JTextField txtId = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtTelefono = new JTextField();

    private final JButton btnCreate = new JButton("Create");
    private final JButton btnRead = new JButton("Read");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnLimpiar = new JButton("Limpiar");

    private final DefaultTableModel modelo = new DefaultTableModel(
        new String[]{"ID", "Nombre", "Telefono"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public CrudContactos() {
        super("CRUD Contactos");
        construirInterfaz();
        asignarEventos();
        refrescarTabla();
    }

    private void construirInterfaz() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelFormulario = new JPanel(new GridLayout(3, 2, 8, 8));
        panelFormulario.setBorder(
            BorderFactory.createTitledBorder("Datos de contacto"));
        panelFormulario.add(new JLabel("ID:"));
        panelFormulario.add(txtId);
        panelFormulario.add(new JLabel("Nombre:"));
        panelFormulario.add(txtNombre);
        panelFormulario.add(new JLabel("Telefono:"));
        panelFormulario.add(txtTelefono);

        JPanel panelBotones = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelBotones.add(btnCreate);
        panelBotones.add(btnRead);
        panelBotones.add(btnUpdate);
        panelBotones.add(btnDelete);
        panelBotones.add(btnLimpiar);

        JPanel norte = new JPanel(new BorderLayout(5, 5));
        norte.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 0, 10));
        norte.add(panelFormulario, BorderLayout.CENTER);
        norte.add(panelBotones, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(
            BorderFactory.createEmptyBorder(0, 10, 10, 10));

        add(norte, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void asignarEventos() {
        btnCreate.addActionListener(evento -> crear());
        btnRead.addActionListener(evento -> leer());
        btnUpdate.addActionListener(evento -> actualizar());
        btnDelete.addActionListener(evento -> eliminar());
        btnLimpiar.addActionListener(evento -> limpiarCampos());

        tabla.getSelectionModel().addListSelectionListener(evento -> {
            int fila = tabla.getSelectedRow();
            if (!evento.getValueIsAdjusting() && fila >= 0) {
                txtId.setText(String.valueOf(modelo.getValueAt(fila, 0)));
                txtNombre.setText(String.valueOf(modelo.getValueAt(fila, 1)));
                txtTelefono.setText(String.valueOf(modelo.getValueAt(fila, 2)));
            }
        });
    }

    private void crear() {
        Contacto contacto = leerFormulario(true);
        if (contacto == null) {
            return;
        }
        try {
            if (dao.crear(contacto)) {
                mostrarInformacion("Create",
                    "Contacto creado correctamente.");
                limpiarCamposSinMensaje();
                refrescarTabla();
            } else {
                mostrarError("Ya existe un contacto con el ID "
                    + contacto.getId() + ".");
            }
        } catch (IOException excepcion) {
            mostrarError("Error al escribir el archivo: "
                + excepcion.getMessage());
        }
    }

    private void leer() {
        String textoId = txtId.getText().trim();
        try {
            if (textoId.isEmpty()) {
                refrescarTabla();
                mostrarInformacion("Contacto encontrado",
                    "Se cargaron todos los contactos del archivo.");
                return;
            }

            int id = leerId();
            if (id < 0) {
                return;
            }
            Contacto contacto = dao.buscar(id);
            if (contacto == null) {
                mostrarInformacion("Contacto encontrado",
                    "No existe un contacto con el ID " + id + ".");
            } else {
                txtNombre.setText(contacto.getNombre());
                txtTelefono.setText(contacto.getTelefono());
                mostrarInformacion("Contacto encontrado",
                    "ID: " + contacto.getId()
                        + "\nNombre: " + contacto.getNombre()
                        + "\nTelefono: " + contacto.getTelefono());
            }
        } catch (IOException excepcion) {
            mostrarError("Error al leer el archivo: "
                + excepcion.getMessage());
        }
    }

    private void actualizar() {
        Contacto contacto = leerFormulario(true);
        if (contacto == null) {
            return;
        }
        try {
            if (dao.actualizar(contacto)) {
                mostrarInformacion("Contacto actualizado",
                    "Contacto actualizado correctamente.\n"
                        + "ID: " + contacto.getId()
                        + "\nNombre: " + contacto.getNombre()
                        + "\nTelefono: " + contacto.getTelefono());
                limpiarCamposSinMensaje();
                refrescarTabla();
            } else {
                mostrarInformacion("Contacto actualizado",
                    "No existe un contacto con el ID "
                        + contacto.getId() + ".");
            }
        } catch (IOException excepcion) {
            mostrarError("Error al escribir el archivo: "
                + excepcion.getMessage());
        }
    }

    private void eliminar() {
        int id = leerId();
        if (id < 0) {
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
            this,
            "Eliminar el contacto con ID " + id + "?",
            "Eliminar contacto con ID",
            JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (dao.eliminar(id)) {
                limpiarCamposSinMensaje();
                refrescarTabla();
                mostrarInformacion("Contacto eliminado correctamente",
                    "El contacto con ID " + id
                        + " fue eliminado correctamente.");
            } else {
                mostrarInformacion("Eliminar contacto con ID",
                    "No existe un contacto con el ID " + id + ".");
            }
        } catch (IOException excepcion) {
            mostrarError("Error al escribir el archivo: "
                + excepcion.getMessage());
        }
    }

    private Contacto leerFormulario(boolean exigirTodo) {
        int id = leerId();
        if (id < 0) {
            return null;
        }

        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        if (exigirTodo
            && (nombre.isEmpty() || telefono.isEmpty())) {
            mostrarError("Complete el nombre y el telefono.");
            return null;
        }
        if (nombre.contains(";") || telefono.contains(";")) {
            mostrarError("No se permite el caracter ';' en los campos.");
            return null;
        }
        return new Contacto(id, nombre, telefono);
    }

    private int leerId() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            if (id < 0) {
                mostrarError("El ID debe ser un numero entero positivo.");
                return -1;
            }
            return id;
        } catch (NumberFormatException excepcion) {
            mostrarError("El ID debe ser un numero entero.");
            return -1;
        }
    }

    private void refrescarTabla() {
        modelo.setRowCount(0);
        try {
            for (Contacto contacto : dao.leerTodos()) {
                modelo.addRow(new Object[]{
                    contacto.getId(),
                    contacto.getNombre(),
                    contacto.getTelefono()
                });
            }
        } catch (IOException excepcion) {
            mostrarError("Error al leer el archivo: "
                + excepcion.getMessage());
        }
    }

    private void limpiarCampos() {
        limpiarCamposSinMensaje();
        mostrarInformacion("Limpiar",
            "Campos limpiados correctamente.");
    }

    private void limpiarCamposSinMensaje() {
        txtId.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        tabla.clearSelection();
        txtId.requestFocus();
    }

    private void mostrarInformacion(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Informacion - " + titulo,
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
            this, mensaje, "Error",
            JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
            () -> new CrudContactos().setVisible(true));
    }
}
