package camisas.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockDTO {
    private String tallaje; // "S", "M", "L"
    private Integer cantidad; // El stock disponible
}