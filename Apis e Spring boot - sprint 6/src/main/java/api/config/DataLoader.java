package api.config;


import api.model.Produto;
import api.repository.ProdutoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initDados(ProdutoRepository produtoRepository) {
        return args -> {
            produtoRepository.save(new Produto("Notebook Dell", "Eletrônicos", new BigDecimal("3500.00"), true));
            produtoRepository.save(new Produto("iPhone 15", "Eletrônicos", new BigDecimal("5500.00"), true));
            produtoRepository.save(new Produto("Samsung Galaxy S24", "Eletrônicos", new BigDecimal("4200.00"), true));
            produtoRepository.save(new Produto("Mouse Logitech", "Eletrônicos", new BigDecimal("150.00"), true));
            produtoRepository.save(new Produto("Teclado Mecânico", "Eletrônicos", new BigDecimal("350.00"), false));
            produtoRepository.save(new Produto("Camiseta Nike", "Vestuário", new BigDecimal("120.00"), true));
            produtoRepository.save(new Produto("Tênis Adidas", "Vestuário", new BigDecimal("300.00"), true));
            produtoRepository.save(new Produto("Calça Jeans", "Vestuário", new BigDecimal("180.00"), true));
            produtoRepository.save(new Produto("Livro Clean Code", "Livros", new BigDecimal("80.00"), true));
            produtoRepository.save(new Produto("Livro Design Patterns", "Livros", new BigDecimal("90.00"), true));
            produtoRepository.save(new Produto("Mochila", "Acessórios", new BigDecimal("200.00"), true));
            produtoRepository.save(new Produto("Garrafa Térmica", "Acessórios", new BigDecimal("60.00"), false));
            produtoRepository.save(new Produto("Fone de Ouvido", "Eletrônicos", new BigDecimal("250.00"), true));
            produtoRepository.save(new Produto("Smartwatch", "Eletrônicos", new BigDecimal("800.00"), true));
            produtoRepository.save(new Produto("Cafeteira", "Eletrodomésticos", new BigDecimal("400.00"), true));
        };
    }
}