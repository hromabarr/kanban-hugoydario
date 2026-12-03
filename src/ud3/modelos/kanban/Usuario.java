package ud3.modelos.kanban;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "usuarios")
// IA: entidad base del modelo Kanban, con identificador y restricciones del README.
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String nombreCompleto;

    @OneToMany(mappedBy = "usuario")
    private List<MiembroTablero> membresias = new ArrayList<>();

    protected Usuario() {
    }

    public Usuario(String username, String email, String nombreCompleto) {
        this.username = username;
        this.email = email;
        this.nombreCompleto = nombreCompleto;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public List<MiembroTablero> getMembresias() {
        return membresias;
    }

    void agregarMembresia(MiembroTablero membresia) {
        membresias.add(membresia);
    }
}