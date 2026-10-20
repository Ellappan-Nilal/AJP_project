<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>DailyDiary | Calendar</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container py-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>Diary Calendar</h2>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-secondary">Back</a>
    </div>
    <div class="card shadow-sm border-0 p-3">
        <div class="alert alert-light mb-0">Calendar view is available in the web app. You can extend this with a full monthly grid using JavaScript or a server-side date model.</div>
    </div>
</div>
</body>
</html>
