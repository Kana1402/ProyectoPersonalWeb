package camisas.api.controller;

import camisas.api.dto.CamisaDTO;
import camisas.api.entity.Camisa;
import camisas.api.entity.Talla;
import camisas.api.repository.TallaRepository;
import camisas.api.service.CamisaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = {"http://127.0.0.1:3000", "http://localhost:3000"}) 
public class AdminController {

    @Autowired
    private CamisaService camisaService;

    @Autowired
    private TallaRepository tallaRepository;

    // --- 1. SUBIDA DE IMÁGENES ---
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) return ResponseEntity.badRequest().body("Archivo vacío");

            String nombreArchivo = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path rutaDirectorio = Paths.get("uploads");
            
            if (!Files.exists(rutaDirectorio)) {
                Files.createDirectories(rutaDirectorio);
            }

            Path rutaArchivo = rutaDirectorio.resolve(nombreArchivo);
            Files.copy(file.getInputStream(), rutaArchivo, StandardCopyOption.REPLACE_EXISTING);

            return ResponseEntity.ok("/uploads/" + nombreArchivo);
            
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Error al guardar imagen: " + e.getMessage());
        }
    }

    // --- 2. CATÁLOGO DE TALLAS (Para el select del Dashboard) ---
    @GetMapping("/tallas")
    public List<Talla> listarTallas() {
        return tallaRepository.findAll(); 
    }

    // --- 3. CRUD DE CAMISAS ---

    // LISTA
    @GetMapping("/camisetas")
    public List<CamisaDTO> listarTodas() {
        return camisaService.listarTodasDTO();
    }

    // GUARDAR NUEVA
    @PostMapping("/camisetas")
    public ResponseEntity<CamisaDTO> guardar(@RequestBody Map<String, Object> payload) {
        try {
            Camisa camisa = mapearCamisa(payload);
            Long tallaId = Long.parseLong(payload.get("tallaId").toString());
            Integer cantidad = Integer.parseInt(payload.get("cantidad").toString());

            return ResponseEntity.ok(camisaService.add(camisa, tallaId, cantidad));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ACTUALIZAR EXISTENTE
    @PutMapping("/camisetas/{id}")
    public ResponseEntity<CamisaDTO> actualizar(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            // Reutilizamos la lógica del service para actualizar
            CamisaDTO actualizada = camisaService.update(id, payload);
            return ResponseEntity.ok(actualizada);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ELIMINAR
    @DeleteMapping("/camisetas/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        try {
            camisaService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Método privado auxiliar para no repetir código de mapeo
    private Camisa mapearCamisa(Map<String, Object> payload) {
        Camisa camisa = new Camisa();
        camisa.setNombre((String) payload.get("nombre"));
        camisa.setPrecio(Double.parseDouble(payload.get("precio").toString()));
        if (payload.containsKey("imagen")) {
            camisa.setImagen((String) payload.get("imagen"));
        }
        camisa.setEsRetro((Boolean) payload.get("esRetro"));
        return camisa;
    }
}