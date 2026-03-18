package es.gob.sage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import es.gob.sage.model.Autorizacion;

public interface AutorizacionRepository extends JpaRepository<Autorizacion, String> {
}
