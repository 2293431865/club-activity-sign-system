package com.club.servlet;

import com.club.model.User;
import org.json.JSONObject;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录校验过滤器：除登录/注销接口外，所有 /api/** 接口必须已登录。
 * 未登录访问受保护接口返回 401 与 JSON 提示。
 * 拦截路径与过滤器顺序在 web.xml 中声明（编码过滤器先于本过滤器）。
 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();

        // 登录、注销接口放行
        if ("/api/login".equals(path) || "/api/logout".equals(path)) {
            chain.doFilter(request, response);
            return;
        }

        // 其余 /api/** 接口校验会话
        if (path.startsWith("/api/")) {
            HttpSession session = req.getSession(false);
            User user = session == null ? null : (User) session.getAttribute("currentUser");
            if (user == null) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.setContentType("application/json;charset=UTF-8");
                JSONObject o = new JSONObject();
                o.put("ok", false);
                o.put("msg", "未登录或会话已过期，请重新登录");
                resp.getWriter().write(o.toString());
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
