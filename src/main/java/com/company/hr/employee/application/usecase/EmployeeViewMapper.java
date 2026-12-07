package com.company.hr.employee.application.usecase;

import java.util.List;
import java.util.stream.Collectors;

import com.company.hr.department.domain.Department;
import com.company.hr.department.domain.DepartmentId;
import com.company.hr.department.domain.DepartmentRepository;
import com.company.hr.employee.application.query.EmployeeView;
import com.company.hr.employee.domain.Employee;
import com.company.hr.position.domain.Position;
import com.company.hr.position.domain.PositionId;
import com.company.hr.position.domain.PositionRepository;

/**
 * Enriquece colaboradores com nome do departamento e título+nível do cargo para as consultas de
 * listagem/busca (REQ-17). Busca em lote (sem N+1): uma consulta para os departamentos distintos
 * da página/lista e outra para os cargos distintos, não uma por colaborador.
 */
final class EmployeeViewMapper {

    private EmployeeViewMapper() {
    }

    static List<EmployeeView> toViews(List<Employee> employees, DepartmentRepository departments,
                                       PositionRepository positions) {
        var departmentIds = employees.stream().map(Employee::departmentId).distinct().map(DepartmentId::new).toList();
        var departmentNames = departments.findByIds(departmentIds).stream()
                .collect(Collectors.toMap(d -> d.id().value(), Department::name));

        var positionIds = employees.stream().map(Employee::positionId).distinct().map(PositionId::new).toList();
        var positionsById = positions.findByIds(positionIds).stream()
                .collect(Collectors.toMap(p -> p.id().value(), p -> p));

        return employees.stream().map(e -> toView(e, departmentNames, positionsById)).toList();
    }

    private static EmployeeView toView(Employee e, java.util.Map<java.util.UUID, String> departmentNames,
                                        java.util.Map<java.util.UUID, Position> positionsById) {
        var position = positionsById.get(e.positionId());
        return new EmployeeView(e.id().value(), e.name(), e.email().value(),
                e.departmentId(), departmentNames.get(e.departmentId()),
                e.positionId(), position == null ? null : position.title(),
                position == null ? null : position.level().name(),
                e.status(), e.createdAt());
    }
}
