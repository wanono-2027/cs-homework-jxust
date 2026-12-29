package com.jxust.homework.repository;

import com.jxust.homework.entity.Major;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MajorRepository extends JpaRepository<Major, Long> {

    boolean existsByCode(String code);

    boolean existsByName(String name);

    List<Major> findAllByOrderByCodeAsc();
}
