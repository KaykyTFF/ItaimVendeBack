package com.example.ItaimVende.controller;

import com.example.ItaimVende.model.Usuario;
import com.example.ItaimVende.repository.UsuarioRepository;
import com.example.ItaimVende.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // <--- IMPORTANTE
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmailService emailService;

    // Criamos o encriptador
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // --- 1. CADASTRO ---
    @PostMapping("/cadastro")
    public ResponseEntity<String> cadastrar(@RequestBody Usuario usuario) {
        // 1. Normalização (Mantida)
        if (usuario.getEmail() != null) usuario.setEmail(usuario.getEmail().trim().toLowerCase());
        if (usuario.getUsername() != null) usuario.setUsername(usuario.getUsername().trim());

        // --- NOVA VALIDAÇÃO: Senha Forte ---
        if (!isSenhaForte(usuario.getSenha())) {
            return ResponseEntity.badRequest().body("Senha fraca. Use mín. 8 caracteres, 1 maiúscula e 1 símbolo.");
        }

        // Recupera o usuário pelo e-mail (sua lógica original)
        Usuario usuarioPorEmail = usuarioRepository.findByEmail(usuario.getEmail()).orElse(null);

        // --- NOVAS VALIDAÇÕES: CPF, Username e Telefone ---
        // A lógica é: Se existe no banco E (não existe usuário com esse email OU o ID é diferente), então é duplicado.

        // Verifica CPF
        Usuario donoCpf = usuarioRepository.findByCpf(usuario.getCpf()).orElse(null);
        if (donoCpf != null) {
            // Se o dono do CPF não for o mesmo usuário que estamos tentando cadastrar/atualizar...
            if (usuarioPorEmail == null || !donoCpf.getId().equals(usuarioPorEmail.getId())) {
                return ResponseEntity.badRequest().body("Este CPF já está cadastrado.");
            }
        }

        // Verifica Username
        Usuario donoUser = usuarioRepository.findByUsername(usuario.getUsername()).orElse(null);
        if (donoUser != null) {
            if (usuarioPorEmail == null || !donoUser.getId().equals(usuarioPorEmail.getId())) {
                return ResponseEntity.badRequest().body("Este nome de usuário já está em uso.");
            }
        }

        // Verifica Telefone
        Usuario donoTel = usuarioRepository.findByTelefone(usuario.getTelefone()).orElse(null);
        if (donoTel != null) {
            if (usuarioPorEmail == null || !donoTel.getId().equals(usuarioPorEmail.getId())) {
                return ResponseEntity.badRequest().body("Este telefone já está vinculado a outra conta.");
            }
        }

        // --- DAQUI PARA BAIXO É O TEU CÓDIGO ORIGINAL (INTACTO) ---

        // Se o usuário JÁ EXISTE (pelo e-mail):
        if (usuarioPorEmail != null) {
            // Cenário A: A conta já está ATIVA. Aí sim é erro.
            if (usuarioPorEmail.isAtivo()) {
                return ResponseEntity.badRequest().body("E-mail já cadastrado.");
            }

            // Cenário B: A conta existe mas está INATIVA (o caso que estava dando erro).
            usuarioPorEmail.setNome(usuario.getNome());

            // Atualizamos os campos novos também, caso ele tenha corrigido
            usuarioPorEmail.setCpf(usuario.getCpf());
            usuarioPorEmail.setUsername(usuario.getUsername());
            usuarioPorEmail.setDataNascimento(usuario.getDataNascimento());

            usuarioPorEmail.setCidade(usuario.getCidade());
            usuarioPorEmail.setTelefone(usuario.getTelefone());
            usuarioPorEmail.setBairro(usuario.getBairro());

            // Criptografa a nova senha (caso ele tenha mudado)
            usuarioPorEmail.setSenha(passwordEncoder.encode(usuario.getSenha()));

            // Gera NOVO código
            String novoCodigo = String.valueOf(new Random().nextInt(900000) + 100000);
            usuarioPorEmail.setTokenVerificacao(novoCodigo);

            usuarioRepository.save(usuarioPorEmail);

            // Reenvia o email
            try {
                emailService.enviarCodigoConfirmacao(usuarioPorEmail.getEmail(), novoCodigo);
            } catch (Exception e) {
                return ResponseEntity.status(500).body("Erro ao enviar e-mail.");
            }

            return ResponseEntity.ok("Cadastro atualizado e código reenviado!");
        }

        // --- Se não existe (Cenário Novo Usuário) ---

        // Criptografa a senha
        String senhaCriptografada = passwordEncoder.encode(usuario.getSenha());
        usuario.setSenha(senhaCriptografada);

        String codigo = String.valueOf(new Random().nextInt(900000) + 100000);

        usuario.setAtivo(false);
        usuario.setTokenVerificacao(codigo);

        usuarioRepository.save(usuario);

        try {
            emailService.enviarCodigoConfirmacao(usuario.getEmail(), codigo);
        } catch (Exception e) {
            usuarioRepository.delete(usuario);
            return ResponseEntity.status(500).body("Erro ao enviar e-mail.");
        }

        return ResponseEntity.ok("Código enviado!");
    }

    // --- 2. CONFIRMAR CADASTRO ---
    @PostMapping("/confirmar-cadastro")
    public ResponseEntity<String> confirmarCadastro(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String codigo = payload.get("codigo");

        if (email != null) email = email.trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);

        if (usuario == null) return ResponseEntity.badRequest().body("Usuário não encontrado.");
        if (usuario.isAtivo()) return ResponseEntity.ok("Sua conta já está ativa.");

        if (usuario.getTokenVerificacao() != null && usuario.getTokenVerificacao().equals(codigo)) {
            usuario.setAtivo(true);
            usuario.setTokenVerificacao(null);
            usuarioRepository.save(usuario);
            return ResponseEntity.ok("Conta ativada com sucesso!");
        } else {
            return ResponseEntity.badRequest().body("Código incorreto.");
        }
    }

    // --- 3. LOGIN (COM CRIPTOGRAFIA) ---
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario loginData) {
        if (loginData.getEmail() != null) {
            loginData.setEmail(loginData.getEmail().trim().toLowerCase());
        }

        Usuario usuario = usuarioRepository.findByEmail(loginData.getEmail()).orElse(null);

        // Se usuário não existe
        if (usuario == null) {
            return ResponseEntity.status(401).body("E-mail ou senha incorretos.");
        }

        // --- COMPARAÇÃO SEGURA ---
        if (!passwordEncoder.matches(loginData.getSenha(), usuario.getSenha())) {
            return ResponseEntity.status(401).body("E-mail ou senha incorretos.");
        }
        // -------------------------

        if (!usuario.isAtivo()) {
            return ResponseEntity.status(403).body("Conta não ativada. Verifique seu e-mail.");
        }

        return ResponseEntity.ok(usuario);
    }

    // --- 4. REENVIAR CÓDIGO ---
    @PostMapping("/reenviar-codigo")
    public ResponseEntity<String> reenviarCodigo(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        if (email != null) email = email.trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        if (usuario == null) return ResponseEntity.badRequest().body("E-mail não encontrado.");
        if (usuario.isAtivo()) return ResponseEntity.badRequest().body("Conta já ativa.");

        String novoCodigo = String.valueOf(new Random().nextInt(900000) + 100000);
        usuario.setTokenVerificacao(novoCodigo);
        usuarioRepository.save(usuario);

        try {
            emailService.enviarCodigoConfirmacao(usuario.getEmail(), novoCodigo);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erro no envio.");
        }
        return ResponseEntity.ok("Código reenviado!");
    }

    // --- 5. ESQUECEU SENHA ---
    @PostMapping("/esqueceu-senha")
    public ResponseEntity<String> esqueceuSenha(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        if (email != null) email = email.trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        if (usuario == null) return ResponseEntity.ok("Código enviado.");

        String token = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        usuario.setTokenRedefinicaoSenha(token);
        usuario.setTokenExpiracao(LocalDateTime.now().plusMinutes(30));
        usuarioRepository.save(usuario);

        emailService.enviarEmailRecuperacao(email, token);
        return ResponseEntity.ok("Código enviado.");
    }

    // --- 6. REDEFINIR SENHA (COM CRIPTOGRAFIA) ---
    @PostMapping("/redefinir-senha")
    public ResponseEntity<String> redefinirSenha(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String token = payload.get("token");
        String novaSenha = payload.get("novaSenha");

        if (email != null) email = email.trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        if (usuario == null) return ResponseEntity.badRequest().body("Usuário não encontrado.");

        if (usuario.getTokenRedefinicaoSenha() == null || !usuario.getTokenRedefinicaoSenha().equals(token)) {
            return ResponseEntity.badRequest().body("Código inválido.");
        }
        if (usuario.getTokenExpiracao().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("Código expirado.");
        }

        // --- CRIPTOGRAFA A NOVA SENHA ---
        usuario.setSenha(passwordEncoder.encode(novaSenha));
        // --------------------------------

        usuario.setTokenRedefinicaoSenha(null);
        usuario.setTokenExpiracao(null);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok("Senha alterada com sucesso!");
    }

    private boolean isSenhaForte(String senha) {
        // Regra: Mínimo 8 chars, 1 Maiúscula, 1 Minúscula, 1 Símbolo
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,}$";
        return senha.matches(regex);
    }

    @GetMapping("/verificar-email")
    public ResponseEntity<Boolean> verificarEmail(@RequestParam String email) {
        // Retorna true se existe, false se não existe
        boolean existe = usuarioRepository.existsByEmail(email.trim().toLowerCase());
        return ResponseEntity.ok(existe);
    }
}