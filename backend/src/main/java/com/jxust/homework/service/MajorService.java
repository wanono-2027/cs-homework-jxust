package com.jxust.homework.service;

import com.jxust.homework.common.BizException;
import com.jxust.homework.dto.Dtos.MajorForm;
import com.jxust.homework.dto.Dtos.MajorView;
import com.jxust.homework.entity.Major;
import com.jxust.homework.repository.ClazzRepository;
import com.jxust.homework.repository.MajorRepository;
import com.jxust.homework.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MajorService {

    private final MajorRepository majorRepository;
    private final ClazzRepository clazzRepository;
    private final UserRepository userRepository;

    public MajorService(MajorRepository majorRepository, ClazzRepository clazzRepository,
                        UserRepository userRepository) {
        this.majorRepository = majorRepository;
        this.clazzRepository = clazzRepository;
        this.userRepository = userRepository;
    }

    public List<MajorView> list() {
        return majorRepository.findAllByOrderByCodeAsc().stream().map(this::toView).toList();
    }

    private MajorView toView(Major major) {
        long clazzCount = clazzRepository.countByMajorId(major.getId());
        long studentCount = clazzRepository.findByMajorIdOrderByCodeAsc(major.getId()).stream()
                .mapToLong(clazz -> userRepository.countByClazzId(clazz.getId()))
                .sum();
        return new MajorView(major.getId(), major.getCode(), major.getName(), major.getCollege(),
                major.getDescription(), clazzCount, studentCount, major.getCreateTime());
    }

    @Transactional
    public MajorView create(MajorForm form) {
        if (majorRepository.existsByCode(form.code().trim())) {
            throw new BizException("专业代码已存在");
        }
        if (majorRepository.existsByName(form.name().trim())) {
            throw new BizException("专业名称已存在");
        }
        Major major = new Major();
        major.setCode(form.code().trim());
        major.setName(form.name().trim());
        major.setCollege(form.college().trim());
        major.setDescription(form.description());
        return toView(majorRepository.save(major));
    }

    @Transactional
    public MajorView update(Long id, MajorForm form) {
        Major major = majorRepository.findById(id).orElseThrow(() -> new BizException("专业不存在"));
        if (!major.getCode().equals(form.code().trim()) && majorRepository.existsByCode(form.code().trim())) {
            throw new BizException("专业代码已存在");
        }
        major.setCode(form.code().trim());
        major.setName(form.name().trim());
        major.setCollege(form.college().trim());
        major.setDescription(form.description());
        return toView(majorRepository.save(major));
    }

    @Transactional
    public void delete(Long id) {
        if (clazzRepository.countByMajorId(id) > 0) {
            throw new BizException("该专业下仍有班级，请先删除或调整班级");
        }
        majorRepository.deleteById(id);
    }
}
