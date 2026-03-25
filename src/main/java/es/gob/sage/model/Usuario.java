package es.gob.sage.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false, length = 20)
    private String rol = "USUARIO"; // ADMIN, CONSULTOR, USUARIO

    // ─── Constructores ────────────────────────────────────────

    public Usuario() {}

    public Usuario(String username, String password) {
        this.username = username;
        this.password = password;
        this.enabled = true;
        this.rol = "USUARIO";
    }

    public Usuario(String username, String password, String rol) {
        this.username = username;
        this.password = password;
        this.enabled = true;
        this.rol = rol;
    }

    // ─── Getters y Setters ────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}