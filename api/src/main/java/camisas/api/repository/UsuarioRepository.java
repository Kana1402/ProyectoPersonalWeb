package camisas.api.repository;

import camisas.api.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Spring Data JPA crea la consulta automáticamente
    Optional<Usuario> findByUsername(String username);
    
}
