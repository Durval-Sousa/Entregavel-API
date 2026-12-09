package api.service;

import api.dto.ProdutoPaginaResponse;
import api.dto.ProdutoResponseDTO;
import api.dto.PaginacaoMeta;
import api.model.Produto;
import api.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ProdutoService {

    @Value("${api.pagination.max-page-size:100}")
    private int maxPageSize;

    @Value("${api.pagination.default-page-size:10}")
    private int defaultPageSize;

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    public ProdutoPaginaResponse listarProdutos(
            Integer page,
            Integer limit,
            String sort,
            String order,
            String categoria,
            Boolean ativo,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        int pagina = (page != null && page > 0) ? page - 1 : 0;

        int tamanho = (limit != null && limit > 0) ? Math.min(limit, maxPageSize) : defaultPageSize;

        Sort ordenacao = Sort.unsorted();
        if (sort != null && !sort.isBlank()) {
            Sort.Direction direcao = (order != null && order.equalsIgnoreCase("desc"))
                    ? Sort.Direction.DESC : Sort.Direction.ASC;
            ordenacao = Sort.by(direcao, sort);
        }

        Pageable pageable = PageRequest.of(pagina, tamanho, ordenacao);

        Page<Produto> paginaProdutos;
        if (categoria != null && !categoria.isBlank() && ativo != null) {
            paginaProdutos = produtoRepository.findByCategoriaAndAtivo(categoria, ativo, pageable);
        } else if (minPrice != null && maxPrice != null && ativo != null) {
            paginaProdutos = produtoRepository.findByPrecoBetweenAndAtivo(minPrice, maxPrice, ativo, pageable);
        } else if (categoria != null && !categoria.isBlank()) {
            paginaProdutos = produtoRepository.findByCategoriaAndAtivo(categoria, true, pageable);
        } else if (minPrice != null && maxPrice != null) {
            paginaProdutos = produtoRepository.findByPrecoBetweenAndAtivo(minPrice, maxPrice, true, pageable);
        } else {
            paginaProdutos = produtoRepository.findAll(pageable);
        }

        List<ProdutoResponseDTO> data = paginaProdutos.getContent().stream()
                .map(this::toDTO)
                .toList();

        PaginacaoMeta meta = new PaginacaoMeta(
                (int) paginaProdutos.getTotalElements(),
                tamanho,
                paginaProdutos.getNumber() + 1,
                paginaProdutos.getTotalPages()
        );

        adicionarLinksHateoas(meta, pagina, tamanho, sort, order, categoria, ativo, minPrice, maxPrice);

        return new ProdutoPaginaResponse(data, meta);
    }

    private void adicionarLinksHateoas(PaginacaoMeta meta, int pagina, int tamanho,
                                       String sort, String order,
                                       String categoria, Boolean ativo,
                                       BigDecimal minPrice, BigDecimal maxPrice) {
        String baseUrl = ServletUriComponentsBuilder.fromCurrentRequest().build().toUriString();
        String baseSemParametros = baseUrl.contains("?") ? baseUrl.split("\\?")[0] : baseUrl;

        // Monta query string preservando filtros
        StringBuilder query = new StringBuilder();
        boolean primeiro = true;

        if (categoria != null && !categoria.isBlank()) {
            query.append(primeiro ? "?" : "&").append("categoria=").append(categoria);
            primeiro = false;
        }
        if (ativo != null) {
            query.append(primeiro ? "?" : "&").append("ativo=").append(ativo);
            primeiro = false;
        }
        if (minPrice != null) {
            query.append(primeiro ? "?" : "&").append("minPrice=").append(minPrice);
            primeiro = false;
        }
        if (maxPrice != null) {
            query.append(primeiro ? "?" : "&").append("maxPrice=").append(maxPrice);
            primeiro = false;
        }
        if (sort != null && !sort.isBlank()) {
            query.append(primeiro ? "?" : "&").append("sort=").append(sort);
            primeiro = false;
        }
        if (order != null && !order.isBlank()) {
            query.append(primeiro ? "?" : "&").append("order=").append(order);
            primeiro = false;
        }

        String sufixoFiltros = query.toString();
        int paginaAtual = pagina + 1;

        meta.adicionarLink("first", baseSemParametros + "?page=1&limit=" + tamanho + sufixoFiltros);
        if (paginaAtual > 1) {
            meta.adicionarLink("prev", baseSemParametros + "?page=" + (paginaAtual - 1) + "&limit=" + tamanho + sufixoFiltros);
        } else {
            meta.adicionarLink("prev", null);
        }
        meta.adicionarLink("self", baseUrl);
        if (paginaAtual < meta.getTotalPages()) {
            meta.adicionarLink("next", baseSemParametros + "?page=" + (paginaAtual + 1) + "&limit=" + tamanho + sufixoFiltros);
        } else {
            meta.adicionarLink("next", null);
        }
        meta.adicionarLink("last", baseSemParametros + "?page=" + meta.getTotalPages() + "&limit=" + tamanho + sufixoFiltros);
    }

    private ProdutoResponseDTO toDTO(Produto produto) {
        return new ProdutoResponseDTO(
                produto.getId(),
                produto.getNome(),
                produto.getCategoria(),
                produto.getPreco(),
                produto.getAtivo()
        );
    }
}
