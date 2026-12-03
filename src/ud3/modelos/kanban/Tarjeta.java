package ud3.modelos.kanban;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "tarjetas")
// IA: entidad central del Kanban y sus colecciones de valores y asociaciones.
public class Tarjeta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Lob
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Prioridad prioridad;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    private LocalDate fechaVencimiento;

    @ElementCollection
    @CollectionTable(name = "tarjeta_checklist", joinColumns = @JoinColumn(name = "tarjeta_id"))
    @OrderColumn(name = "posicion")
    private List<ItemChecklist> checklist = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "tarjeta_campos", joinColumns = @JoinColumn(name = "tarjeta_id"))
    @MapKeyColumn(name = "clave")
    @Column(name = "valor")
    private Map<String, String> camposPersonalizados = new HashMap<>();

    @ManyToMany
    @JoinTable(name = "tarjeta_etiquetas",
            joinColumns = @JoinColumn(name = "tarjeta_id"),
            inverseJoinColumns = @JoinColumn(name = "etiqueta_id"))
    private Set<Etiqueta> etiquetas = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creador_id", nullable = false)
    private Usuario creador;

    @ManyToMany
    @JoinTable(name = "tarjeta_asignados",
            joinColumns = @JoinColumn(name = "tarjeta_id"),
            inverseJoinColumns = @JoinColumn(name = "usuario_id"))
    private Set<Usuario> asignados = new HashSet<>();

    @OneToMany(mappedBy = "tarjeta", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fecha ASC")
    private List<Comentario> comentarios = new ArrayList<>();

    protected Tarjeta() {
    }

    public Tarjeta(String titulo, String descripcion, Prioridad prioridad, Usuario creador) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.prioridad = prioridad;
        this.fechaCreacion = LocalDateTime.now();
        this.creador = creador;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public List<ItemChecklist> getChecklist() {
        return checklist;
    }

    public Map<String, String> getCamposPersonalizados() {
        return camposPersonalizados;
    }

    public Set<Etiqueta> getEtiquetas() {
        return etiquetas;
    }

    public Usuario getCreador() {
        return creador;
    }

    public Set<Usuario> getAsignados() {
        return asignados;
    }

    public List<Comentario> getComentarios() {
        return comentarios;
    }
}