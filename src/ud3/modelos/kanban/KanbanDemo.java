package ud3.modelos.kanban;

import java.sql.SQLException;
import javax.swing.SwingUtilities;

public class KanbanDemo {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                KanbanRepository repository = new KanbanRepository();
                new KanbanFrame(repository).setVisible(true);
            } catch (SQLException exception) {
                javax.swing.JOptionPane.showMessageDialog(null,
                        "No se pudo abrir la base de datos: " + exception.getMessage(),
                        "Error de base de datos", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
