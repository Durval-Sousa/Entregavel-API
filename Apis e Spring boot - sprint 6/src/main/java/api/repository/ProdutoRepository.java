package api.repository;

import api.model.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    Page<Produto> findByCategoriaAndAtivo(String categoria, Boolean ativo, Pageable pageable);

    Page<Produto> findByPrecoBetweenAndAtivo(BigDecimal minPrice, BigDecimal maxPrice, Boolean ativo, Pageable pageable);

    Page<Produto> findByNomeContainingIgnoreCase(String nome, Pageable pageable);

    Long countByAtivo(Boolean ativo);
}