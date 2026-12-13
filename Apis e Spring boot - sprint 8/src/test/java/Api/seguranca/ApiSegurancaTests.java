package Api.seguranca;

import Api.seguranca.model.Usuario;
import Api.seguranca.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiSegurancaTests {

    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository repository;

    private String json(String nome, String email, String senha) {
        return "{\"nome\":\"" + nome + "\",\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}";
    }

    private String login(String email, String senha) throws Exception {
        MvcResult r = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}"))
                .andExpect(status().isOk()).andReturn();
        Matcher m = Pattern.compile("\"token\":\"([^\"]+)\"").matcher(r.getResponse().getContentAsString());
        assertThat(m.find()).isTrue();
        return m.group(1);
    }

    @Test
    void registroSalvaHashENaoRetornaSenha() throws Exception {
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Ana", "ana@teste.com", "Senha@123")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana@teste.com"))
                .andExpect(jsonPath("$.perfil").value("comum"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        Usuario u = repository.findByEmailIgnoreCase("ana@teste.com").orElseThrow();
        assertThat(u.getSenha()).isNotEqualTo("Senha@123").startsWith("$2");

        // e-mail unico
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Ana 2", "ana@teste.com", "Senha@123")))
                .andExpect(status().isConflict());
    }

    @Test
    void validacaoDoRegistro() throws Exception {
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("", "email-invalido", "123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes").isArray());
    }

    @Test
    void loginEPerfilComJwt() throws Exception {
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                .content(json("Bia", "bia@teste.com", "Senha@123"))).andExpect(status().isCreated());

        mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"bia@teste.com\",\"senha\":\"errada123\"}"))
                .andExpect(status().isUnauthorized());

        String token = login("bia@teste.com", "Senha@123");

        mvc.perform(get("/perfil")).andExpect(status().isUnauthorized());
        mvc.perform(get("/perfil").header("Authorization", "Bearer token.falso.aqui"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/perfil").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("bia@teste.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void rbacBloqueiaComumELiberaAdmin() throws Exception {
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                .content(json("Caio", "caio@teste.com", "Senha@123"))).andExpect(status().isCreated());
        Long idCaio = repository.findByEmailIgnoreCase("caio@teste.com").orElseThrow().getId();

        String tokenComum = login("caio@teste.com", "Senha@123");
        String tokenAdmin = login("admin@teste.com", "Admin@12345");

        mvc.perform(delete("/usuarios/" + idCaio)).andExpect(status().isUnauthorized());
        mvc.perform(delete("/usuarios/" + idCaio).header("Authorization", "Bearer " + tokenComum))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
        mvc.perform(get("/usuarios").header("Authorization", "Bearer " + tokenComum))
                .andExpect(status().isForbidden());

        mvc.perform(get("/usuarios").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].senha").doesNotExist());
        mvc.perform(delete("/usuarios/" + idCaio).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/usuarios/" + idCaio).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNotFound());
    }

    @Test
    void swaggerDisponivelComBearerAuth() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/usuarios/{id}'].delete").exists());
        mvc.perform(get("/api-docs")).andExpect(status().is3xxRedirection());
    }
}
