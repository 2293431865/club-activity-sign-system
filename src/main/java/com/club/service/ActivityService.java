package com.club.service;

import com.club.dao.ActivityDao;
import com.club.dao.CheckInDao;
import com.club.dao.RegistrationDao;
import com.club.exception.BizException;
import com.club.model.Activity;
import com.club.util.TimeUtil;

import java.util.List;

/**
 * 活动业务层：活动的增删改查与业务规则校验。
 */
public class ActivityService {

    private final ActivityDao activityDao = new ActivityDao();
    private final RegistrationDao registrationDao = new RegistrationDao();
    private final CheckInDao checkInDao = new CheckInDao();

    public List<Activity> list() {
        return activityDao.list();
    }

    public Activity findById(int id) {
        return activityDao.findById(id);
    }

    /** 新建活动：校验名称与时间逻辑 */
    public int create(Activity a) {
        validate(a);
        if (a.getCapacity() < 0) {
            throw new BizException("人数上限不能为负数");
        }
        return activityDao.insert(a);
    }

    /** 更新活动：校验存在、名称与时间逻辑 */
    public void update(Activity a) {
        Activity exist = activityDao.findById(a.getId());
        if (exist == null) {
            throw new BizException("活动不存在");
        }
        validate(a);
        activityDao.update(a);
    }

    /** 删除活动：级联删除其报名与签到记录（外键约束） */
    public void delete(int id) {
        if (activityDao.findById(id) == null) {
            throw new BizException("活动不存在");
        }
        checkInDao.deleteByActivity(id);
        registrationDao.deleteByActivity(id);
        activityDao.delete(id);
    }

    private void validate(Activity a) {
        if (a.getName() == null || a.getName().trim().isEmpty()) {
            throw new BizException("活动名称不能为空");
        }
        TimeUtil.validateActivityTime(a.getStartTime(), a.getEndTime(), a.getRegistrationDeadline());
    }
}
