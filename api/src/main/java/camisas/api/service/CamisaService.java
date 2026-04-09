package camisas.api.service;

import camisas.api.dto.CamisaDTO;
import camisas.api.dto.StockDTO;
import camisas.api.entity.Camisa;
import camisas.api.entity.CamisaStock;
import camisas.api.entity.Talla;
import camisas.api.repository.CamisaRepository;
import camisas.api.repository.TallaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CamisaService {

    @Autowired
    private CamisaRepository camisaRepository;
    @Autowired
    private TallaRepository tallaRepository;

    // Método para convertir UNA camisa a DTO
    public CamisaDTO convertirADTO(Camisa camisa) {
        CamisaDTO dto = new CamisaDTO();
        dto.setId(camisa.getId());
        dto.setNombre(camisa.getNombre());
        dto.setPrecio(camisa.getPrecio());
        dto.setImagen(camisa.getImagen());
        dto.setEsRetro(camisa.getEsRetro());

        // Transformamos la lista de CamisaStock a StockDTO
        List<StockDTO> inventarioLimpio = camisa.getInventario().stream()
                .map(s -> new StockDTO(s.getTalla().getTallaje(), s.getCantidad()))
                .collect(Collectors.toList());

        dto.setInventario(inventarioLimpio);
        return dto;
    }

    // Listar todas convertidas a DTO
    public List<CamisaDTO> listarTodasDTO() {
        return camisaRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // Listar retros convertidas a DTO
    public List<CamisaDTO> listarRetrosDTO(Boolean retro) {
        return camisaRepository.findByEsRetro(retro).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // El método add se queda igual, pero ahora devuelve el DTO
    @Transactional
    public CamisaDTO add(Camisa camisa, Long tallaId, Integer stockInicial) {
        Camisa nuevaCamisa = camisaRepository.save(camisa);
        Talla talla = tallaRepository.findById(tallaId)
                .orElseThrow(() -> new RuntimeException("Talla no encontrada"));

        CamisaStock stock = new CamisaStock();
        stock.setCamisa(nuevaCamisa);
        stock.setTalla(talla);
        stock.setCantidad(stockInicial);

        nuevaCamisa.getInventario().add(stock);
        camisaRepository.save(nuevaCamisa);

        return convertirADTO(nuevaCamisa);
    }

    // En CamisaService.java:

    public void delete(Long id) {
        camisaRepository.deleteById(id);
    }


    @Transactional
public CamisaDTO update(Long id, Map<String, Object> payload) {
    // 1. Buscar la camisa
    Camisa camisa = camisaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Camisa no encontrada"));

    // 2. Actualizar datos básicos
    camisa.setNombre((String) payload.get("nombre"));
    camisa.setPrecio(Double.parseDouble(payload.get("precio").toString()));
    camisa.setEsRetro((Boolean) payload.get("esRetro"));
    
    if (payload.containsKey("imagen") && payload.get("imagen") != null) {
        camisa.setImagen((String) payload.get("imagen"));
    }

    // 3. ACTUALIZAR TALLA Y STOCK (La clave está aquí)
    Long tallaIdSolicitada = Long.parseLong(payload.get("tallaId").toString());
    Integer nuevaCantidad = Integer.parseInt(payload.get("cantidad").toString());

    // Buscamos si la camisa YA TIENE esa talla en su inventario
    Optional<CamisaStock> stockExistente = camisa.getInventario().stream()
            .filter(s -> s.getTalla().getId().equals(tallaIdSolicitada))
            .findFirst();

    if (stockExistente.isPresent()) {
        // Si la talla ya existía en esta camisa, solo actualizamos el número
        stockExistente.get().setCantidad(nuevaCantidad);
    } else {
        // SI LA TALLA NO EXISTÍA: Buscamos la entidad Talla y la agregamos al set
        Talla nuevaTalla = tallaRepository.findById(tallaIdSolicitada)
                .orElseThrow(() -> new RuntimeException("Talla no encontrada"));
        
        CamisaStock nuevoRegistro = new CamisaStock();
        nuevoRegistro.setCamisa(camisa);
        nuevoRegistro.setTalla(nuevaTalla);
        nuevoRegistro.setCantidad(nuevaCantidad);
        
        camisa.getInventario().add(nuevoRegistro);
    }

    // 4. Guardar y convertir a DTO
    Camisa guardada = camisaRepository.save(camisa);
    return convertirADTO(guardada);
}


@Transactional
public CamisaDTO agregarOActualizarStock(Long camisaId, Long tallaId, Integer cantidad) {
    Camisa camisa = camisaRepository.findById(camisaId)
            .orElseThrow(() -> new RuntimeException("Camisa no encontrada"));

    Talla talla = tallaRepository.findById(tallaId)
            .orElseThrow(() -> new RuntimeException("Talla no encontrada"));

    // Buscamos si ya existe esa talla para esa camisa
    Optional<CamisaStock> stockExistente = camisa.getInventario().stream()
            .filter(s -> s.getTalla().getId().equals(tallaId))
            .findFirst();

    if (stockExistente.isPresent()) {
        // Si ya existe, solo sumamos o actualizamos la cantidad
        stockExistente.get().setCantidad(cantidad);
    } else {
        // Si no existe, creamos un nuevo registro de stock
        CamisaStock nuevoStock = new CamisaStock();
        nuevoStock.setCamisa(camisa);
        nuevoStock.setTalla(talla);
        nuevoStock.setCantidad(cantidad);
        camisa.getInventario().add(nuevoStock);
    }

    return convertirADTO(camisaRepository.save(camisa));
}
}