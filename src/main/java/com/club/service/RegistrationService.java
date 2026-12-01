package com.club.service;

import com.club.dao.ActivityDao;
import com.club.dao.CheckInDao;
import com.club.dao.RegistrationDao;
import com.club.exception.BizException;
import com.club.model.Activity;
import com.club.model.Registration;
import com.club.util.TimeUtil;

import java.util.Date;
import java.util.List;

/**
 * 报名业务层：报名、取消、审核及业务规则校验。
 */
public class RegistrationService {

    private final RegistrationDao registrationDao = new RegistrationDao();
    private final ActivityDao activityDao = new ActivityDao();
    private final CheckInDao checkInDao = new CheckInDao();

    public List<Registration> list() {
        return registrationDao.list();
    }

    /**
     * 报名登记。业务规则：
     * 1. 姓名、学号不能为空；
     * 2. 活动必须存在且处于发布（active）状态；
     * 3. 未超过报名截止时间；
     * 4. 名额未满；
     * 5. 同一学生对同一活动不可重复报名。
     * 新报名默认进入待审核（pending）状态。
     */
    public int enroll(Registration r) {
        if (r.getStudentName() == null || r.getStudentName().trim().isEmpty()) {
            throw new BizException("姓名不能为空");
        }
        if (r.getStudentId() == null || r.getStudentId().trim().isEmpty()) {
            throw new BizException("学号不能为空");
        }
        Activity activity = activityDao.findById(r.getActivityId());
        if (activity == null) {
            throw new BizException("活动不存在");
        }
        if (!"active".equals(activity.getStatus())) {
            throw new BizException("该活动已关闭或未发布，不能报名");
        }
        Date deadline = TimeUtil.parse(activity.getRegistrationDeadline());
        if (deadline != null && deadline.before(new Date())) {
            throw new BizException("报名已截止");
        }
        if (activity.getCapacity() > 0
                && registrationDao.countApproved(activity.getId()) >= activity.getCapacity()) {
            throw new BizException("活动名额已满");
        }
        if (registrationDao.existsActive(activity.getId(), r.getStudentId().trim())) {
            throw new BizException("您已报名该活动，请勿重复报名");
        }
        r.setStudentId(r.getStudentId().trim());
        r.setStatus("pending");
        return registrationDao.insert(r);
    }

    /** 取消报名：已签到的报名不允许取消 */
    public void cancel(int id) {
        Registration r = registrationDao.findById(id);
        if (r == null) {
            throw new BizException("报名记录不存在");
        }
        if (checkInDao.existsByRegistration(id)) {
            throw new BizException("已签到的报名不能取消");
        }
        registrationDao.cancel(id);
    }

    /** 审核报名：仅允许 approved / pending / cancelled 三种状态 */
    public void audit(int id, String status) {
        Registration r = registrationDao.findById(id);
        if (r == null) {
            throw new BizException("报名记录不存在");
        }
        if (!"approved".equals(status) && !"pending".equals(status) && !"cancelled".equals(status)) {
            throw new BizException("非法的审核状态");
        }
        registrationDao.updateStatus(id, status);
    }
}
