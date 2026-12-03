package ud3.modelos.kanban;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "columnas")
// IA: columna con tarjetas ordenadas; sin orphanRemoval para permitir moverlas.
public class Columna {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "limite_wip")
    private Integer limiteWip;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "columna_id")
    @OrderColumn(name = "posicion")
    private List<Tarjeta> tarjetas = new ArrayList<>();

    protected Columna() {
    }

    public Columna(String nombre, Integer limiteWip) {
        this.nombre = nombre;
        this.limiteWip = limiteWip;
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

    public Integer getLimiteWip() {
        return limiteWip;
    }

    public void setLimiteWip(Integer limiteWip) {
        this.limiteWip = limiteWip;
    }

    public List<Tarjeta> getTarjetas() {
        return tarjetas;
    }

    public void agregarTarjeta(Tarjeta tarjeta) {
        tarjetas.add(tarjeta);
    }

    public void moverTarjeta(Tarjeta tarjeta, Columna destino, int posicion) {
        int indiceOrigen = tarjetas.indexOf(tarjeta);
        if (indiceOrigen < 0) {
            throw new IllegalArgumentException("La tarjeta no pertenece a esta columna");
        }
        if (destino == null) {
            throw new IllegalArgumentException("La columna destino es obligatoria");
        }

        boolean mismaColumna = destino == this;
        int maximoPosicion = destino.tarjetas.size() - (mismaColumna ? 1 : 0);
        if (posicion < 0 || posicion > maximoPosicion) {
            throw new IndexOutOfBoundsException("Posición fuera del rango de la columna destino");
        }

        if (!mismaColumna && destino.limiteWip != null
                && destino.tarjetas.size() >= destino.limiteWip) {
            throw new IllegalStateException("La columna destino ha alcanzado su límite WIP");
        }

        tarjetas.remove(indiceOrigen);
        destino.tarjetas.add(posicion, tarjeta);
    }
}