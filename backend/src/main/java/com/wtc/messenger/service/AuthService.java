package com.wtc.messenger.service;

import com.wtc.messenger.config.JwtUtil;
import com.wtc.messenger.dto.LoginRequest;
import com.wtc.messenger.dto.LoginResponse;
import com.wtc.messenger.model.UserDocument;
import com.wtc.messenger.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil; // Injeção da classe utilitária do JWT

    public LoginResponse autenticar(LoginRequest request) {
        Optional<UserDocument> userOpt = userRepository.findByEmail(request.getEmail());

        if (userOpt.isPresent()) {
            UserDocument user = userOpt.get();

            // Validação de credenciais por comparação direta
            if (user.getPassword().equals(request.getPassword())) {

                // Geração do token JWT estruturado com claims do usuário
                String tokenRealJwt = jwtUtil.generateToken(
                        user.getEmail(),
                        user.getRole(),
                        user.getCustomerId()
                );

                return new LoginResponse(
                        tokenRealJwt,
                        user.getRole(),
                        user.getCustomerId()
                );
            }
        }

        throw new RuntimeException("E-mail ou senha inválidos.");
    }
}