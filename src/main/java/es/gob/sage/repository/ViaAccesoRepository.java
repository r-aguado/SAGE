package es.gob.sage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import es.gob.sage.model.ViaAcceso;

public interface ViaAccesoRepository extends JpaRepository<ViaAcceso, String> {
}
