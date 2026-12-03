package ud3.modelos.kanban;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.FetchType;

@Entity
@Table(name = "miembros_tablero")
@IdClass(MiembroTableroId.class)
// IA: relación usuario-tablero con clave primaria compuesta según el modelo.
public class MiembroTablero {
    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tablero_id", nullable = false)
    private Tablero tablero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RolTablero rol;

    @Column(nullable = false)
    private LocalDate fechaUnion;

    protected MiembroTablero() {
    }

    public MiembroTablero(Usuario usuario, Tablero tablero, RolTablero rol, LocalDate fechaUnion) {
        this.usuario = usuario;
        this.tablero = tablero;
        this.rol = rol;
        this.fechaUnion = fechaUnion;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public RolTablero getRol() {
        return rol;
    }

    public void setRol(RolTablero rol) {
        this.rol = rol;
    }

    public LocalDate getFechaUnion() {
        return fechaUnion;
    }
}