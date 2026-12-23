package clashfree.web;

import clashfree.AppData;
import clashfree.logic.LoginManager;
import clashfree.model.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class WebServer {
    private AppData data;
    private HttpServer server;
    private User loggedIn;
    private LoginManager manager;

    public WebServer(AppData data, int port) throws IOException {
        this.data = data;
        this.manager = new LoginManager(data.getUsers());
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::handle);
    }

    public void start() { server.start(); }
    public void stop() { server.stop(0); }

    private void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String html;
        if (path.equals("/login") && ex.getRequestMethod().equals("POST")) {
            Map<String, String> form = readForm(ex);
            try {
                loggedIn = manager.login(form.get("user"), form.get("pass"));
                html = page(home());
            } catch (Exception e) {
                html = page(loginForm(e.getMessage()));
            }
        } else if (path.equals("/logout")) {
            loggedIn = null;
            html = page(loginForm(""));
        } else if (loggedIn == null) {
            html = page(loginForm(""));
        } else if (path.equals("/records")) {
            html = page(records());
        } else {
            html = page(home());
        }
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        OutputStream os = ex.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private Map<String, String> readForm(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) map.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
        }
        return map;
    }

    private String page(String body) {
        return "<!DOCTYPE html><html><head><meta charset='utf-8'><title>ClashFree</title><style>"
                + "body{font-family:Arial,sans-serif;margin:24px;background:#f4f6f9}h1{color:#1b3a6b}"
                + "table{border-collapse:collapse;background:#fff}th,td{border:1px solid #ccc;padding:6px 10px;text-align:center;font-size:13px}"
                + "th{background:#1b3a6b;color:#fff}td.day{font-weight:bold;background:#e8edf5}"
                + "a{color:#1b3a6b}input{padding:6px;margin:4px}button{padding:6px 14px}.err{color:#b00}</style></head><body>" + body + "</body></html>";
    }

    private String loginForm(String error) {
        return "<h1>ClashFree Timetable</h1><form method='post' action='/login'>"
                + "Username <input name='user'><br>Password <input type='password' name='pass'><br><button>Login</button></form>"
                + "<p class='err'>" + error + "</p>";
    }

    private String home() {
        StringBuilder sb = new StringBuilder("<h1>Weekly Timetable</h1><p>Logged in as " + loggedIn.getUsername() + " (" + loggedIn.getRole() + ") &nbsp; "
                + "<a href='/records'>Records</a> &nbsp; <a href='/logout'>Logout</a></p>");
        for (Section s : data.getDepartment().getSections()) {
            sb.append("<h2>Section ").append(s.getName()).append("</h2><table><tr><th>Day</th>");
            for (String slot : TimeSlots.SLOTS) sb.append("<th>").append(slot).append("</th>");
            sb.append("</tr>");
            TimetableEntry[][] g = data.getDepartment().getTimetable().gridFor(s);
            for (int d = 0; d < TimeSlots.dayCount(); d++) {
                sb.append("<tr><td class='day'>").append(TimeSlots.DAYS[d]).append("</td>");
                for (int sl = 0; sl < TimeSlots.slotCount(); sl++) {
                    TimetableEntry e = g[d][sl];
                    sb.append("<td>").append(e == null ? "" : e.getCourse().getCode() + "<br>" + e.getRoom().getName() + "<br>" + e.getTeacher().getName()).append("</td>");
                }
                sb.append("</tr>");
            }
            sb.append("</table>");
        }
        return sb.toString();
    }

    private String records() {
        Department d = data.getDepartment();
        StringBuilder sb = new StringBuilder("<h1>Records</h1><p><a href='/'>Timetable</a> &nbsp; <a href='/logout'>Logout</a></p>");
        sb.append("<h2>Teachers</h2><table><tr><th>ID</th><th>Name</th><th>Max / day</th></tr>");
        for (Teacher t : d.getTeachers()) sb.append("<tr><td>").append(t.getId()).append("</td><td>").append(t.getName()).append("</td><td>").append(t.getMaxClassesPerDay()).append("</td></tr>");
        sb.append("</table><h2>Courses</h2><table><tr><th>Code</th><th>Title</th><th>Kind</th><th>Teacher</th><th>Section</th></tr>");
        for (Course c : d.getCourses()) sb.append("<tr><td>").append(c.getCode()).append("</td><td>").append(c.getTitle()).append("</td><td>").append(c.getKind()).append("</td><td>").append(c.getTeacher().getName()).append("</td><td>").append(c.getSection().getName()).append("</td></tr>");
        sb.append("</table><h2>Rooms</h2><table><tr><th>Name</th><th>Type</th><th>Capacity</th></tr>");
        for (Room r : d.getRooms()) sb.append("<tr><td>").append(r.getName()).append("</td><td>").append(r.getType()).append("</td><td>").append(r.getCapacity()).append("</td></tr>");
        sb.append("</table><h2>Sections</h2><table><tr><th>Name</th><th>Students</th></tr>");
        for (Section s : d.getSections()) sb.append("<tr><td>").append(s.getName()).append("</td><td>").append(s.getStrength()).append("</td></tr>");
        return sb.append("</table>").toString();
    }
}
