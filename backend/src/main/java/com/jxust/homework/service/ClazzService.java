package com.jxust.homework.service;

import com.jxust.homework.common.BizException;
import com.jxust.homework.dto.Dtos.ClazzForm;
import com.jxust.homework.dto.Dtos.ClazzView;
import com.jxust.homework.entity.Clazz;
import com.jxust.homework.entity.Major;
import com.jxust.homework.repository.ClazzRepository;
import com.jxust.homework.repository.CourseClazzRepository;
import com.jxust.homework.repository.MajorRepository;
import com.jxust.homework.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClazzService {

    private final ClazzRepository clazzRepository;
    private final MajorRepository majorRepository;
    private final UserRepository userRepository;
    private final CourseClazzRepository courseClazzRepository;

    public ClazzService(ClazzRepository clazzRepository, MajorRepository majorRepository,
                        UserRepository userRepository, CourseClazzRepository courseClazzRepository) {
        this.clazzRepository = clazzRepository;
        this.majorRepository = majorRepository;
        this.userRepository = userRepository;
        this.courseClazzRepository = courseClazzRepository;
    }

    public List<ClazzView> list(Long majorId) {
        List<Clazz> clazzes = majorId == null
                ? clazzRepository.findAllByOrderByGradeDescCodeAsc()
                : clazzRepository.findByMajorIdOrderByCodeAsc(majorId);
        return clazzes.stream().map(this::toView).toList();
    }

    @Transactional
    public ClazzView create(ClazzForm form) {
        if (clazzRepository.existsByCode(form.code().trim())) {
            throw new BizException("班级编号已存在");
        }
        Major major = majorRepository.findById(form.majorId())
                .orElseThrow(() -> new BizException("所属专业不存在"));
        Clazz clazz = new Clazz();
        clazz.setCode(form.code().trim());
        clazz.setName(form.name().trim());
        clazz.setMajorId(major.getId());
        clazz.setGrade(form.grade().trim());
        clazz.setCounselor(form.counselor());
        return toView(clazzRepository.save(clazz));
    }

    @Transactional
    public ClazzView update(Long id, ClazzForm form) {
        Clazz clazz = clazzRepository.findById(id).orElseThrow(() -> new BizException("班级不存在"));
        if (!clazz.getCode().equals(form.code().trim()) && clazzRepository.existsByCode(form.code().trim())) {
            throw new BizException("班级编号已存在");
        }
        majorRepository.findById(form.majorId()).orElseThrow(() -> new BizException("所属专业不存在"));
        clazz.setCode(form.code().trim());
        clazz.setName(form.name().trim());
        clazz.setMajorId(form.majorId());
        clazz.setGrade(form.grade().trim());
        clazz.setCounselor(form.counselor());
        return toView(clazzRepository.save(clazz));
    }

    @Transactional
    public void delete(Long id) {
        if (userRepository.countByClazzId(id) > 0) {
            throw new BizException("该班级下仍有学生，无法删除");
        }
        if (!courseClazzRepository.findByClazzId(id).isEmpty()) {
            throw new BizException("该班级已被课程引用，请先在课程中移除");
        }
        clazzRepository.deleteById(id);
    }

    private ClazzView toView(Clazz clazz) {
        String majorName = majorRepository.findById(clazz.getMajorId()).map(Major::getName).orElse("-");
        return new ClazzView(clazz.getId(), clazz.getCode(), clazz.getName(), clazz.getMajorId(), majorName,
                clazz.getGrade(), clazz.getCounselor(), userRepository.countByClazzId(clazz.getId()));
    }
}
