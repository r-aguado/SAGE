package es.gob.sage.model;
import jakarta.persistence.*;

@Entity
@Table(name = "lga_autorizaciones")
public class Autorizacion {

    @Id
    @Column(name = "COD_MEYSS", columnDefinition = "CHAR(6)")
    private String codMeyss;

    @Column(name = "ID_PERMISO", columnDefinition = "CHAR(3)", nullable = false)
    private String idPermiso;

    @Column(name = "ID_VIA", columnDefinition = "CHAR(3)", nullable = false)
    private String idVia;

    @Column(name = "ID_MODELO", columnDefinition = "CHAR(4)", nullable = false)
    private String idModelo;

    @Column(name = "NUM_PLAZO")
    private Integer numPlazo;

    @Column(name = "TIPO_PLAZO", columnDefinition = "CHAR(1)")
    private String tipoPlazo;

    @Column(name = "SILENCIO", columnDefinition = "CHAR(1)")
    private String silencio;

    @Column(name = "EPIGRAFE_TASA_052", length = 9)
    private String epigrafeTasa052;

    @Column(name = "EPIGRAFE_TASA_062", length = 9)
    private String epigrafeTasa062;

    @Column(name = "DOS_VECES_SMI", columnDefinition = "CHAR(1)")
    private String dosVecesSmi;

    @Column(name = "AUTORIZA_TRABAJAR", columnDefinition = "CHAR(1)")
    private String autorizaTrabajar;

    @Column(name = "DURACION", length = 3)
    private String duracion;

    public String getCodMeyss() { return codMeyss; }
    public String getIdPermiso() { return idPermiso; }
    public String getIdVia() { return idVia; }
    public String getIdModelo() { return idModelo; }
    public Integer getNumPlazo() { return numPlazo; }
    public String getTipoPlazo() { return tipoPlazo; }
    public String getSilencio() { return silencio; }
    public String getEpigrafeTasa052() { return epigrafeTasa052; }
    public String getEpigrafeTasa062() { return epigrafeTasa062; }
    public String getDosVecesSmi() { return dosVecesSmi; }
    public String getAutorizaTrabajar() { return autorizaTrabajar; }
    public String getDuracion() { return duracion; }

    public void setCodMeyss(String codMeyss) { this.codMeyss = codMeyss; }
    public void setIdPermiso(String idPermiso) { this.idPermiso = idPermiso; }
    public void setIdVia(String idVia) { this.idVia = idVia; }
    public void setIdModelo(String idModelo) { this.idModelo = idModelo; }
    public void setNumPlazo(Integer numPlazo) { this.numPlazo = numPlazo; }
    public void setTipoPlazo(String tipoPlazo) { this.tipoPlazo = tipoPlazo; }
    public void setSilencio(String silencio) { this.silencio = silencio; }
    public void setEpigrafeTasa052(String epigrafeTasa052) { this.epigrafeTasa052 = epigrafeTasa052; }
    public void setEpigrafeTasa062(String epigrafeTasa062) { this.epigrafeTasa062 = epigrafeTasa062; }
    public void setDosVecesSmi(String dosVecesSmi) { this.dosVecesSmi = dosVecesSmi; }
    public void setAutorizaTrabajar(String autorizaTrabajar) { this.autorizaTrabajar = autorizaTrabajar; }
    public void setDuracion(String duracion) { this.duracion = duracion; }
}