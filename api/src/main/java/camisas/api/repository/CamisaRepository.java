package camisas.api.repository;

import camisas.api.entity.Camisa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CamisaRepository extends JpaRepository<Camisa, Long> {
    
    // Este método soluciona el error en rojo de tu PublicController
    List<Camisa> findByEsRetro(Boolean esRetro);
}