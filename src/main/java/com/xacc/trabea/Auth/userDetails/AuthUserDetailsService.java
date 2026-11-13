package com.xacc.trabea.Auth.userDetails;

import com.xacc.trabea.User.User;
import com.xacc.trabea.User.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Memuat UserDetails default untuk username: {}", username);

        User user = userRepository.findById(username.toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Work email tidak ditemukan: " + username));

        // amankan default role pertama atau passing activeRole via overloaded method
//        String defaultRole = user.getUserRoles().isEmpty() ? "USER"
//                : user.getUserRoles().iterator().next().getRole().getName();

        String defaultRole = user.getRoles().isEmpty() ? "USER"
                : user.getRoles().iterator().next().getName();

        return new AuthUserDetails(user, defaultRole);
    }

    // Overloaded method untuk memasukkan activeRole spesifik dari JWT Filter
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsernameAndRole(String username, String activeRole) throws UsernameNotFoundException {
        log.debug("Memuat UserDetails untuk username: {} dengan activeRole: {}", username, activeRole);

        User user = userRepository.findById(username.toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Work email tidak ditemukan: " + username));

        return new AuthUserDetails(user, activeRole);
    }
}
