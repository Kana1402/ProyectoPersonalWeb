package camisas.api.repository;

import camisas.api.entity.Talla;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TallaRepository extends JpaRepository<Talla, Long> {
    // Hereda los métodos para buscar por ID automáticamente
}