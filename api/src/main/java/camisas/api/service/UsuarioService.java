package camisas.api.service;

import lombok.Data;

import java.util.List;

import org.springframework.stereotype.Service;

import camisas.api.entity.Usuario;
import camisas.api.repository.UsuarioRepository;

@Service
@Data
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public Usuario add(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }
    
    public List<Usuario> getAll() {
        return usuarioRepository.findAll();
    }

    public void delete(Long id) {
        usuarioRepository.deleteById(id);
    }

    public Usuario update(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }


}
