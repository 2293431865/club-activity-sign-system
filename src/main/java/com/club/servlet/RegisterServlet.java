package com.club.servlet;

import com.club.exception.BizException;
import com.club.model.Registration;
import com.club.model.User;
import com.club.service.RegistrationService;
import org.json.JSONObject;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 报名控制器：报名登记、取消报名、报名审核。业务规则见 RegistrationService。
 */
@WebServlet("/api/register")
public class RegisterServlet extends HttpServlet {

    private final RegistrationService registrationService = new RegistrationService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JSONObject body = ServletUtil.readBody(req);
        String action = body.optString("action", "");

        try {
            if ("enroll".equals(action)) {
                int activityId = body.optInt("activityId", -1);
                if (activityId <= 0) {
                    ServletUtil.write(resp, ServletUtil.err("参数错误"));
                    return;
                }
                Registration r = new Registration();
                r.setActivityId(activityId);
                r.setStudentName(body.optString("studentName", ""));
                r.setStudentId(body.optString("studentId", ""));
                r.setCollege(body.optString("college", ""));
                r.setPhone(body.optString("phone", ""));
                int id = registrationService.enroll(r);
                JSONObject result = ServletUtil.ok();
                result.put("id", id);
                ServletUtil.write(resp, result);
                return;
            }

            if ("cancel".equals(action)) {
                int id = body.optInt("id", -1);
                if (id <= 0) {
                    ServletUtil.write(resp, ServletUtil.err("参数错误"));
                    return;
                }
                registrationService.cancel(id);
                ServletUtil.write(resp, ServletUtil.ok());
                return;
            }

            if ("audit".equals(action)) {
                // 审核仅限管理员
                HttpSession session = req.getSession(false);
                User user = session == null ? null : (User) session.getAttribute("currentUser");
                if (user == null || !"admin".equals(user.getRole())) {
                    ServletUtil.write(resp, ServletUtil.err("仅管理员可审核报名"));
                    return;
                }
                int id = body.optInt("id", -1);
                String status = body.optString("status", "");
                if (id <= 0 || status.isEmpty()) {
                    ServletUtil.write(resp, ServletUtil.err("参数错误"));
                    return;
                }
                registrationService.audit(id, status);
                ServletUtil.write(resp, ServletUtil.ok());
                return;
            }

            ServletUtil.write(resp, ServletUtil.err("未知操作: " + action));
        } catch (BizException e) {
            ServletUtil.write(resp, ServletUtil.err(e.getMessage()));
        }
    }
}
