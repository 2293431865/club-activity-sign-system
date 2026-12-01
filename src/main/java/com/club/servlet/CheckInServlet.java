package com.club.servlet;

import com.club.exception.BizException;
import com.club.model.CheckIn;
import com.club.service.CheckInService;
import org.json.JSONObject;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 签到控制器：现场签到登记，签到规则见 CheckInService。
 */
@WebServlet("/api/checkin")
public class CheckInServlet extends HttpServlet {

    private final CheckInService checkInService = new CheckInService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JSONObject body = ServletUtil.readBody(req);
        int registrationId = body.optInt("registrationId", -1);
        int activityId = body.optInt("activityId", -1);
        String studentName = body.optString("studentName", "");
        String studentId = body.optString("studentId", "");

        if (registrationId <= 0 || activityId <= 0 || studentId.trim().isEmpty()) {
            ServletUtil.write(resp, ServletUtil.err("参数错误"));
            return;
        }
        try {
            CheckIn c = new CheckIn();
            c.setRegistrationId(registrationId);
            c.setActivityId(activityId);
            c.setStudentName(studentName);
            c.setStudentId(studentId);
            int id = checkInService.checkin(c);
            JSONObject result = ServletUtil.ok();
            result.put("id", id);
            ServletUtil.write(resp, result);
        } catch (BizException e) {
            ServletUtil.write(resp, ServletUtil.err(e.getMessage()));
        }
    }
}
