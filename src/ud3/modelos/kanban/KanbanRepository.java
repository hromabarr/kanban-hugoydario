package ud3.modelos.kanban;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class KanbanRepository {
        private static final String URL = System.getProperty(
            "kanban.db.url", "jdbc:h2:file:./BD/kanban;DB_CLOSE_ON_EXIT=FALSE");
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public KanbanRepository() throws SQLException {
        try {
            Files.createDirectories(Path.of("BD"));
        } catch (java.io.IOException exception) {
            throw new SQLException("No se pudo crear el directorio BD", exception);
        }
        crearEsquema();
        crearDatosInicialesSiVacio();
    }

    public List<BoardInfo> listarTableros() throws SQLException {
        List<BoardInfo> tableros = new ArrayList<>();
        try (Connection connection = conectar();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT id, nombre, descripcion FROM tableros ORDER BY id");
                ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                tableros.add(new BoardInfo(
                        result.getLong("id"), result.getString("nombre"), result.getString("descripcion")));
            }
        }
        return tableros;
    }

    public BoardData cargarTablero(long tableroId) throws SQLException {
        BoardInfo info;
        try (Connection connection = conectar();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT id, nombre, descripcion FROM tableros WHERE id = ?")) {
            statement.setLong(1, tableroId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                info = new BoardInfo(result.getLong("id"), result.getString("nombre"),
                        result.getString("descripcion"));
            }

            List<ColumnData> columnas = new ArrayList<>();
            try (PreparedStatement columnsStatement = connection.prepareStatement(
                    "SELECT id, nombre, limite_wip FROM columnas WHERE tablero_id = ? ORDER BY posicion, id")) {
                columnsStatement.setLong(1, tableroId);
                try (ResultSet columns = columnsStatement.executeQuery()) {
                    while (columns.next()) {
                        long columnaId = columns.getLong("id");
                        Integer limiteWip = (Integer) columns.getObject("limite_wip");
                        columnas.add(new ColumnData(columnaId, columns.getString("nombre"), limiteWip,
                                cargarTarjetas(connection, columnaId)));
                    }
                }
            }
            return new BoardData(info, columnas);
        }
    }

    public long crearTablero(String nombre, String descripcion) throws SQLException {
        try (Connection connection = conectar()) {
            return insertar(connection, "INSERT INTO tableros(nombre, descripcion, archivado) VALUES (?, ?, FALSE)",
                    nombre, descripcion);
        }
    }

    public void actualizarTablero(long id, String nombre, String descripcion) throws SQLException {
        ejecutar("UPDATE tableros SET nombre = ?, descripcion = ? WHERE id = ?", nombre, descripcion, id);
    }

    public void eliminarTablero(long id) throws SQLException {
        ejecutar("DELETE FROM tableros WHERE id = ?", id);
    }

    public long crearColumna(long tableroId, String nombre, Integer limiteWip) throws SQLException {
        validarLimiteWip(limiteWip);
        try (Connection connection = conectar()) {
            int posicion = contar(connection, "SELECT COUNT(*) FROM columnas WHERE tablero_id = ?", tableroId);
            return insertar(connection,
                    "INSERT INTO columnas(tablero_id, nombre, limite_wip, posicion) VALUES (?, ?, ?, ?)",
                    tableroId, nombre, limiteWip, posicion);
        }
    }

    public void actualizarColumna(long id, String nombre, Integer limiteWip) throws SQLException {
        validarLimiteWip(limiteWip);
        ejecutar("UPDATE columnas SET nombre = ?, limite_wip = ? WHERE id = ?", nombre, limiteWip, id);
    }

    public void eliminarColumna(long id) throws SQLException {
        try (Connection connection = conectar()) {
            connection.setAutoCommit(false);
            try {
                long tableroId;
                int posicion;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT tablero_id, posicion FROM columnas WHERE id = ? FOR UPDATE")) {
                    statement.setLong(1, id);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.commit();
                            return;
                        }
                        tableroId = result.getLong("tablero_id");
                        posicion = result.getInt("posicion");
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement("DELETE FROM columnas WHERE id = ?")) {
                    statement.setLong(1, id);
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE columnas SET posicion = posicion - 1 WHERE tablero_id = ? AND posicion > ?")) {
                    statement.setLong(1, tableroId);
                    statement.setInt(2, posicion);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public long crearTarjeta(long columnaId, String titulo, String descripcion, Prioridad prioridad,
            LocalDate vencimiento) throws SQLException {
        try (Connection connection = conectar()) {
            Integer limiteWip;
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT limite_wip FROM columnas WHERE id = ?")) {
                statement.setLong(1, columnaId);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("La columna seleccionada no existe");
                    }
                    limiteWip = (Integer) result.getObject(1);
                }
            }
            int posicion = contar(connection, "SELECT COUNT(*) FROM tarjetas WHERE columna_id = ?", columnaId);
            if (limiteWip != null && posicion >= limiteWip) {
                throw new SQLException("La columna ha alcanzado su límite WIP");
            }
            long creadorId = idUsuarioInicial(connection);
            return insertar(connection,
                    "INSERT INTO tarjetas(columna_id, titulo, descripcion, prioridad, fecha_creacion, "
                            + "fecha_vencimiento, posicion, creador_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    columnaId, titulo, descripcion, prioridad.name(), Timestamp.valueOf(LocalDateTime.now()),
                    vencimiento == null ? null : Date.valueOf(vencimiento), posicion, creadorId);
        }
    }

    public void actualizarTarjeta(long id, String titulo, String descripcion, Prioridad prioridad,
            LocalDate vencimiento) throws SQLException {
        ejecutar("UPDATE tarjetas SET titulo = ?, descripcion = ?, prioridad = ?, fecha_vencimiento = ? WHERE id = ?",
                titulo, descripcion, prioridad.name(), vencimiento == null ? null : Date.valueOf(vencimiento), id);
    }

    public void eliminarTarjeta(long id) throws SQLException {
        try (Connection connection = conectar()) {
            connection.setAutoCommit(false);
            try {
                long columnaId;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT columna_id FROM tarjetas WHERE id = ? FOR UPDATE")) {
                    statement.setLong(1, id);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.commit();
                            return;
                        }
                        columnaId = result.getLong(1);
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement("DELETE FROM tarjetas WHERE id = ?")) {
                    statement.setLong(1, id);
                    statement.executeUpdate();
                }
                normalizarPosiciones(connection, columnaId);
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void moverTarjeta(long tarjetaId, long columnaDestinoId) throws SQLException {
        try (Connection connection = conectar()) {
            connection.setAutoCommit(false);
            try {
                long columnaOrigenId;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT columna_id FROM tarjetas WHERE id = ? FOR UPDATE")) {
                    statement.setLong(1, tarjetaId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("La tarjeta ya no existe");
                        }
                        columnaOrigenId = result.getLong(1);
                    }
                }

                if (columnaOrigenId == columnaDestinoId) {
                    connection.commit();
                    return;
                }

                Integer limiteWip;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT limite_wip FROM columnas WHERE id = ?")) {
                    statement.setLong(1, columnaDestinoId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("La columna destino no existe");
                        }
                        limiteWip = (Integer) result.getObject(1);
                    }
                }

                int tarjetasDestino = contar(connection,
                        "SELECT COUNT(*) FROM tarjetas WHERE columna_id = ?", columnaDestinoId);
                if (limiteWip != null && tarjetasDestino >= limiteWip) {
                    throw new SQLException("La columna destino ha alcanzado su límite WIP");
                }
                int posicion = tarjetasDestino;
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE tarjetas SET columna_id = ?, posicion = ? WHERE id = ?")) {
                    statement.setLong(1, columnaDestinoId);
                    statement.setInt(2, posicion);
                    statement.setLong(3, tarjetaId);
                    statement.executeUpdate();
                }
                normalizarPosiciones(connection, columnaOrigenId);
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public static final class BoardInfo {
        private final long id;
        private final String nombre;
        private final String descripcion;

        private BoardInfo(long id, String nombre, String descripcion) {
            this.id = id;
            this.nombre = nombre;
            this.descripcion = descripcion;
        }

        public long getId() { return id; }
        public String getNombre() { return nombre; }
        public String getDescripcion() { return descripcion; }

        @Override
        public String toString() { return nombre; }
    }

    public static final class BoardData {
        private final BoardInfo info;
        private final List<ColumnData> columnas;

        private BoardData(BoardInfo info, List<ColumnData> columnas) {
            this.info = info;
            this.columnas = columnas;
        }

        public BoardInfo getInfo() { return info; }
        public List<ColumnData> getColumnas() { return columnas; }
    }

    public static final class ColumnData {
        private final long id;
        private final String nombre;
        private final Integer limiteWip;
        private final List<CardData> tarjetas;

        private ColumnData(long id, String nombre, Integer limiteWip, List<CardData> tarjetas) {
            this.id = id;
            this.nombre = nombre;
            this.limiteWip = limiteWip;
            this.tarjetas = tarjetas;
        }

        public long getId() { return id; }
        public String getNombre() { return nombre; }
        public Integer getLimiteWip() { return limiteWip; }
        public List<CardData> getTarjetas() { return tarjetas; }
    }

    public static final class CardData {
        private final long id;
        private final String titulo;
        private final String descripcion;
        private final Prioridad prioridad;
        private final LocalDate vencimiento;
        private final int comentarios;
        private final int asignados;

        private CardData(long id, String titulo, String descripcion, Prioridad prioridad, LocalDate vencimiento,
                int comentarios, int asignados) {
            this.id = id;
            this.titulo = titulo;
            this.descripcion = descripcion;
            this.prioridad = prioridad;
            this.vencimiento = vencimiento;
            this.comentarios = comentarios;
            this.asignados = asignados;
        }

        public long getId() { return id; }
        public String getTitulo() { return titulo; }
        public String getDescripcion() { return descripcion; }
        public Prioridad getPrioridad() { return prioridad; }
        public LocalDate getVencimiento() { return vencimiento; }
        public int getComentarios() { return comentarios; }
        public int getAsignados() { return asignados; }
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private void crearEsquema() throws SQLException {
        String[] tablas = {
                "CREATE TABLE IF NOT EXISTS usuarios (id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, "
                        + "username VARCHAR(80) NOT NULL UNIQUE, email VARCHAR(160) NOT NULL UNIQUE, "
                        + "nombre_completo VARCHAR(160) NOT NULL)",
                "CREATE TABLE IF NOT EXISTS tableros (id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, "
                        + "nombre VARCHAR(160) NOT NULL, descripcion CLOB, archivado BOOLEAN NOT NULL DEFAULT FALSE)",
                "CREATE TABLE IF NOT EXISTS miembros_tablero (usuario_id BIGINT NOT NULL, tablero_id BIGINT NOT NULL, "
                        + "rol VARCHAR(20) NOT NULL, fecha_union DATE NOT NULL, PRIMARY KEY(usuario_id, tablero_id), "
                        + "FOREIGN KEY(usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE, "
                        + "FOREIGN KEY(tablero_id) REFERENCES tableros(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS columnas (id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, "
                        + "tablero_id BIGINT NOT NULL, nombre VARCHAR(120) NOT NULL, limite_wip INTEGER, "
                        + "posicion INTEGER NOT NULL, FOREIGN KEY(tablero_id) REFERENCES tableros(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS etiquetas (id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, "
                        + "tablero_id BIGINT NOT NULL, nombre VARCHAR(100) NOT NULL, color_hex VARCHAR(7) NOT NULL, "
                        + "FOREIGN KEY(tablero_id) REFERENCES tableros(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS tarjetas (id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, "
                        + "columna_id BIGINT NOT NULL, titulo VARCHAR(200) NOT NULL, descripcion CLOB, "
                        + "prioridad VARCHAR(20) NOT NULL, fecha_creacion TIMESTAMP NOT NULL, fecha_vencimiento DATE, "
                        + "posicion INTEGER NOT NULL, creador_id BIGINT NOT NULL, "
                        + "FOREIGN KEY(columna_id) REFERENCES columnas(id) ON DELETE CASCADE, "
                        + "FOREIGN KEY(creador_id) REFERENCES usuarios(id))",
                "CREATE TABLE IF NOT EXISTS tarjeta_checklist (tarjeta_id BIGINT NOT NULL, posicion INTEGER NOT NULL, "
                        + "texto VARCHAR(300) NOT NULL, completado BOOLEAN NOT NULL, "
                        + "PRIMARY KEY(tarjeta_id, posicion), FOREIGN KEY(tarjeta_id) REFERENCES tarjetas(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS tarjeta_campos (tarjeta_id BIGINT NOT NULL, clave VARCHAR(100) NOT NULL, "
                        + "valor VARCHAR(500), PRIMARY KEY(tarjeta_id, clave), "
                        + "FOREIGN KEY(tarjeta_id) REFERENCES tarjetas(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS tarjeta_etiquetas (tarjeta_id BIGINT NOT NULL, etiqueta_id BIGINT NOT NULL, "
                        + "PRIMARY KEY(tarjeta_id, etiqueta_id), "
                        + "FOREIGN KEY(tarjeta_id) REFERENCES tarjetas(id) ON DELETE CASCADE, "
                        + "FOREIGN KEY(etiqueta_id) REFERENCES etiquetas(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS tarjeta_asignados (tarjeta_id BIGINT NOT NULL, usuario_id BIGINT NOT NULL, "
                        + "PRIMARY KEY(tarjeta_id, usuario_id), "
                        + "FOREIGN KEY(tarjeta_id) REFERENCES tarjetas(id) ON DELETE CASCADE, "
                        + "FOREIGN KEY(usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE)",
                "CREATE TABLE IF NOT EXISTS comentarios (id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, "
                        + "tarjeta_id BIGINT NOT NULL, autor_id BIGINT NOT NULL, texto VARCHAR(2000) NOT NULL, "
                        + "fecha TIMESTAMP NOT NULL, FOREIGN KEY(tarjeta_id) REFERENCES tarjetas(id) ON DELETE CASCADE, "
                        + "FOREIGN KEY(autor_id) REFERENCES usuarios(id))"
        };
        try (Connection connection = conectar(); Statement statement = connection.createStatement()) {
            for (String tabla : tablas) {
                statement.execute(tabla);
            }
        }
    }

    private void crearDatosInicialesSiVacio() throws SQLException {
        try (Connection connection = conectar()) {
            if (contar(connection, "SELECT COUNT(*) FROM usuarios") > 0) {
                return;
            }
            long ana = insertar(connection,
                    "INSERT INTO usuarios(username, email, nombre_completo) VALUES (?, ?, ?)",
                    "ana", "ana@demo.es", "Ana García");
            long luis = insertar(connection,
                    "INSERT INTO usuarios(username, email, nombre_completo) VALUES (?, ?, ?)",
                    "luis", "luis@demo.es", "Luis Pérez");
            long tablero = insertar(connection,
                    "INSERT INTO tableros(nombre, descripcion) VALUES (?, ?)",
                    "Proyecto DAM", "Proyecto final");
            insertar(connection,
                    "INSERT INTO miembros_tablero(usuario_id, tablero_id, rol, fecha_union) VALUES (?, ?, ?, ?)",
                    ana, tablero, RolTablero.PROPIETARIO.name(), Date.valueOf(LocalDate.now()));
            insertar(connection,
                    "INSERT INTO miembros_tablero(usuario_id, tablero_id, rol, fecha_union) VALUES (?, ?, ?, ?)",
                    luis, tablero, RolTablero.EDITOR.name(), Date.valueOf(LocalDate.now()));
            long porHacer = insertar(connection,
                    "INSERT INTO columnas(tablero_id, nombre, limite_wip, posicion) VALUES (?, ?, ?, ?)",
                    tablero, "Por hacer", null, 0);
            long enCurso = insertar(connection,
                    "INSERT INTO columnas(tablero_id, nombre, limite_wip, posicion) VALUES (?, ?, ?, ?)",
                    tablero, "En curso", 2, 1);
            long etiqueta = insertar(connection,
                    "INSERT INTO etiquetas(tablero_id, nombre, color_hex) VALUES (?, ?, ?)",
                    tablero, "Frontend", "#1976D2");
            long tarjeta = insertar(connection,
                    "INSERT INTO tarjetas(columna_id, titulo, descripcion, prioridad, fecha_creacion, "
                            + "fecha_vencimiento, posicion, creador_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    enCurso, "Crear la pantalla de inicio", "Diseñar y probar la interfaz principal",
                    Prioridad.ALTA.name(), Timestamp.valueOf(LocalDateTime.now()),
                    Date.valueOf(LocalDate.now().plusDays(7)), 0, ana);
            insertar(connection, "INSERT INTO tarjeta_etiquetas(tarjeta_id, etiqueta_id) VALUES (?, ?)", tarjeta, etiqueta);
            insertar(connection, "INSERT INTO tarjeta_asignados(tarjeta_id, usuario_id) VALUES (?, ?)", tarjeta, luis);
            insertar(connection,
                    "INSERT INTO tarjeta_checklist(tarjeta_id, posicion, texto, completado) VALUES (?, ?, ?, ?)",
                    tarjeta, 0, "Diseñar", true);
            insertar(connection,
                    "INSERT INTO tarjeta_checklist(tarjeta_id, posicion, texto, completado) VALUES (?, ?, ?, ?)",
                    tarjeta, 1, "Probar", false);
            insertar(connection,
                    "INSERT INTO tarjeta_campos(tarjeta_id, clave, valor) VALUES (?, ?, ?)",
                    tarjeta, "Cliente", "ACME");
            insertar(connection,
                    "INSERT INTO comentarios(tarjeta_id, autor_id, texto, fecha) VALUES (?, ?, ?, ?)",
                    tarjeta, luis, "Primera revisión completada", Timestamp.valueOf(LocalDateTime.now()));
        }
    }

    private List<CardData> cargarTarjetas(Connection connection, long columnaId) throws SQLException {
        List<CardData> tarjetas = new ArrayList<>();
        String sql = "SELECT t.id, t.titulo, t.descripcion, t.prioridad, t.fecha_vencimiento, "
                + "(SELECT COUNT(*) FROM comentarios c WHERE c.tarjeta_id = t.id) AS comentarios, "
                + "(SELECT COUNT(*) FROM tarjeta_asignados a WHERE a.tarjeta_id = t.id) AS asignados "
                + "FROM tarjetas t WHERE t.columna_id = ? ORDER BY t.posicion, t.id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, columnaId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Date fecha = result.getDate("fecha_vencimiento");
                    tarjetas.add(new CardData(result.getLong("id"), result.getString("titulo"),
                            result.getString("descripcion"), Prioridad.valueOf(result.getString("prioridad")),
                            fecha == null ? null : fecha.toLocalDate(), result.getInt("comentarios"),
                            result.getInt("asignados")));
                }
            }
        }
        return tarjetas;
    }

    private long idUsuarioInicial(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM usuarios ORDER BY id FETCH FIRST ROW ONLY");
                ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("No hay usuarios registrados en la base de datos");
            }
            return result.getLong(1);
        }
    }

    private void normalizarPosiciones(Connection connection, long columnaId) throws SQLException {
        List<Long> ids = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM tarjetas WHERE columna_id = ? ORDER BY posicion, id")) {
            statement.setLong(1, columnaId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    ids.add(result.getLong(1));
                }
            }
        }
        try (PreparedStatement statement = connection.prepareStatement("UPDATE tarjetas SET posicion = ? WHERE id = ?")) {
            for (int posicion = 0; posicion < ids.size(); posicion++) {
                statement.setInt(1, posicion);
                statement.setLong(2, ids.get(posicion));
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void validarLimiteWip(Integer limiteWip) throws SQLException {
        if (limiteWip != null && limiteWip < 1) {
            throw new SQLException("El límite WIP debe ser mayor que cero");
        }
    }

    private int contar(Connection connection, String sql, Object... valores) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            asignar(statement, valores);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    private long insertar(Connection connection, String sql, Object... valores) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignar(statement, valores);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("La base de datos no devolvió el identificador generado");
                }
                return keys.getLong(1);
            }
        }
    }

    private void ejecutar(String sql, Object... valores) throws SQLException {
        try (Connection connection = conectar(); PreparedStatement statement = connection.prepareStatement(sql)) {
            asignar(statement, valores);
            statement.executeUpdate();
        }
    }

    private void asignar(PreparedStatement statement, Object... valores) throws SQLException {
        for (int index = 0; index < valores.length; index++) {
            statement.setObject(index + 1, valores[index]);
        }
    }
}