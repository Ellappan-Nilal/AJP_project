<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>DailyDiary | Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-light bg-white border-bottom shadow-sm">
    <div class="container">
        <a class="navbar-brand text-primary" href="${pageContext.request.contextPath}/dashboard">DailyDiary</a>
        <div class="ms-auto d-flex gap-3 align-items-center">
            <a class="btn btn-outline-primary btn-sm" href="${pageContext.request.contextPath}/entries/new">+ New Entry</a>
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/calendar">Calendar</a>
            <a class="btn btn-dark btn-sm" href="${pageContext.request.contextPath}/logout">Logout</a>
        </div>
    </div>
</nav>

<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2 class="mb-1">Welcome back</h2>
            <p class="text-muted mb-0">Your personal diary overview</p>
        </div>
        <form class="d-flex gap-2" action="${pageContext.request.contextPath}/search" method="get">
            <input class="form-control" type="text" name="keyword" placeholder="Search title...">
            <button class="btn btn-primary" type="submit">Search</button>
        </form>
    </div>

    <div class="row g-3 mb-4">
        <div class="col-md-3">
            <div class="summary-box">
                <div class="text-muted small">Total entries</div>
                <div class="fs-3 fw-bold">${totalEntries}</div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="summary-box">
                <div class="text-muted small">Entries today</div>
                <div class="fs-3 fw-bold">${todayEntries}</div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="summary-box">
                <div class="text-muted small">Recent</div>
                <div class="fs-3 fw-bold">${recentEntries.size()}</div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="summary-box">
                <div class="text-muted small">Mood mix</div>
                <div class="fs-6 fw-semibold">${moodSummary}</div>
            </div>
        </div>
    </div>

    <div class="row g-4">
        <div class="col-lg-8">
            <div class="card shadow-sm border-0">
                <div class="card-header bg-white border-0 pt-3">
                    <h4 class="mb-0">Recent diary entries</h4>
                </div>
                <div class="card-body">
                    <c:if test="${empty entries}">
                        <div class="empty-state">
                            <h5 class="mb-2">No diary entries yet</h5>
                            <p class="mb-0">Write your first memory and begin your reflective journey.</p>
                        </div>
                    </c:if>
                    <c:forEach var="entry" items="${entries}">
                        <div class="diary-card">
                            <div class="d-flex justify-content-between gap-3">
                                <div>
                                    <h5 class="mb-1">${entry.title}</h5>
                                    <small class="text-muted">${entry.entryDate}</small>
                                </div>
                                <span class="mood-badge mood-${entry.mood}">${entry.mood}</span>
                            </div>
                            <p class="mt-3 mb-3 text-secondary">${entry.content}</p>
                            <div class="d-flex gap-2">
                                <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/entries/edit?id=${entry.id}">Edit</a>
                                <a class="btn btn-sm btn-outline-danger" href="${pageContext.request.contextPath}/entries/delete?id=${entry.id}" onclick="return confirm('Delete this entry?');">Delete</a>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>

        <div class="col-lg-4">
            <div class="card shadow-sm border-0">
                <div class="card-header bg-white border-0 pt-3">
                    <h5 class="mb-0">Mood summary</h5>
                </div>
                <div class="card-body">
                    <c:forEach var="entry" items="${moodSummary}">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span>${entry.key}</span>
                            <span class="badge bg-secondary">${entry.value}</span>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>
