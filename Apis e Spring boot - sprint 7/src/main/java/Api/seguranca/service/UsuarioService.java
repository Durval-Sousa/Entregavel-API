package Api.seguranca.service;

import Api.seguranca.dto.UsuarioResponse;
import Api.seguranca.exception.OperacaoNaoPermitidaException;
import Api.seguranca.exception.RecursoNaoEncontradoException;
import Api.seguranca.model.Perfil;
import Api.seguranca.model.Usuario;
import Api.seguranca.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return UsuarioResponse.de(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repository.findAll().stream().map(UsuarioResponse::de).toList();
    }

    @Transactional
    public void excluir(Long id, Long idUsuarioLogado) {
        if (id.equals(idUsuarioLogado)) {
            throw new OperacaoNaoPermitidaException("O administrador nao pode excluir a propria conta.");
        }
        repository.delete(buscarEntidade(id));
    }

    @Transactional
    public UsuarioResponse alterarPerfil(Long id, String novoPerfil, Long idUsuarioLogado) {
        if (id.equals(idUsuarioLogado)) {
            throw new OperacaoNaoPermitidaException("O administrador nao pode alterar o proprio perfil.");
        }
        Usuario u = buscarEntidade(id);
        u.setPerfil(Perfil.fromValor(novoPerfil));
        return UsuarioResponse.de(repository.save(u));
    }

    private Usuario buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario com id " + id + " nao encontrado"));
    }
}
