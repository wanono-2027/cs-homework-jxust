package com.jxust.homework.repository;

import com.jxust.homework.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    boolean existsByCode(String code);

    List<Course> findByTeacherIdOrderByIdDesc(Long teacherId);

    List<Course> findByIdInOrderByIdDesc(List<Long> ids);

    List<Course> findAllByOrderByIdDesc();

    @Query("""
            select c from Course c
            where (:keyword = '' or c.name like concat('%', :keyword, '%') or c.code like concat('%', :keyword, '%'))
              and (:semester = '' or c.semester = :semester)
              and (:teacherId is null or c.teacherId = :teacherId)
            order by c.id desc
            """)
    List<Course> search(@Param("keyword") String keyword,
                        @Param("semester") String semester,
                        @Param("teacherId") Long teacherId);
}
