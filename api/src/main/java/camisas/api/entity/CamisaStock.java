package camisas.api.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "camisa_stock")
@Data
public class CamisaStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "camisa_id", nullable = false)
    private Camisa camisa;
    
    @ManyToOne
    @JoinColumn(name = "talla_id")
    private Talla talla;

    @Column(nullable = false)
    private Integer cantidad; // Aquí guardamos el stock de ESA talla para ESA camisa
}