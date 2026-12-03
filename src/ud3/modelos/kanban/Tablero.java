package ud3.modelos.kanban;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "tableros")
// IA: agregado raíz con columnas ordenadas, etiquetas y miembros del tablero.
public class Tablero {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Lob
    private String descripcion;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false)
    private boolean archivado;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "tablero_id")
    @OrderColumn(name = "posicion")
    private List<Columna> columnas = new ArrayList<>();

    @OneToMany(mappedBy = "tablero", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Etiqueta> etiquetas = new ArrayList<>();

    @OneToMany(mappedBy = "tablero", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MiembroTablero> miembros = new ArrayList<>();

    protected Tablero() {
    }

    public Tablero(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fechaCreacion = LocalDateTime.now();
        this.archivado = false;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public boolean isArchivado() {
        return archivado;
    }

    public void setArchivado(boolean archivado) {
        this.archivado = archivado;
    }

    public List<Columna> getColumnas() {
        return columnas;
    }

    public List<Etiqueta> getEtiquetas() {
        return etiquetas;
    }

    public List<MiembroTablero> getMiembros() {
        return miembros;
    }

    public void agregarColumna(Columna columna) {
        columnas.add(columna);
    }

    public void agregarEtiqueta(Etiqueta etiqueta) {
        etiquetas.add(etiqueta);
    }

    public void agregarMiembro(MiembroTablero miembro) {
        miembros.add(miembro);
        miembro.getUsuario().agregarMembresia(miembro);
    }

    public MiembroTablero invitar(Usuario usuario, RolTablero rol) {
        MiembroTablero miembro = new MiembroTablero(usuario, this, rol, LocalDate.now());
        agregarMiembro(miembro);
        return miembro;
    }
}