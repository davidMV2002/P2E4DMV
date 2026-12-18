package ns.dam.p2e4dmv;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Panel para añadir y eliminar participantes de una lista. */
public class PanelParticipantes extends JPanel {

    // El modelo almacena los nombres que muestra la lista.
    final DefaultListModel<String> modelo = new DefaultListModel<>();
    final JList<String> lista = new JList<>(modelo);
    final JScrollPane desplazamiento = new JScrollPane(lista);
    final JTextField campoNombre = new JTextField(18);
    final JButton botonAnadir = new JButton("Añadir");
    final JButton botonEliminar = new JButton("Eliminar");
    final JLabel aviso = new JLabel("Introduce un nombre.");

    public PanelParticipantes() {
        setLayout(new BorderLayout(8, 8));

        // En la parte superior se introduce el nombre y se añade a la lista.
        JPanel entrada = new JPanel(new FlowLayout(FlowLayout.LEFT));
        entrada.add(new JLabel("Nombre:"));
        entrada.add(campoNombre);
        entrada.add(botonAnadir);
        add(entrada, BorderLayout.NORTH);

        // El JScrollPane permite desplazarse cuando hay muchos participantes.
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        desplazamiento.setPreferredSize(new Dimension(320, 180));
        add(desplazamiento, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(botonEliminar);
        acciones.add(aviso);
        add(acciones, BorderLayout.SOUTH);

        // Al escribir, comprobamos si se puede añadir el nombre.
        campoNombre.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent evento) {
                actualizarBotones();
            }

            @Override
            public void removeUpdate(DocumentEvent evento) {
                actualizarBotones();
            }

            @Override
            public void changedUpdate(DocumentEvent evento) {
                actualizarBotones();
            }
        });

        botonAnadir.addActionListener(evento -> anadirParticipante());
        // También se puede añadir pulsando Intro en el campo de texto.
        campoNombre.addActionListener(evento -> anadirParticipante());
        botonEliminar.addActionListener(evento -> eliminarSeleccionado());
        lista.addListSelectionListener(evento -> actualizarBotones());
        actualizarBotones();
    }

    private boolean existeNombre(String nombre) {
        // Comparamos sin distinguir mayúsculas y minúsculas.
        for (int i = 0; i < modelo.getSize(); i++) {
            if (modelo.getElementAt(i).equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    private void anadirParticipante() {
        String nombre = campoNombre.getText().strip();
        // La validación también se aplica al pulsar Intro.
        if (nombre.isEmpty() || existeNombre(nombre)) {
            actualizarBotones();
            return;
        }

        modelo.addElement(nombre);
        campoNombre.setText("");
        // Seleccionamos el nuevo nombre para poder eliminarlo si hace falta.
        lista.setSelectedIndex(modelo.getSize() - 1);
        lista.ensureIndexIsVisible(lista.getSelectedIndex());
        actualizarBotones();
    }

    private void eliminarSeleccionado() {
        int indice = lista.getSelectedIndex();
        if (indice >= 0) {
            // La lista usa directamente el modelo, así que los índices coinciden.
            modelo.remove(indice);
            lista.clearSelection();
            actualizarBotones();
        }
    }

    private void actualizarBotones() {
        String nombre = campoNombre.getText().strip();
        boolean duplicado = existeNombre(nombre);
        botonAnadir.setEnabled(!nombre.isEmpty() && !duplicado);
        // No se puede borrar si no hay ningún elemento seleccionado.
        botonEliminar.setEnabled(!lista.isSelectionEmpty());

        if (nombre.isEmpty()) {
            aviso.setText("Introduce un nombre.");
        } else if (duplicado) {
            aviso.setText("El nombre ya existe.");
        } else {
            aviso.setText("Nombre válido.");
        }
    }
}
