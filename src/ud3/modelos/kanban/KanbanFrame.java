package ud3.modelos.kanban;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class KanbanFrame extends JFrame {
    private final KanbanRepository repository;
    private final JComboBox<KanbanRepository.BoardInfo> selectorTableros = new JComboBox<>();
    private final JPanel columnasPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
    private final JLabel descripcionTablero = new JLabel(" ");

    public KanbanFrame(KanbanRepository repository) throws SQLException {
        super("Kanban | UD3 Modelos");
        this.repository = repository;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);
        construirInterfaz();
        cargarTableros(null);
    }

    private void construirInterfaz() {
        JPanel contenido = new JPanel(new BorderLayout(0, 14));
        contenido.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        contenido.setBackground(new Color(244, 247, 246));

        JPanel cabecera = new JPanel(new BorderLayout(12, 10));
        cabecera.setOpaque(false);
        JPanel tituloPanel = new JPanel(new BorderLayout(0, 5));
        tituloPanel.setOpaque(false);
        JLabel titulo = new JLabel("Tableros de trabajo");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 24f));
        descripcionTablero.setForeground(new Color(86, 96, 93));
        tituloPanel.add(titulo, BorderLayout.NORTH);
        tituloPanel.add(descripcionTablero, BorderLayout.CENTER);

        JPanel accionesTablero = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        accionesTablero.setOpaque(false);
        JButton nuevoTablero = new JButton("+ Tablero");
        JButton editarTablero = new JButton("Editar");
        JButton eliminarTablero = new JButton("Eliminar");
        accionesTablero.add(selectorTableros);
        accionesTablero.add(nuevoTablero);
        accionesTablero.add(editarTablero);
        accionesTablero.add(eliminarTablero);
        cabecera.add(tituloPanel, BorderLayout.WEST);
        cabecera.add(accionesTablero, BorderLayout.EAST);
        contenido.add(cabecera, BorderLayout.NORTH);

        columnasPanel.setOpaque(false);
        JScrollPane scroll = new JScrollPane(columnasPanel);
        scroll.setBorder(null);
        scroll.getHorizontalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getViewport().setBackground(new Color(244, 247, 246));
        contenido.add(scroll, BorderLayout.CENTER);
        setContentPane(contenido);

        selectorTableros.addActionListener(event -> {
            KanbanRepository.BoardInfo seleccionado = tableroSeleccionado();
            if (seleccionado != null) refrescar(seleccionado.getId());
        });
        nuevoTablero.addActionListener(event -> crearTablero());
        editarTablero.addActionListener(event -> editarTablero());
        eliminarTablero.addActionListener(event -> eliminarTablero());
    }

    private void cargarTableros(Long seleccionarId) throws SQLException {
        selectorTableros.removeAllItems();
        List<KanbanRepository.BoardInfo> tableros = repository.listarTableros();
        for (KanbanRepository.BoardInfo tablero : tableros) selectorTableros.addItem(tablero);
        if (seleccionarId != null) {
            for (int index = 0; index < selectorTableros.getItemCount(); index++) {
                if (selectorTableros.getItemAt(index).getId() == seleccionarId) {
                    selectorTableros.setSelectedIndex(index);
                    return;
                }
            }
        }
        if (!tableros.isEmpty()) {
            selectorTableros.setSelectedIndex(0);
            mostrarTablero(tableros.get(0).getId());
        } else {
            descripcionTablero.setText("Crea un tablero para empezar.");
            columnasPanel.removeAll();
            columnasPanel.revalidate();
            columnasPanel.repaint();
        }
    }

    private void mostrarTablero(long id) throws SQLException {
        KanbanRepository.BoardData tablero = repository.cargarTablero(id);
        columnasPanel.removeAll();
        if (tablero == null) {
            cargarTableros(null);
            return;
        }
        descripcionTablero.setText(tablero.getInfo().getDescripcion() == null
                ? " " : tablero.getInfo().getDescripcion());
        for (KanbanRepository.ColumnData columna : tablero.getColumnas()) {
            columnasPanel.add(crearColumna(tablero.getColumnas(), columna));
        }
        JButton agregarColumna = new JButton("+ Añadir columna");
        agregarColumna.setPreferredSize(new Dimension(190, 48));
        agregarColumna.addActionListener(event -> crearColumna(id));
        columnasPanel.add(agregarColumna);
        columnasPanel.revalidate();
        columnasPanel.repaint();
    }

    private JPanel crearColumna(List<KanbanRepository.ColumnData> columnas,
            KanbanRepository.ColumnData columna) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setPreferredSize(new Dimension(280, 540));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 224, 220)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        String limite = columna.getLimiteWip() == null ? "sin límite" : "límite " + columna.getLimiteWip();
        JLabel titulo = new JLabel(columna.getNombre() + "  " + columna.getTarjetas().size() + "  ·  " + limite);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 14f));
        panel.add(titulo, BorderLayout.NORTH);

        JPanel lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setOpaque(false);
        for (KanbanRepository.CardData tarjeta : columna.getTarjetas()) {
            lista.add(crearTarjeta(columnas, columna, tarjeta));
            lista.add(Box.createVerticalStrut(8));
        }
        if (columna.getTarjetas().isEmpty()) {
            JLabel vacia = new JLabel("Sin tarjetas", SwingConstants.CENTER);
            vacia.setForeground(new Color(130, 143, 138));
            vacia.setAlignmentX(CENTER_ALIGNMENT);
            lista.add(vacia);
        }
        JScrollPane scrollTarjetas = new JScrollPane(lista);
        scrollTarjetas.setBorder(null);
        scrollTarjetas.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scrollTarjetas, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        acciones.setOpaque(false);
        JButton nueva = new JButton("+ Tarjeta");
        JButton editar = new JButton("Editar");
        JButton borrar = new JButton("Eliminar");
        acciones.add(nueva);
        acciones.add(editar);
        acciones.add(borrar);
        nueva.addActionListener(event -> crearTarjeta(columna));
        editar.addActionListener(event -> editarColumna(columna));
        borrar.addActionListener(event -> eliminarColumna(columna));
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearTarjeta(List<KanbanRepository.ColumnData> columnas,
            KanbanRepository.ColumnData columna, KanbanRepository.CardData tarjeta) {
        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setBackground(new Color(248, 250, 249));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 231, 228)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        JLabel titulo = new JLabel("<html><b>" + escapar(tarjeta.getTitulo()) + "</b></html>");
        panel.add(titulo, BorderLayout.NORTH);
        String detalle = escapar(tarjeta.getDescripcion()) + "<br><br><b>" + tarjeta.getPrioridad()
                + "</b> · " + tarjeta.getAsignados() + " asignado(s) · "
                + tarjeta.getComentarios() + " comentario(s)";
        if (tarjeta.getVencimiento() != null) detalle += "<br>Vence: " + tarjeta.getVencimiento();
        JLabel contenido = new JLabel("<html>" + detalle + "</html>");
        contenido.setForeground(new Color(76, 90, 84));
        panel.add(contenido, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        acciones.setOpaque(false);
        JButton mover = new JButton("Mover");
        JButton editar = new JButton("Editar");
        JButton borrar = new JButton("Eliminar");
        acciones.add(mover);
        acciones.add(editar);
        acciones.add(borrar);
        mover.addActionListener(event -> moverTarjeta(columnas, columna, tarjeta));
        editar.addActionListener(event -> editarTarjeta(tarjeta));
        borrar.addActionListener(event -> eliminarTarjeta(tarjeta));
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private void crearTablero() {
        JTextField nombre = new JTextField(22);
        JTextField descripcion = new JTextField(22);
        if (JOptionPane.showConfirmDialog(this, formulario("Nombre", nombre, "Descripción", descripcion),
                "Nuevo tablero", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (nombre.getText().isBlank()) {
            informar("El nombre del tablero es obligatorio.");
            return;
        }
        ejecutar(() -> {
            long id = repository.crearTablero(nombre.getText().trim(), descripcion.getText().trim());
            cargarTableros(id);
        });
    }

    private void editarTablero() {
        KanbanRepository.BoardInfo tablero = tableroSeleccionado();
        if (tablero == null) return;
        JTextField nombre = new JTextField(tablero.getNombre(), 22);
        JTextField descripcion = new JTextField(tablero.getDescripcion(), 22);
        if (JOptionPane.showConfirmDialog(this, formulario("Nombre", nombre, "Descripción", descripcion),
                "Editar tablero", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (nombre.getText().isBlank()) {
            informar("El nombre del tablero es obligatorio.");
            return;
        }
        ejecutar(() -> {
            repository.actualizarTablero(tablero.getId(), nombre.getText().trim(), descripcion.getText().trim());
            cargarTableros(tablero.getId());
        });
    }

    private void eliminarTablero() {
        KanbanRepository.BoardInfo tablero = tableroSeleccionado();
        if (tablero == null || !confirmar("¿Eliminar el tablero y todo su contenido?")) return;
        ejecutar(() -> {
            repository.eliminarTablero(tablero.getId());
            cargarTableros(null);
        });
    }

    private void crearColumna(long tableroId) {
        JTextField nombre = new JTextField(20);
        JTextField limite = new JTextField(8);
        if (JOptionPane.showConfirmDialog(this,
                formulario("Nombre", nombre, "Límite WIP (vacío = sin límite)", limite),
                "Nueva columna", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (nombre.getText().isBlank()) {
            informar("El nombre de la columna es obligatorio.");
            return;
        }
        Integer wip = parsearLimite(limite.getText());
        if (!limite.getText().isBlank() && wip == null) return;
        ejecutar(() -> {
            repository.crearColumna(tableroId, nombre.getText().trim(), wip);
            refrescar(tableroId);
        });
    }

    private void editarColumna(KanbanRepository.ColumnData columna) {
        JTextField nombre = new JTextField(columna.getNombre(), 20);
        JTextField limite = new JTextField(columna.getLimiteWip() == null ? "" : columna.getLimiteWip().toString(), 8);
        if (JOptionPane.showConfirmDialog(this,
                formulario("Nombre", nombre, "Límite WIP (vacío = sin límite)", limite),
                "Editar columna", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (nombre.getText().isBlank()) {
            informar("El nombre de la columna es obligatorio.");
            return;
        }
        Integer wip = parsearLimite(limite.getText());
        if (!limite.getText().isBlank() && wip == null) return;
        ejecutar(() -> {
            repository.actualizarColumna(columna.getId(), nombre.getText().trim(), wip);
            refrescarTableroActual();
        });
    }

    private void eliminarColumna(KanbanRepository.ColumnData columna) {
        if (!confirmar("¿Eliminar la columna y sus tarjetas?")) return;
        ejecutar(() -> {
            repository.eliminarColumna(columna.getId());
            refrescarTableroActual();
        });
    }

    private void crearTarjeta(KanbanRepository.ColumnData columna) {
        JTextField titulo = new JTextField(22);
        JTextField descripcion = new JTextField(22);
        JComboBox<Prioridad> prioridad = new JComboBox<>(Prioridad.values());
        JTextField fecha = new JTextField(12);
        JPanel formulario = formulario("Título", titulo, "Descripción", descripcion,
                "Prioridad", prioridad, "Vencimiento (AAAA-MM-DD)", fecha);
        if (JOptionPane.showConfirmDialog(this, formulario, "Nueva tarjeta",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (titulo.getText().isBlank()) {
            informar("El título de la tarjeta es obligatorio.");
            return;
        }
        LocalDate vencimiento = parsearFecha(fecha.getText());
        if (!fecha.getText().isBlank() && vencimiento == null) return;
        ejecutar(() -> {
            repository.crearTarjeta(columna.getId(), titulo.getText().trim(), descripcion.getText().trim(),
                    (Prioridad) prioridad.getSelectedItem(), vencimiento);
            refrescarTableroActual();
        });
    }

    private void editarTarjeta(KanbanRepository.CardData tarjeta) {
        JTextField titulo = new JTextField(tarjeta.getTitulo(), 22);
        JTextField descripcion = new JTextField(tarjeta.getDescripcion(), 22);
        JComboBox<Prioridad> prioridad = new JComboBox<>(Prioridad.values());
        prioridad.setSelectedItem(tarjeta.getPrioridad());
        JTextField fecha = new JTextField(tarjeta.getVencimiento() == null ? "" : tarjeta.getVencimiento().toString(), 12);
        JPanel formulario = formulario("Título", titulo, "Descripción", descripcion,
                "Prioridad", prioridad, "Vencimiento (AAAA-MM-DD)", fecha);
        if (JOptionPane.showConfirmDialog(this, formulario, "Editar tarjeta",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (titulo.getText().isBlank()) {
            informar("El título de la tarjeta es obligatorio.");
            return;
        }
        LocalDate vencimiento = parsearFecha(fecha.getText());
        if (!fecha.getText().isBlank() && vencimiento == null) return;
        ejecutar(() -> {
            repository.actualizarTarjeta(tarjeta.getId(), titulo.getText().trim(), descripcion.getText().trim(),
                    (Prioridad) prioridad.getSelectedItem(), vencimiento);
            refrescarTableroActual();
        });
    }

    private void eliminarTarjeta(KanbanRepository.CardData tarjeta) {
        if (!confirmar("¿Eliminar esta tarjeta?")) return;
        ejecutar(() -> {
            repository.eliminarTarjeta(tarjeta.getId());
            refrescarTableroActual();
        });
    }

    private void moverTarjeta(List<KanbanRepository.ColumnData> columnas,
            KanbanRepository.ColumnData origen, KanbanRepository.CardData tarjeta) {
        List<KanbanRepository.ColumnData> destinos = columnas.stream()
                .filter(columna -> columna.getId() != origen.getId()).toList();
        if (destinos.isEmpty()) {
            informar("Añade otra columna para poder mover esta tarjeta.");
            return;
        }
        JComboBox<KanbanRepository.ColumnData> selector = new JComboBox<>(
                destinos.toArray(new KanbanRepository.ColumnData[0]));
        selector.setRenderer((list, value, index, selected, focus) -> {
            JLabel label = new JLabel(value == null ? "" : value.getNombre());
            if (selected) {
                label.setOpaque(true);
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            }
            return label;
        });
        if (JOptionPane.showConfirmDialog(this, selector, "Mover tarjeta",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        KanbanRepository.ColumnData destino = (KanbanRepository.ColumnData) selector.getSelectedItem();
        ejecutar(() -> {
            repository.moverTarjeta(tarjeta.getId(), destino.getId());
            refrescarTableroActual();
        });
    }

    private JPanel formulario(Object... campos) {
        JPanel formulario = new JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints constraints = new java.awt.GridBagConstraints();
        constraints.insets = new java.awt.Insets(5, 5, 5, 5);
        constraints.anchor = java.awt.GridBagConstraints.WEST;
        for (int index = 0; index < campos.length; index += 2) {
            constraints.gridx = 0;
            constraints.gridy = index / 2;
            formulario.add(new JLabel(campos[index].toString()), constraints);
            constraints.gridx = 1;
            constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
            formulario.add((java.awt.Component) campos[index + 1], constraints);
        }
        return formulario;
    }

    private Integer parsearLimite(String texto) {
        if (texto.isBlank()) return null;
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor < 1) throw new NumberFormatException();
            return valor;
        } catch (NumberFormatException exception) {
            informar("El límite WIP debe ser un entero mayor que cero.");
            return null;
        }
    }

    private LocalDate parsearFecha(String texto) {
        if (texto.isBlank()) return null;
        try {
            return LocalDate.parse(texto.trim());
        } catch (java.time.format.DateTimeParseException exception) {
            informar("La fecha debe tener el formato AAAA-MM-DD.");
            return null;
        }
    }

    private KanbanRepository.BoardInfo tableroSeleccionado() {
        return (KanbanRepository.BoardInfo) selectorTableros.getSelectedItem();
    }

    private void refrescarTableroActual() {
        KanbanRepository.BoardInfo seleccionado = tableroSeleccionado();
        if (seleccionado != null) refrescar(seleccionado.getId());
    }

    private void refrescar(long id) {
        try {
            mostrarTablero(id);
        } catch (SQLException exception) {
            informarError(exception);
        }
    }

    private void ejecutar(SqlAction action) {
        try {
            action.run();
        } catch (SQLException exception) {
            informarError(exception);
        }
    }

    private boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void informar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Kanban", JOptionPane.INFORMATION_MESSAGE);
    }

    private void informarError(SQLException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(), "Error de base de datos",
                JOptionPane.ERROR_MESSAGE);
    }

    private String escapar(String texto) {
        if (texto == null) return "";
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @FunctionalInterface
    private interface SqlAction {
        void run() throws SQLException;
    }
}
