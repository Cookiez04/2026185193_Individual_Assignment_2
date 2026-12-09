package csc584.profile;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(urlPatterns = {"/login", "/profile", "/profiles", "/profiles/new", "/profiles/edit",
        "/profiles/delete", "/about", "/logout"},
        loadOnStartup = 1)
public class ProfileServlet extends HttpServlet {
    private static final String USER_ATTRIBUTE = "signedInUser";
    private static final String ACTION_TOKEN = "actionToken";
    private static final String NEW_PROFILE = "/profiles/new";
    private static final String EDIT_PROFILE = "/profiles/edit";
    private static final String DELETE_PROFILE = "/profiles/delete";
    private ProfileDao profiles;

    @Override
    public void init() throws ServletException {
        try {
            profiles = new ProfileDao();
        } catch (IOException | SQLException e) {
            throw new ServletException("Could not initialize student_profiles.", e);
        }
    }

    @Override
    public void destroy() {
        if (profiles != null) {
            try {
                profiles.shutdown();
            } catch (SQLException e) {
                log("Could not close student_profiles.", e);
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String path = request.getServletPath();
        if ("/login".equals(path)) {
            if (signedIn(session)) {
                redirect(request, response, NEW_PROFILE);
            } else {
                showLogin(request, response);
            }
            return;
        }
        if ("/logout".equals(path)) {
            response.setHeader("Allow", "POST");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        if (!signedIn(session)) {
            redirect(request, response, "/login");
            return;
        }
        request.setCharacterEncoding("UTF-8");
        request.setAttribute(ACTION_TOKEN, session.getAttribute(ACTION_TOKEN));
        try {
            switch (path) {
                case NEW_PROFILE:
                    show(request, response, "profileForm.jsp");
                    break;
                case "/profiles":
                    listProfiles(request, response);
                    break;
                case "/profile":
                    showProfile(request, response, "profile.jsp");
                    break;
                case EDIT_PROFILE:
                    showProfile(request, response, "profileForm.jsp");
                    break;
                case DELETE_PROFILE:
                    showProfile(request, response, "deleteProfile.jsp");
                    break;
                case "/about":
                    show(request, response, "personal.jsp");
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (SQLException e) {
            throw new ServletException("Could not retrieve profiles.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = request.getServletPath();
        if ("/login".equals(path)) {
            login(request, response);
            return;
        }
        if (!NEW_PROFILE.equals(path) && !EDIT_PROFILE.equals(path)
                && !DELETE_PROFILE.equals(path) && !"/logout".equals(path)) {
            response.setHeader("Allow", "GET, HEAD");
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        HttpSession session = request.getSession(false);
        if (!signedIn(session)) {
            redirect(request, response, "/login");
            return;
        }
        String token = request.getParameter("token");
        if (token == null || !token.equals(session.getAttribute(ACTION_TOKEN))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if ("/logout".equals(path)) {
            session.invalidate();
            redirect(request, response, "/login");
            return;
        }
        request.setAttribute(ACTION_TOKEN, token);
        if (NEW_PROFILE.equals(path)) {
            saveProfile(request, response, null);
            return;
        }
        String studentId = studentId(request, "id");
        if (!validStudentId(studentId)) {
            missingProfile(response);
            return;
        }
        if (EDIT_PROFILE.equals(path)) {
            saveProfile(request, response, studentId);
        } else {
            deleteProfile(request, response, studentId);
        }
    }

    private void listProfiles(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        String query = value(request, "q");
        String programme = value(request, "programme");
        String hobby = value(request, "hobby");
        if (query.length() > 100 || programme.length() > 100 || hobby.length() > 100) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Search and filters must be 100 characters or fewer.");
            return;
        }
        request.setAttribute("query", query);
        request.setAttribute("programme", programme);
        request.setAttribute("hobby", hobby);
        request.setAttribute("profiles", profiles.list(query, programme, hobby));
        show(request, response, "viewProfiles.jsp");
    }

    private void showProfile(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException, SQLException {
        String id = studentId(request, "id");
        ProfileBean profile = validStudentId(id) ? profiles.find(id) : null;
        if (profile == null) {
            missingProfile(response);
            return;
        }
        request.setAttribute("profile", profile);
        if (EDIT_PROFILE.equals(request.getServletPath())) {
            request.setAttribute("originalId", profile.getStudentId());
            request.setAttribute("form", profile);
            request.setAttribute("formAge", profile.getAge());
        }
        show(request, response, view);
    }

    private void saveProfile(HttpServletRequest request, HttpServletResponse response, String originalId)
            throws ServletException, IOException {
        ProfileBean profile = new ProfileBean();
        profile.setStudentId(studentId(request, "studentId"));
        profile.setFullName(value(request, "fullName"));
        profile.setProgramme(value(request, "programme"));
        profile.setHobby(value(request, "hobby"));
        profile.setInterest(value(request, "interest"));
        String age = value(request, "age");
        if (age.matches("[0-9]{1,3}")) {
            profile.setAge(Integer.parseInt(age));
        }
        request.setAttribute("form", profile);
        request.setAttribute("formAge", age);
        request.setAttribute("originalId", originalId);

        if (!validStudentId(profile.getStudentId()) || profile.getAge() < 1
                || profile.getAge() > 120 || !validText(profile.getFullName())
                || !validText(profile.getProgramme()) || !validText(profile.getHobby())
                || !validText(profile.getInterest())) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", "Enter all fields using the limits shown below.");
            show(request, response, "profileForm.jsp");
            return;
        }
        try {
            if (originalId == null) {
                profiles.insert(profile);
            } else if (!profiles.update(originalId, profile)) {
                missingProfile(response);
                return;
            }
            seeOther(request, response, "/profile?id=" + profile.getStudentId());
        } catch (SQLException e) {
            if (!"23505".equals(e.getSQLState())) {
                throw new ServletException("Could not save the profile.", e);
            }
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            request.setAttribute("error", "A profile already exists for that student ID.");
            show(request, response, "profileForm.jsp");
        }
    }

    private void deleteProfile(HttpServletRequest request, HttpServletResponse response, String studentId)
            throws ServletException, IOException {
        try {
            if (!profiles.delete(studentId)) {
                missingProfile(response);
                return;
            }
            seeOther(request, response, "/profiles");
        } catch (SQLException e) {
            throw new ServletException("Could not delete the profile.", e);
        }
    }

    private String studentId(HttpServletRequest request, String parameter) {
        return value(request, parameter).toUpperCase(Locale.ROOT);
    }

    private boolean validStudentId(String studentId) {
        return studentId.matches("[A-Z0-9-]{1,20}");
    }

    private String value(HttpServletRequest request, String name) {
        String input = request.getParameter(name);
        return input == null ? "" : input.trim();
    }

    private boolean validText(String value) {
        return !value.isEmpty() && value.length() <= 100;
    }

    private boolean signedIn(HttpSession session) {
        return session != null && session.getAttribute(USER_ATTRIBUTE) != null;
    }

    private void login(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Enter both a username and a password.");
            showLogin(request, response);
            return;
        }
        // Fixed credentials for the local coursework demo.
        if (!"student".equals(username.trim()) || !"csc584-demo".equals(password)) {
            request.setAttribute("error", "The username or password is incorrect.");
            showLogin(request, response);
            return;
        }
        HttpSession previousSession = request.getSession(false);
        if (previousSession != null) {
            previousSession.invalidate();
        }
        HttpSession session = request.getSession();
        session.setAttribute(USER_ATTRIBUTE, "student");
        session.setAttribute(ACTION_TOKEN, UUID.randomUUID().toString());
        redirect(request, response, NEW_PROFILE);
    }

    private void showLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        show(request, response, "login.jsp");
    }

    private void show(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        request.getRequestDispatcher("/WEB-INF/views/" + view).forward(request, response);
    }

    private void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    private void seeOther(HttpServletRequest request, HttpServletResponse response, String path) {
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", request.getContextPath() + path);
    }

    private void missingProfile(HttpServletResponse response) throws IOException {
        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Profile not found.");
    }
}
