package com.ghydrobackend.ghydro.controller;

import com.ghydrobackend.ghydro.dto.AuthenticationDTO;
import com.ghydrobackend.ghydro.dto.LoginResponseDTO;
import com.ghydrobackend.ghydro.dto.MeResponseDTO;
import com.ghydrobackend.ghydro.dto.RegisterDTO;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;
import com.ghydrobackend.ghydro.security.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("auth")
public class AuthController {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepository repository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private ProprietarioRepository proprietarioRepository;

    @GetMapping("/me")
    public ResponseEntity<MeResponseDTO> me(@AuthenticationPrincipal Usuario usuario) {
        Proprietario proprietario = usuario.getProprietario();
        if (proprietario == null) {
            proprietario = proprietarioRepository.findByUsuarioId(usuario.getId()).orElse(null);
        }
        String nome = proprietario == null ? null : proprietario.getNome();
        if (nome == null || nome.isBlank()) {
            nome = usuario.getEmail();
        }

        return ResponseEntity.ok(new MeResponseDTO(
                usuario.getId(), nome, usuario.getEmail(), usuario.getRole(),
                proprietario == null ? null : proprietario.getCpf()));
    }

    @PostMapping("/login")
    public ResponseEntity login(@RequestBody AuthenticationDTO data) {
        // O Spring Security exige que a gente encapsule o email e a senha nesse token interno dele
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.email(), data.senha());
        
        // Aqui o Spring vai lá no AutenticacaoService, busca o usuário e compara a senha criptografada
        var auth = this.authenticationManager.authenticate(usernamePassword);

        // Se a senha bater, geramos o token JWT
        var token = tokenService.gerarToken((Usuario) auth.getPrincipal());

        return ResponseEntity.ok(new LoginResponseDTO(token));
    }

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<?> register(@RequestBody RegisterDTO data) {
        String nome = data.nome() == null ? "" : data.nome().trim();
        String email = data.email() == null ? "" : data.email().trim().toLowerCase(Locale.ROOT);
        String senha = data.senha();

        if (nome.length() < 2) {
            return ResponseEntity.badRequest().body(Map.of("message", "Informe um nome com pelo menos 2 caracteres."));
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Informe um e-mail válido."));
        }
        if (senha == null || senha.length() < 8 || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            return ResponseEntity.badRequest().body(Map.of("message", "A senha deve ter ao menos 8 caracteres e no máximo 72 bytes."));
        }
        if (this.repository.findByEmail(email) != null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Este e-mail já está em uso."));
        }

        Proprietario proprietario = new Proprietario();
        proprietario.setNome(nome);
        proprietario = this.proprietarioRepository.save(proprietario);

        String encryptedPassword = new BCryptPasswordEncoder().encode(senha);
        Usuario newUser = new Usuario(null, email, encryptedPassword, UserRole.PRODUTOR, proprietario);
        this.repository.save(newUser);

        return ResponseEntity.ok("Usuário cadastrado com sucesso!");
    }
}
