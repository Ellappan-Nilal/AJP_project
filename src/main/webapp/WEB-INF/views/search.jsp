<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>DailyDiary | Search</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container py-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>Search results</h2>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-secondary">Back</a>
    </div>
    <form class="d-flex gap-2 mb-4" action="${pageContext.request.contextPath}/search" method="get">
        <input class="form-control" type="text" name="keyword" value="${keyword}" placeholder="Search by title keyword">
        <button class="btn btn-primary" type="submit">Search</button>
    </form>
    <c:if test="${empty entries}">
        <div class="empty-state">No entries matched your search.</div>
    </c:if>
    <c:forEach var="entry" items="${entries}">
        <div class="diary-card">
            <h5>${entry.title}</h5>
            <small class="text-muted">${entry.entryDate}</small>
            <p class="mt-3">${entry.content}</p>
        </div>
    </c:forEach>
</div>
</body>
</html>
