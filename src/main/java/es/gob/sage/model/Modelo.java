package es.gob.sage.model;
import jakarta.persistence.*;

@Entity
@Table(name = "lga_modelos")
public class Modelo {

    @Id
    @Column(name = "ID", length = 4)
    private String id;

    @Column(name = "DES_MODELO", length = 300, nullable = false)
    private String desModelo;

    public String getId() { return id; }
    public String getDesModelo() { return desModelo; }
    public void setId(String id) { this.id = id; }
    public void setDesModelo(String desModelo) { this.desModelo = desModelo; }
}