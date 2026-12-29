package com.jxust.homework.repository;

import com.jxust.homework.entity.Clazz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClazzRepository extends JpaRepository<Clazz, Long> {

    boolean existsByCode(String code);

    long countByMajorId(Long majorId);

    List<Clazz> findByMajorIdOrderByCodeAsc(Long majorId);

    List<Clazz> findAllByOrderByGradeDescCodeAsc();
}
