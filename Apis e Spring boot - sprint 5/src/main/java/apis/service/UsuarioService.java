package apis.service;

import apis.dto.UsuarioRequestDTO;
import apis.dto.UsuarioResponseDTO;
import apis.exception.InsufficientFundsError;
import apis.exception.UserAlreadyExistsError;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UsuarioService {

    private final Map<String, UsuarioResponseDTO> usuariosPorEmail = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {
        if (usuariosPorEmail.containsKey(dto.getEmail().toLowerCase())) {
            throw new UserAlreadyExistsError("Já existe um usuário cadastrado com este e-mail.");
        }

        if (dto.getIdade() < 18) {
            throw new InsufficientFundsError("Usuários menores de 18 anos não podem se cadastrar sem responsável.");
        }

        UsuarioResponseDTO response = new UsuarioResponseDTO(
                idGenerator.getAndIncrement(),
                dto.getNome(),
                dto.getEmail(),
                dto.getIdade(),
                LocalDateTime.now()
        );

        usuariosPorEmail.put(dto.getEmail().toLowerCase(), response);
        return response;
    }

    public UsuarioResponseDTO buscarPorEmail(String email) {
        UsuarioResponseDTO usuario = usuariosPorEmail.get(email.toLowerCase());
        if (usuario == null) {
            throw new UserAlreadyExistsError("Usuário não encontrado para o e-mail informado.");
        }
        return usuario;
    }
}
