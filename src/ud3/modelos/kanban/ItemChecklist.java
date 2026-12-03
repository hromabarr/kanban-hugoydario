package ud3.modelos.kanban;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
// IA: elemento de checklist embebido en la colección ordenada de una tarjeta.
public class ItemChecklist {
    @Column(nullable = false)
    private String texto;

    @Column(nullable = false)
    private boolean completado;

    protected ItemChecklist() {
    }

    public ItemChecklist(String texto, boolean completado) {
        this.texto = texto;
        this.completado = completado;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public boolean isCompletado() {
        return completado;
    }

    public void setCompletado(boolean completado) {
        this.completado = completado;
    }
}