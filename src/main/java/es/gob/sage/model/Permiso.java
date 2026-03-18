package es.gob.sage.model;
import jakarta.persistence.*;

@Entity
@Table(name = "lga_permisos")
public class Permiso {

    @Id
    @Column(name = "ID", length = 3)
    private String id;

    @Column(name = "DES_PERMISO", length = 300, nullable = false)
    private String desPermiso;

    @Column(name = "LUCRATIVO", columnDefinition = "CHAR(1) DEFAULT 'N'", nullable = false)
    private String lucrativo;

    @Column(name = "RESIDENCIA", columnDefinition = "CHAR(1) DEFAULT 'N'", nullable = false)
    private String residencia;

    @Column(name = "VIA_DEFECTO", length = 3)
    private String viaDefecto;

    @Column(name = "REGLAMENTO", length = 25)
    private String reglamento;

    public String getId() { return id; }
    public String getDesPermiso() { return desPermiso; }
    public String getLucrativo() { return lucrativo; }
    public String getResidencia() { return residencia; }
    public String getViaDefecto() { return viaDefecto; }
    public String getReglamento() { return reglamento; }

    public void setId(String id) { this.id = id; }
    public void setDesPermiso(String desPermiso) { this.desPermiso = desPermiso; }
    public void setLucrativo(String lucrativo) { this.lucrativo = lucrativo; }
    public void setResidencia(String residencia) { this.residencia = residencia; }
    public void setViaDefecto(String viaDefecto) { this.viaDefecto = viaDefecto; }
    public void setReglamento(String reglamento) { this.reglamento = reglamento; }
}