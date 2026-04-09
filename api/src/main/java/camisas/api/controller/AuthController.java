package camisas.api.controller;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.Data;
import camisas.api.service.AuthService;


@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // Importante para que el frontend pueda conectar
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        boolean esValido = authService.validarLogin(request.getUsername(), request.getPassword());
        
        if (esValido) {
            // Por ahora devolvemos un JSON simple, luego podrías generar un JWT
            return ResponseEntity.ok(Collections.singletonMap("token", "fake-jwt-token"));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales inválidas");
        }
    }
}

// Clase auxiliar para recibir el JSON
@Data
class LoginRequest {
    private String username;
    private String password;
    // Getters y Setters...
}