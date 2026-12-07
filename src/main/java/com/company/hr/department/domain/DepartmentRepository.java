package com.company.hr.department.domain;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository {
    void save(Department department);
    Optional<Department> findById(DepartmentId id);
    boolean existsByName(String name);
    /** Resolve departamento pelo nome (único no schema); usado para criar colaborador por nome (REQ-16). */
    Optional<Department> findByName(String name);
    /** Busca em lote (sem N+1); usado para exibir o nome do departamento em listas de colaboradores (REQ-17). */
    List<Department> findByIds(List<DepartmentId> ids);
}
