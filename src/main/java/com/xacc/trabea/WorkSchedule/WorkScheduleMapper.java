package com.xacc.trabea.WorkSchedule;

import com.xacc.trabea.WorkSchedule.dto.WorkScheduleResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface WorkScheduleMapper {

    @Mapping(target = "partTimeEmployeeId", source = "partTimeEmployee.id")
    @Mapping(target = "partTimeEmployeeName", source = "partTimeEmployee", qualifiedByName = "mapEmployeeFullName")
    @Mapping(target = "workShiftId", source = "workShift.id")
    @Mapping(target = "workShiftTimeRange", source = "workShift", qualifiedByName = "mapShiftTimeRange")
    WorkScheduleResponseDto toDto(WorkSchedule workSchedule);

    @Named("mapEmployeeFullName")
    default String mapEmployeeFullName(com.xacc.trabea.PartTimeEmployee.PartTimeEmployee employee) {
        if (employee == null) {
            return null;
        }
        return employee.getFirstName() + " " + employee.getLastName();
    }

    @Named("mapShiftTimeRange")
    default String mapShiftTimeRange(com.xacc.trabea.WorkShift.WorkShift shift) {
        if (shift == null) {
            return null;
        }
        return shift.getStartTime() + " - " + shift.getEndTime();
    }
}