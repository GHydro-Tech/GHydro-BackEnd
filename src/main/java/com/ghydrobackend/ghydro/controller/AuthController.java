package com.ghydrobackend.ghydro.controller;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ghydrobackend.ghydro.dto.AuthenticationDTO;
import com.ghydrobackend.ghydro.dto.LoginResponseDTO;
import com.ghydrobackend.ghydro.dto.ProfileResponseDTO;
import com.ghydrobackend.ghydro.dto.RegisterDTO;
import com.ghydrobackend.ghydro.model.Funcionario;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.FuncionarioRepository;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;
import com.ghydrobackend.ghydro.security.TokenService;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@RestController
@RequestMapping("auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final ProprietarioRepository proprietarioRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager,
                          UsuarioRepository usuarioRepository,
                          ProprietarioRepository proprietarioRepository,
                          FuncionarioRepository funcionarioRepository,
                          TokenService tokenService,
                          PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.proprietarioRepository = proprietarioRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/me")
    public ResponseEntity<ProfileResponseDTO> me(Authentication authentication) {
        Usuario usuario = (Usuario) authentication.getPrincipal();
        Proprietario proprietario = usuario.getProprietario();
        String nome = proprietario == null ? null : proprietario.getNome();
        if (nome == null || nome.isBlank()) {
            nome = usuario.getEmail();
        }
        return ResponseEntity.ok(new ProfileResponseDTO(
                usuario.getId(), nome, usuario.getEmail(), usuario.getRole(),
                proprietario == null ? null : proprietario.getCpf()));
    }

    @PostMapping("/login")
    public ResponseEntity login(@Valid @RequestBody AuthenticationDTO data) {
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
    public ResponseEntity register(@Valid @RequestBody RegisterDTO data) {
        if (this.usuarioRepository.findByEmail(data.email()) != null) {
            return ResponseEntity.badRequest().body("Este email já está em uso.");
        }

        String encryptedPassword = new BCryptPasswordEncoder().encode(data.senha());
        
        Usuario novoUsuario = new Usuario();
        novoUsuario.setEmail(data.email());
        novoUsuario.setSenha(encryptedPassword);
        novoUsuario.setRole(data.role());

        // Se for PRODUTOR, cria a entidade do arquivo Proprietario.java
        if (data.role() == com.ghydrobackend.ghydro.model.enums.UserRole.PRODUTOR) {
            Proprietario novoProprietario = new Proprietario();
            
            novoProprietario.setNome("Produtor (Em Configuração)");
            novoProprietario.setCpf("00000000000");
            novoProprietario.setUsuario(novoUsuario);
            
            proprietarioRepository.save(novoProprietario);
        
        // Se for ADMIN ou TECNICO -> Trata como Funcionario Global
        } else if (data.role() == UserRole.ADMIN || data.role() == UserRole.TECNICO) {
        Funcionario novoFuncionario = new Funcionario();
        novoFuncionario.setNomeFuncionario("Funcionário (Em Configuração)");
        novoFuncionario.setCpfFuncionario("00000000000");
        novoFuncionario.setTelefoneFuncionario("(00)000000000");
        novoFuncionario.setUsuario(novoUsuario);

        funcionarioRepository.save(novoFuncionario);
        } else {
            return ResponseEntity.badRequest().body("Role de usuário inválida.");
        }

        return ResponseEntity.ok("Usuário cadastrado com sucesso!");
    }
}
