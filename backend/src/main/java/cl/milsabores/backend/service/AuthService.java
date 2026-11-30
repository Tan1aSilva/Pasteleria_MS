package cl.milsabores.backend.service;

import cl.milsabores.backend.dto.AuthResponse;
import cl.milsabores.backend.dto.LoginRequest;
import cl.milsabores.backend.dto.RegistroRequest;
import cl.milsabores.backend.model.Rol;
import cl.milsabores.backend.model.Usuario;
import cl.milsabores.backend.repository.UsuarioRepository;
import cl.milsabores.backend.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest req) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(req.getEmail().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo electrónico o contraseña incorrectos"));

        if (!passwordEncoder.matches(req.getPassword(), usuario.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo electrónico o contraseña incorrectos");
        }

        String token = jwtService.generateToken(usuario);
        return new AuthResponse(token, usuario);
    }

    public AuthResponse registro(RegistroRequest req) {
        String emailNorm = req.getEmail().trim().toLowerCase();

        if (usuarioRepository.existsByEmailIgnoreCase(emailNorm)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo electrónico ya se encuentra registrado");
        }

        String codigoNorm = "";
        if (req.getCodigo() != null && !req.getCodigo().trim().isEmpty()) {
            codigoNorm = req.getCodigo().trim().toUpperCase();
            if (!"FELICES50".equals(codigoNorm)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código promocional no es válido");
            }
        }

        Usuario nuevo = new Usuario();
        nuevo.setNombre(req.getNombre().trim());
        nuevo.setEmail(emailNorm);
        nuevo.setPassword(passwordEncoder.encode(req.getPassword()));
        nuevo.setFechaNacimiento(req.getFechaNacimiento());
        nuevo.setTelefono(req.getTelefono() != null ? req.getTelefono().trim() : "");
        nuevo.setDireccion(req.getDireccion() != null ? req.getDireccion().trim() : "");
        nuevo.setCodigo(codigoNorm);
        nuevo.setPreferencia(req.getPreferencia() != null ? req.getPreferencia().trim() : "");
        nuevo.setRol(Rol.CLIENTE);

        Usuario guardado = usuarioRepository.save(nuevo);
        String token = jwtService.generateToken(guardado);
        return new AuthResponse(token, guardado);
    }
}
