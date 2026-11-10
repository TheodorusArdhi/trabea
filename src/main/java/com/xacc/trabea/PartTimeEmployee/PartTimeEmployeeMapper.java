package com.xacc.trabea.PartTimeEmployee;

import com.xacc.trabea.PartTimeEmployee.dto.PartTimeEmployeeCreateRequestDto;
import com.xacc.trabea.PartTimeEmployee.dto.PartTimeEmployeeResponseDto;
import com.xacc.trabea.PartTimeEmployee.dto.PartTimeEmployeeUpdateRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PartTimeEmployeeMapper {
    @Mapping(target = "fullName", source = ".", qualifiedByName = "mapFullName")
    @Mapping(target = "workEmail", source = "user.workEmail")
    @Mapping(target = "personalPhoneNumber", source = "personalPhoneNumber")
    @Mapping(target = "workSince", source = "joinDate")
    PartTimeEmployeeResponseDto toDto(PartTimeEmployee partTimeEmployee);

    List<PartTimeEmployeeResponseDto> toDtoList(List<PartTimeEmployee> partTimeEmployees);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "joinDate", ignore = true)
    @Mapping(target = "resignDate", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "workSchedules", ignore = true)
    PartTimeEmployee toEntity(PartTimeEmployeeCreateRequestDto requestDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "joinDate", ignore = true)
    @Mapping(target = "resignDate", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "workSchedules", ignore = true)
    void updateEntityFromDto(PartTimeEmployeeUpdateRequestDto dto, @MappingTarget PartTimeEmployee entity);

    @Named("mapFullName")
    default String mapFullName(PartTimeEmployee entity) {
        if (entity == null) {
            return null;
        }
        return entity.getFirstName() + " " + entity.getLastName();
    }
}
