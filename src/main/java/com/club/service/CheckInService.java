package com.club.service;

import com.club.dao.CheckInDao;
import com.club.dao.RegistrationDao;
import com.club.exception.BizException;
import com.club.model.CheckIn;
import com.club.model.Registration;

import java.util.List;

/**
 * 签到业务层：签到规则校验。
 */
public class CheckInService {

    private final CheckInDao checkInDao = new CheckInDao();
    private final RegistrationDao registrationDao = new RegistrationDao();

    public List<CheckIn> list() {
        return checkInDao.list();
    }

    /**
     * 现场签到。业务规则：
     * 1. 报名记录必须存在且属于该活动；
     * 2. 报名必须已通过审核（approved）才能签到；
     * 3. 同一学生对同一活动不可重复签到。
     */
    public int checkin(CheckIn c) {
        if (c.getStudentId() == null || c.getStudentId().trim().isEmpty()) {
            throw new BizException("学号不能为空");
        }
        Registration reg = registrationDao.findById(c.getRegistrationId());
        if (reg == null || reg.getActivityId() != c.getActivityId()) {
            throw new BizException("未找到对应的报名记录");
        }
        if (!"approved".equals(reg.getStatus())) {
            throw new BizException("报名尚未通过审核，不能签到");
        }
        if (checkInDao.exists(c.getActivityId(), c.getStudentId().trim())) {
            throw new BizException("该学生已签到，请勿重复签到");
        }
        c.setStudentId(c.getStudentId().trim());
        return checkInDao.insert(c);
    }
}
