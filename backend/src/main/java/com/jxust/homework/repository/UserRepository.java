package com.jxust.homework.repository;

import com.jxust.homework.entity.Role;
import com.jxust.homework.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    long countByRole(Role role);

    long countByClazzId(Long clazzId);

    List<User> findByClazzIdAndRole(Long clazzId, Role role);

    List<User> findByClazzIdInAndRole(List<Long> clazzIds, Role role);

    List<User> findByRole(Role role);

    @Query("""
            select u from User u
            where (:role is null or u.role = :role)
              and (:clazzId is null or u.clazzId = :clazzId)
              and (:keyword = '' or u.username like concat('%', :keyword, '%')
                   or u.realName like concat('%', :keyword, '%')
                   or u.userNo like concat('%', :keyword, '%'))
            order by u.id desc
            """)
    Page<User> search(@Param("role") Role role,
                      @Param("clazzId") Long clazzId,
                      @Param("keyword") String keyword,
                      Pageable pageable);
}
