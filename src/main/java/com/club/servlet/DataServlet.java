package com.club.servlet;

import com.club.model.Activity;
import com.club.model.CheckIn;
import com.club.model.Registration;
import com.club.service.ActivityService;
import com.club.service.CheckInService;
import com.club.service.RegistrationService;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/data")
public class DataServlet extends HttpServlet {

    private final ActivityService activityService = new ActivityService();
    private final RegistrationService registrationService = new RegistrationService();
    private final CheckInService checkInService = new CheckInService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Activity> activities = activityService.list();
        List<Registration> registrations = registrationService.list();
        List<CheckIn> checkIns = checkInService.list();

        JSONObject result = new JSONObject();
        result.put("ok", true);
        result.put("activities", toActivityArray(activities));
        result.put("registrations", toRegistrationArray(registrations));
        result.put("checkins", toCheckInArray(checkIns));
        ServletUtil.write(resp, result);
    }

    public static JSONArray toActivityArray(List<Activity> list) {
        JSONArray arr = new JSONArray();
        for (Activity a : list) {
            JSONObject o = new JSONObject();
            o.put("id", a.getId());
            o.put("name", a.getName() == null ? "" : a.getName());
            o.put("description", a.getDescription() == null ? "" : a.getDescription());
            o.put("location", a.getLocation() == null ? "" : a.getLocation());
            o.put("startTime", a.getStartTime() == null ? "" : a.getStartTime());
            o.put("endTime", a.getEndTime() == null ? "" : a.getEndTime());
            o.put("registrationDeadline", a.getRegistrationDeadline() == null ? "" : a.getRegistrationDeadline());
            o.put("capacity", a.getCapacity());
            o.put("status", a.getStatus() == null ? "active" : a.getStatus());
            o.put("organizer", a.getOrganizer() == null ? "" : a.getOrganizer());
            arr.put(o);
        }
        return arr;
    }

    public static JSONArray toRegistrationArray(List<Registration> list) {
        JSONArray arr = new JSONArray();
        for (Registration r : list) {
            JSONObject o = new JSONObject();
            o.put("id", r.getId());
            o.put("activityId", r.getActivityId());
            o.put("studentName", r.getStudentName() == null ? "" : r.getStudentName());
            o.put("studentId", r.getStudentId() == null ? "" : r.getStudentId());
            o.put("college", r.getCollege() == null ? "" : r.getCollege());
            o.put("phone", r.getPhone() == null ? "" : r.getPhone());
            o.put("status", r.getStatus() == null ? "pending" : r.getStatus());
            o.put("createdAt", r.getCreatedAt() == null ? "" : r.getCreatedAt());
            arr.put(o);
        }
        return arr;
    }

    public static JSONArray toCheckInArray(List<CheckIn> list) {
        JSONArray arr = new JSONArray();
        for (CheckIn c : list) {
            JSONObject o = new JSONObject();
            o.put("id", c.getId());
            o.put("activityId", c.getActivityId());
            o.put("registrationId", c.getRegistrationId());
            o.put("studentName", c.getStudentName() == null ? "" : c.getStudentName());
            o.put("studentId", c.getStudentId() == null ? "" : c.getStudentId());
            o.put("checkinTime", c.getCheckinTime() == null ? "" : c.getCheckinTime());
            arr.put(o);
        }
        return arr;
    }
}
