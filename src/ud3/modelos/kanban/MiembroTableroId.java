package ud3.modelos.kanban;

import java.io.Serializable;
import java.util.Objects;

// IA: clave serializable para la combinación de usuario y tablero.
public class MiembroTableroId implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long usuario;
    private Long tablero;

    public MiembroTableroId() {
    }

    public MiembroTableroId(Long usuario, Long tablero) {
        this.usuario = usuario;
        this.tablero = tablero;
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof MiembroTableroId otraClave)) {
            return false;
        }
        return Objects.equals(usuario, otraClave.usuario)
                && Objects.equals(tablero, otraClave.tablero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuario, tablero);
    }
}