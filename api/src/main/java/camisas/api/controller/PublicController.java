package camisas.api.controller;

import camisas.api.dto.CamisaDTO;

import camisas.api.service.CamisaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/public")
@CrossOrigin(origins = "*")
public class PublicController {

    @Autowired
    private CamisaService camisaService;

    @GetMapping("/camisetas")
    public List<CamisaDTO> listarCamisetas() {
        // Ahora devuelve la lista limpia
        return camisaService.listarTodasDTO();
    }

    @GetMapping("/camisetas/retro")
    public List<CamisaDTO> listarRetros() {
        return camisaService.listarRetrosDTO(true);
    }

}