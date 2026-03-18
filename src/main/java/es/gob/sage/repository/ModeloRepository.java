package es.gob.sage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import es.gob.sage.model.Modelo;

public interface ModeloRepository extends JpaRepository<Modelo, String> {
}
