package camisas.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "camisas")
@Data
public class Camisa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private Double precio;

    private String imagen; // Guardará la ruta "/uploads/nombre.jpg"

    private Boolean esRetro;

    // Relación con la tabla de stock
    // orphanRemoval = true hace que si borras un stock de la lista, se borre de la DB
    @OneToMany(mappedBy = "camisa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CamisaStock> inventario = new ArrayList<>();
}