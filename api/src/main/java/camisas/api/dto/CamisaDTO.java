package camisas.api.dto;

import lombok.Data;
import java.util.List;

@Data
public class CamisaDTO {
    private Long id;
    private String nombre;
    private Double precio;
    private String imagen;
    private Boolean esRetro;
    private List<StockDTO> inventario; // Lista simplificada de tallas y cantidades
}