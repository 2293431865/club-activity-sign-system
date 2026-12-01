package com.club.servlet;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;

public class ServletUtil {

    /** 读取请求体中的 JSON */
    public static JSONObject readBody(HttpServletRequest req) {
        JSONObject obj = new JSONObject();
        try (BufferedReader reader = req.getReader()) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            if (sb.length() > 0) {
                obj = new JSONObject(sb.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public static void write(HttpServletResponse resp, JSONObject obj) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(obj.toString());
    }

    public static void write(HttpServletResponse resp, String json) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(json);
    }

    /** 统一成功响应 */
    public static JSONObject ok() {
        JSONObject o = new JSONObject();
        o.put("ok", true);
        return o;
    }

    /** 统一失败响应 */
    public static JSONObject err(String msg) {
        JSONObject o = new JSONObject();
        o.put("ok", false);
        o.put("msg", msg);
        return o;
    }
}
