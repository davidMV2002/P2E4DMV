package ns.dam.p2e4dmv;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PanelParticipantesTest {

    @Test
    void listaInicialVaciaYBotonesDeshabilitados() {
        Edt.run(() -> {
            PanelParticipantes panel = new PanelParticipantes();

            // Assert: no hay nombres ni selección al iniciar.
            assertAll(
                    () -> assertEquals(0, panel.modelo.getSize()),
                    () -> assertTrue(panel.lista.isSelectionEmpty()),
                    () -> assertFalse(panel.botonAnadir.isEnabled()),
                    () -> assertFalse(panel.botonEliminar.isEnabled())
            );
        });
    }

    @Test
    void elViewportContieneLaLista() {
        Edt.run(() -> {
            PanelParticipantes panel = new PanelParticipantes();

            // El JScrollPane debe mostrar la misma lista que usa el panel.
            assertSame(panel.lista, panel.desplazamiento.getViewport().getView());
            assertSame(panel.modelo, panel.lista.getModel());
        });
    }

    @Test
    void anadeNombresYSeleccionaElUltimo() {
        Edt.run(() -> {
            PanelParticipantes panel = new PanelParticipantes();
            panel.campoNombre.setText("  Ana  ");
            assertTrue(panel.botonAnadir.isEnabled());
            panel.botonAnadir.doClick(0);

            // El nombre se guarda sin espacios y se limpia el campo.
            assertEquals("Ana", panel.modelo.getElementAt(0));
            assertEquals("", panel.campoNombre.getText());
            assertEquals("Ana", panel.lista.getSelectedValue());
            assertTrue(panel.botonEliminar.isEnabled());

            // También se puede añadir con la tecla Intro.
            panel.campoNombre.setText("Luis");
            panel.campoNombre.postActionEvent();
            assertEquals(2, panel.modelo.getSize());
            assertEquals("Luis", panel.lista.getSelectedValue());
        });
    }

    @Test
    void rechazaNombresVaciosYDuplicados() {
        Edt.run(() -> {
            PanelParticipantes panel = new PanelParticipantes();
            panel.campoNombre.setText("   ");
            assertFalse(panel.botonAnadir.isEnabled());
            panel.campoNombre.postActionEvent();
            assertEquals(0, panel.modelo.getSize());

            panel.campoNombre.setText("Ana");
            panel.botonAnadir.doClick(0);
            panel.campoNombre.setText(" ana ");

            // Un nombre repetido se rechaza aunque cambien las mayúsculas.
            assertFalse(panel.botonAnadir.isEnabled());
            panel.campoNombre.postActionEvent();
            assertEquals(1, panel.modelo.getSize());
            assertEquals("El nombre ya existe.", panel.aviso.getText());
        });
    }

    @Test
    void eliminaElSeleccionadoYActualizaElBoton() {
        Edt.run(() -> {
            PanelParticipantes panel = new PanelParticipantes();
            panel.campoNombre.setText("Ana");
            panel.botonAnadir.doClick(0);
            panel.campoNombre.setText("Luis");
            panel.botonAnadir.doClick(0);

            // Elegimos el primer elemento antes de borrarlo.
            panel.lista.setSelectedIndex(0);
            assertTrue(panel.botonEliminar.isEnabled());
            panel.botonEliminar.doClick(0);

            // Solo queda Luis y ya no hay selección.
            assertEquals(1, panel.modelo.getSize());
            assertEquals("Luis", panel.modelo.getElementAt(0));
            assertTrue(panel.lista.isSelectionEmpty());
            assertFalse(panel.botonEliminar.isEnabled());

            // El nombre eliminado se puede añadir otra vez.
            panel.campoNombre.setText("Ana");
            assertTrue(panel.botonAnadir.isEnabled());
        });
    }
}
