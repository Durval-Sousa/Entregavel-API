package Api.seguranca.service;

import Api.seguranca.dto.UsuarioResponse;
import Api.seguranca.exception.OperacaoNaoPermitidaException;
import Api.seguranca.exception.RecursoNaoEncontradoException;
import Api.seguranca.model.Perfil;
import Api.seguranca.model.Usuario;
import Api.seguranca.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import Api.seguranca.dto.AtualizarUsuarioRequest;
import Api.seguranca.dto.PaginaResponse;
import Api.seguranca.exception.EmailJaCadastradoException;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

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
    @Transactional(readOnly = true)
    public PaginaResponse<UsuarioResponse> pesquisar(
            String nome,
            String email,
            String perfil,
            int pagina,
            int tamanho
    ) {
        if (pagina < 0 || tamanho < 1 || tamanho > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pagina deve ser >= 0 e tamanho deve estar entre 1 e 100"
            );
        }

        Specification<Usuario> filtro =
                (root, query, cb) -> cb.conjunction();

        if (nome != null && !nome.isBlank()) {
            String termo = nome.trim().toLowerCase(Locale.ROOT);
            filtro = filtro.and((root, query, cb) ->
                    cb.greaterThan(
                            cb.locate(cb.lower(root.<String>get("nome")), termo),
                            0
                    )
            );
        }

        if (email != null && !email.isBlank()) {
            String termo = email.trim().toLowerCase(Locale.ROOT);
            filtro = filtro.and((root, query, cb) ->
                    cb.equal(cb.lower(root.<String>get("email")), termo)
            );
        }

        if (perfil != null && !perfil.isBlank()) {
            final Perfil perfilSelecionado;

            try {
                perfilSelecionado = Perfil.fromValor(perfil.trim());
            } catch (IllegalArgumentException ex) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Perfil deve ser 'comum' ou 'admin'"
                );
            }

            filtro = filtro.and((root, query, cb) ->
                    cb.equal(root.get("perfil"), perfilSelecionado)
            );
        }

        var pageable = PageRequest.of(
                pagina,
                tamanho,
                Sort.by(Sort.Direction.ASC, "id")
        );

        var resultado = repository.findAll(filtro, pageable)
                .map(UsuarioResponse::de);

        return PaginaResponse.de(resultado);
    }

    @Transactional
    public UsuarioResponse atualizar(
            Long id,
            AtualizarUsuarioRequest dados
    ) {
        Usuario usuario = buscarEntidade(id);

        String email = dados.email().trim().toLowerCase(Locale.ROOT);

        repository.findByEmailIgnoreCase(email).ifPresent(outro -> {
            if (!outro.getId().equals(id)) {
                throw new EmailJaCadastradoException(
                        "Email ja cadastrado."
                );
            }
        });

        usuario.setNome(dados.nome().trim());
        usuario.setEmail(email);

        return UsuarioResponse.de(repository.saveAndFlush(usuario));
    }

    private Usuario buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario com id " + id + " nao encontrado"));
    }
}
