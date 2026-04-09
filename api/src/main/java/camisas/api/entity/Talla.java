package camisas.api.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tallas")
@Data
public class Talla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String tallaje; 
}