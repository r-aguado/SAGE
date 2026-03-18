package es.gob.sage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import es.gob.sage.model.Permiso;

public interface PermisoRepository extends JpaRepository<Permiso, String> {
}
