package com.xacc.trabea.Auth;

import com.xacc.trabea.Auth.dto.AuthTokenRequest;
import com.xacc.trabea.Auth.dto.AuthTokenResponse;
import com.xacc.trabea.Auth.jwt.JwtService;
import com.xacc.trabea.Auth.userDetails.AuthUserDetailsService;
import com.xacc.trabea.Role.Role;
import com.xacc.trabea.Role.RoleRepository;
import com.xacc.trabea.User.User;
import com.xacc.trabea.User.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public AuthTokenResponse createToken(AuthTokenRequest dto) {
        String email = dto.workEmail().toLowerCase();
        log.debug("Memproses permintaan login untuk email: {} dengan roleId: {}", email, dto.roleId());

        // 1. Cari User berdasarkan workEmail
        User user = userRepository.findById(dto.workEmail().toLowerCase())
                .orElseThrow(() -> {
                    log.warn("Login gagal: Work email '{}' tidak ditemukan", email);
                    return new UsernameNotFoundException("Work email tidak ditemukan");
                });
//        AuthUserDetails userDetails = (AuthUserDetails) authUserDetailsService
//                .loadUserByUsernameAndRole(dto.workEmail(), dto.roleName());

        // 2. Verifikasi Password
        if (!passwordEncoder.matches(dto.password(), user.getPassword())) {
            log.warn("Login gagal: Password salah untuk email '{}'", email);
            throw new BadCredentialsException("Work email atau Password tidak sesuai");
        }

        // 3. Validasi apakah User memiliki Role yang dipilih dari dropdown
//        boolean hasRole = user.getUserRoles().stream()
//                .anyMatch(userRole -> userRole.getRole().getName().equalsIgnoreCase(dto.roleName()));
//        boolean hasRole = user.getRoles().stream()
//                .anyMatch(role -> role.getName().equalsIgnoreCase(dto.roleName().toUpperCase()));

        boolean hasRole = user.getRoles().stream()
                .anyMatch(role -> role.getId().equals(dto.roleId()));

//        String roleName = roleRepository.findById(dto.roleId()).toString();

        String roleName = null;
        for (Role role : user.getRoles()) {
            if(role.getId().equals(dto.roleId())){
                roleName = role.getName();
            }
        }

        if (!hasRole) {
            log.warn("Login gagal: User '{}' tidak memiliki akses ke roleId {}", email, dto.roleId());
            throw new BadCredentialsException("Pengguna terdaftar tetapi tidak memiliki hak akses untuk role '" + roleName + "'");
        }

        // 4. Generasi Token JWT khusus untuk activeRole yang dipilih
//        String token = jwtService.generateToken(user, dto.roleName());
        String token = jwtService.generateToken(user, roleName);
        log.info("Login berhasil: Token JWT diterbitkan untuk '{}' sebagai '{}'", email, roleName);

        // 5. Kembalikan Response DTO
        return new AuthTokenResponse(
                user.getWorkEmail(),
                roleName,
                token
        );
    }
}
