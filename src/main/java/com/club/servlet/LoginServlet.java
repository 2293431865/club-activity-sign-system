package com.club.servlet;

import com.club.exception.BizException;
import com.club.model.User;
import com.club.service.UserService;
import org.json.JSONObject;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录 Servlet：校验账号密码，成功后将用户信息写入 HttpSession。
 */
@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JSONObject body = ServletUtil.readBody(req);
        String account = body.optString("account", "");
        String password = body.optString("password", "");

        try {
            User user = userService.login(account, password);
            // 写入会话，供后续受保护接口与过滤器校验登录状态
            HttpSession session = req.getSession(true);
            session.setAttribute("currentUser", user);

            JSONObject result = new JSONObject();
            result.put("ok", true);
            result.put("account", user.getAccount());
            result.put("name", user.getName());
            result.put("role", user.getRole());
            if ("student".equals(user.getRole())) {
                JSONObject me = new JSONObject();
                me.put("name", user.getName());
                me.put("studentId", user.getStudentId() == null ? "" : user.getStudentId());
                me.put("college", user.getCollege() == null ? "" : user.getCollege());
                me.put("phone", user.getPhone() == null ? "" : user.getPhone());
                result.put("me", me);
            }
            ServletUtil.write(resp, result);
        } catch (BizException e) {
            ServletUtil.write(resp, ServletUtil.err(e.getMessage()));
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 会话状态查询：供前端刷新页面后判断是否仍处于登录状态
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        JSONObject result = new JSONObject();
        if (user == null) {
            result.put("ok", false);
            result.put("msg", "未登录");
        } else {
            result.put("ok", true);
            result.put("account", user.getAccount());
            result.put("name", user.getName());
            result.put("role", user.getRole());
        }
        ServletUtil.write(resp, result);
    }
}
