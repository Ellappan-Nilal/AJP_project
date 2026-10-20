package com.daily_diary.servlet;

import com.daily_diary.entity.DiaryEntry;
import com.daily_diary.entity.User;
import com.daily_diary.service.DiaryEntryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard", "/entries", "/entries/new", "/entries/edit", "/entries/delete", "/calendar", "/search"})
public class DashboardServlet extends HttpServlet {

    private final DiaryEntryService diaryEntryService = new DiaryEntryService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        String path = req.getServletPath();

        if ("/entries/new".equals(path)) {
            req.setAttribute("moods", DiaryEntryService.ALLOWED_MOODS);
            req.getRequestDispatcher("/WEB-INF/views/entry-form.jsp").forward(req, resp);
            return;
        }

        if ("/entries/edit".equals(path)) {
            String idParam = req.getParameter("id");
            if (idParam == null || idParam.isBlank()) {
                resp.sendRedirect(req.getContextPath() + "/dashboard");
                return;
            }
            try {
                DiaryEntry entry = diaryEntryService.getEntryById(Long.parseLong(idParam));
                if (entry == null || !entry.getUser().getId().equals(user.getId())) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                req.setAttribute("entry", entry);
                req.setAttribute("moods", DiaryEntryService.ALLOWED_MOODS);
                req.getRequestDispatcher("/WEB-INF/views/entry-form.jsp").forward(req, resp);
            } catch (Exception e) {
                resp.sendRedirect(req.getContextPath() + "/dashboard");
            }
            return;
        }

        if ("/entries/delete".equals(path)) {
            String idParam = req.getParameter("id");
            if (idParam != null) {
                try {
                    DiaryEntry entry = diaryEntryService.getEntryById(Long.parseLong(idParam));
                    if (entry != null && entry.getUser().getId().equals(user.getId())) {
                        diaryEntryService.deleteEntry(entry.getId());
                    }
                } catch (Exception ignored) {
                }
            }
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        if ("/calendar".equals(path)) {
            loadDashboard(req, user, "calendar");
            req.getRequestDispatcher("/WEB-INF/views/calendar.jsp").forward(req, resp);
            return;
        }

        if ("/search".equals(path)) {
            String keyword = req.getParameter("keyword");
            if (keyword == null || keyword.isBlank()) {
                req.setAttribute("entries", List.of());
            } else {
                req.setAttribute("entries", diaryEntryService.searchByTitle(user.getId(), keyword));
            }
            req.setAttribute("keyword", keyword);
            req.getRequestDispatcher("/WEB-INF/views/search.jsp").forward(req, resp);
            return;
        }

        loadDashboard(req, user, "dashboard");
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        String path = req.getServletPath();

        if ("/entries".equals(path)) {
            handleSaveEntry(req, resp, user);
            return;
        }

        if ("/search".equals(path)) {
            resp.sendRedirect(req.getContextPath() + "/search?keyword=" + java.net.URLEncoder.encode(req.getParameter("keyword"), java.nio.charset.StandardCharsets.UTF_8));
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }

    private void handleSaveEntry(HttpServletRequest req, HttpServletResponse resp, User user) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        String title = req.getParameter("title");
        String content = req.getParameter("content");
        String mood = req.getParameter("mood");
        String entryDate = req.getParameter("entryDate");

        try {
            if (idParam != null && !idParam.isBlank()) {
                DiaryEntry existing = diaryEntryService.getEntryById(Long.parseLong(idParam));
                if (existing == null || !existing.getUser().getId().equals(user.getId())) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                diaryEntryService.updateEntry(existing.getId(), title, content, mood, LocalDate.parse(entryDate));
            } else {
                diaryEntryService.createEntry(user.getId(), title, content, mood, LocalDate.parse(entryDate));
            }
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("moods", DiaryEntryService.ALLOWED_MOODS);
            req.getRequestDispatcher("/WEB-INF/views/entry-form.jsp").forward(req, resp);
        }
    }

    private void loadDashboard(HttpServletRequest req, User user, String viewName) {
        List<DiaryEntry> entries = diaryEntryService.getEntriesByUser(user.getId());
        req.setAttribute("entries", entries);
        req.setAttribute("totalEntries", diaryEntryService.getTotalEntryCountByUser(user.getId()));
        req.setAttribute("todayEntries", diaryEntryService.getEntriesCreatedToday(user.getId()));
        req.setAttribute("recentEntries", diaryEntryService.getRecentEntries(user.getId(), 5));
        req.setAttribute("moodSummary", diaryEntryService.getMoodSummary(user.getId()));
        req.setAttribute("selectedMonth", YearMonth.now());
    }
}
