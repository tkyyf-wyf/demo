package cn.iocoder.yudao.module.demo.service.student;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.demo.controller.admin.student.vo.*;
import cn.iocoder.yudao.module.demo.dal.dataobject.student.StudentDO;
import cn.iocoder.yudao.module.demo.dal.dataobject.student.StudentCourseDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.demo.dal.mysql.student.StudentMapper;
import cn.iocoder.yudao.module.demo.dal.mysql.student.StudentCourseMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserDeptId;
import static cn.iocoder.yudao.module.demo.enums.ErrorCodeConstants.*;

/**
 * 学生 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class StudentServiceImpl implements StudentService {

    @Resource
    private StudentMapper studentMapper;
    @Resource
    private StudentCourseMapper studentCourseMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createStudent(StudentSaveReqVO createReqVO) {
        // 插入
        StudentDO student = BeanUtils.toBean(createReqVO, StudentDO.class);
        // 填充数据权限字段：记录创建人的部门ID和用户ID，用于数据权限过滤
        student.setUserId(getLoginUserId());
        student.setDeptId(getLoginUserDeptId());
        studentMapper.insert(student);

        // 插入子表
        createStudentCourseList(student.getId(), createReqVO.getStudentCourses());
        // 返回
        return student.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStudent(StudentSaveReqVO updateReqVO) {
        // 校验存在
        validateStudentExists(updateReqVO.getId());
        // 更新
        StudentDO updateObj = BeanUtils.toBean(updateReqVO, StudentDO.class);
        studentMapper.updateById(updateObj);

        // 更新子表
        updateStudentCourseList(updateReqVO.getId(), updateReqVO.getStudentCourses());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStudent(Long id) {
        // 校验存在
        validateStudentExists(id);
        // 删除
        studentMapper.deleteById(id);

        // 删除子表
        deleteStudentCourseByStudentId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStudentListByIds(List<Long> ids) {
        // 删除
        studentMapper.deleteByIds(ids);

        // 删除子表
        deleteStudentCourseByStudentIds(ids);
    }

    private void validateStudentExists(Long id) {
        if (studentMapper.selectById(id) == null) {
            throw exception(STUDENT_NOT_EXISTS);
        }
    }

    @Override
    public StudentDO getStudent(Long id) {
        return studentMapper.selectById(id);
    }

    @Override
    public PageResult<StudentDO> getStudentPage(StudentPageReqVO pageReqVO) {
        return studentMapper.selectPage(pageReqVO);
    }

    // ==================== 子表（学生课程） ====================

    @Override
    public List<StudentCourseDO> getStudentCourseListByStudentId(Long studentId) {
        return studentCourseMapper.selectListByStudentId(studentId);
    }

    private void createStudentCourseList(Long studentId, List<StudentCourseDO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        list.forEach(o -> o.setStudentId(studentId).clean());
        studentCourseMapper.insertBatch(list);
    }

    private void updateStudentCourseList(Long studentId, List<StudentCourseDO> list) {
        list.forEach(o -> o.setStudentId(studentId).clean());
        List<StudentCourseDO> oldList = studentCourseMapper.selectListByStudentId(studentId);
        List<List<StudentCourseDO>> diffList = diffList(oldList, list, (oldVal, newVal) -> {
            boolean same = ObjectUtil.equal(oldVal.getId(), newVal.getId());
            if (same) {
                newVal.setId(oldVal.getId()).clean(); // 解决更新情况下：updateTime 不更新
            }
            return same;
        });

        // 第二步，批量添加、修改、删除
        if (CollUtil.isNotEmpty(diffList.get(0))) {
            studentCourseMapper.insertBatch(diffList.get(0));
        }
        if (CollUtil.isNotEmpty(diffList.get(1))) {
            studentCourseMapper.updateBatch(diffList.get(1));
        }
        if (CollUtil.isNotEmpty(diffList.get(2))) {
            studentCourseMapper.deleteByIds(convertList(diffList.get(2), StudentCourseDO::getId));
        }
    }

    private void deleteStudentCourseByStudentId(Long studentId) {
        studentCourseMapper.deleteByStudentId(studentId);
    }

    private void deleteStudentCourseByStudentIds(List<Long> studentIds) {
        studentCourseMapper.deleteByStudentIds(studentIds);
    }

}
