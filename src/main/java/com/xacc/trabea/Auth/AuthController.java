package com.xacc.trabea.Auth;

import com.xacc.trabea.Auth.dto.AuthTokenRequest;
import com.xacc.trabea.Auth.dto.AuthTokenResponse;
import com.xacc.trabea.Role.RoleService;
import com.xacc.trabea.Role.dto.RoleResponseDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RoleService roleService;

    // Endpoint 1: Ambil seluruh opsi Role untuk dropdown Login
    @Tag(name = "AUTH")
    @GetMapping("/roles")
    public ResponseEntity<List<RoleResponseDto>> getAllRoles() {
        log.info("[API REQUEST] GET /api/v1/auth/roles dipanggil");
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    // Endpoint 2: Login & Generate Token
    @Tag(name = "AUTH")
    @PostMapping("/create-token")
    public ResponseEntity<AuthTokenResponse> createToken(@Valid @RequestBody AuthTokenRequest dto) {
        return ResponseEntity.ok(authService.createToken(dto));
    }

    @Tag(name = "AUTH")
    @GetMapping("/debug/session")
    public Map<String, Object> inspectSession(
            HttpSession session,
            Authentication authentication
    ){
        boolean isAuthenticated = authentication != null && authentication.isAuthenticated();

        return Map.of(
                "sessionId", session.getId(),
                "isNew", session.isNew(),
                "authenticated", isAuthenticated,
                "authorities", isAuthenticated ? authentication.getAuthorities() : List.of()
                //                ,"credentials",authentication.getCredentials()
        );
    }
}
