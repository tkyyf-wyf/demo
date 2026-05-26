package cn.iocoder.yudao.module.demo.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

public interface ErrorCodeConstants {
    ErrorCode GROUP_NOT_EXISTS = new ErrorCode(1_009, "用户组不存在");
    ErrorCode STUDENT_NOT_EXISTS = new ErrorCode(1_010, "学生不存在");
    ErrorCode CATEGORY_NOT_EXISTS = new ErrorCode(1_011, "分类不存在");
    ErrorCode SMBMS_ROLE_NOT_EXISTS = new ErrorCode(1_012, "供应商角色不存在");
    ErrorCode PACKAGE_NOT_EXISTS = new ErrorCode(1_013, "通信-套餐信息不存在");
}
