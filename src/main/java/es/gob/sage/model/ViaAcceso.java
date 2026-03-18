package es.gob.sage.model;
import jakarta.persistence.*;

@Entity
@Table(name = "lga_via_acceso")
public class ViaAcceso {

    @Id
    @Column(name = "ID", length = 3)
    private String id;

    @Column(name = "DES_VIA_ACCESO", length = 500)
    private String desViaAcceso;

    public String getId() { return id; }
    public String getDesViaAcceso() { return desViaAcceso; }
    public void setId(String id) { this.id = id; }
    public void setDesViaAcceso(String desViaAcceso) { this.desViaAcceso = desViaAcceso; }
}