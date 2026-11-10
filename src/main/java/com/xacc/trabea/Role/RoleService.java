package com.xacc.trabea.Role;

import com.xacc.trabea.Role.dto.RoleResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;

    @Transactional(readOnly = true)
    public List<RoleResponseDto> getAllRoles() {
        return roleRepository.findAllByOrderByIdAsc().stream()
                .map(role -> new RoleResponseDto(role.getId(), role.getName()))
                .toList();
    }
}