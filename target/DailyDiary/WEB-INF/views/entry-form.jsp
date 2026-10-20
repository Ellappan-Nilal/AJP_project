<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>DailyDiary | Entry</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-lg-8">
            <div class="card shadow-sm border-0">
                <div class="card-body p-4">
                    <div class="d-flex justify-content-between align-items-center mb-4">
                        <div>
                            <h3 class="mb-1">
                                <c:choose>
                                    <c:when test="${not empty entry}">Edit diary entry</c:when>
                                    <c:otherwise>New diary entry</c:otherwise>
                                </c:choose>
                            </h3>
                            <p class="text-muted mb-0">Capture your thoughts, feelings, and memories.</p>
                        </div>
                        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-secondary">Back</a>
                    </div>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger">${error}</div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/entries">
                        <input type="hidden" name="id" value="${entry.id}">
                        <div class="mb-3">
                            <label class="form-label">Title</label>
                            <input class="form-control" type="text" name="title" value="${entry.title}" required>
                        </div>
                        <div class="row g-3 mb-3">
                            <div class="col-md-6">
                                <label class="form-label">Mood</label>
                                <select class="form-select" name="mood" required>
                                    <c:forEach var="mood" items="${moods}">
                                        <option value="${mood}" ${entry.mood == mood ? 'selected' : ''}>${mood}</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">Entry date</label>
                                <input class="form-control" type="date" name="entryDate" value="${entry.entryDate}" required>
                            </div>
                        </div>
                        <div class="mb-4">
                            <label class="form-label">Diary content</label>
                            <textarea class="form-control" name="content" required>${entry.content}</textarea>
                        </div>
                        <button type="submit" class="btn btn-primary">Save diary entry</button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>
