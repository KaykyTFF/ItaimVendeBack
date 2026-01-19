package com.example.ItaimVende;

import org.springframework.scheduling.annotation.EnableAsync;

import com.example.ItaimVende.model.Usuario;
import com.example.ItaimVende.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
@EnableAsync
public class ItaimVendeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ItaimVendeApplication.class, args);
    }

    @Bean
    public CommandLineRunner demo(UsuarioRepository repository) {
        return (args) -> {
            // Tenta contar. Se der erro de tabela aqui, é porque falta o @Table(name="usuario")
            if (repository.count() == 0) {
                Usuario admin = new Usuario();
                admin.setNome("Admin Itaim");
                admin.setEmail("admin"); // Se o login pede email válido, talvez mude para admin@itaim.com

                // Criptografa a senha
                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                admin.setSenha(encoder.encode("123"));

                admin.setTelefone("89999999999");
                admin.setCidade("Paulistana");
                admin.setAtivo(true);
                // ------------------------------------------

                repository.save(admin);
                System.out.println("✅ Usuário Admin criado com sucesso!");
            }
        };
    }
}