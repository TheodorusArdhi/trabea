package com.xacc.trabea.Role;

import com.xacc.trabea.Role.dto.RoleResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;

    @Cacheable(value = "rolesCache")
    @Transactional(readOnly = true)
    public List<RoleResponseDto> getAllRoles() {
        log.info("[CACHE MISS - rolesCache] Mengambil daftar role dari database PostgreSQL...");
        return roleRepository.findAllByOrderByIdAsc().stream()
                .map(role -> new RoleResponseDto(role.getId(), role.getName()))
                .toList();
    }
}