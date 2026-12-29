package com.jxust.homework.repository;

import com.jxust.homework.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    List<Announcement> findAllByOrderByTopDescCreateTimeDesc();

    List<Announcement> findByCourseIdInOrderByTopDescCreateTimeDesc(List<Long> courseIds);

    List<Announcement> findByPublisherIdOrderByCreateTimeDesc(Long publisherId);
}
