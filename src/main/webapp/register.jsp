<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>DailyDiary | Register</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth-body">
<div class="container min-vh-100 d-flex align-items-center justify-content-center">
    <div class="card auth-card shadow-lg border-0">
        <div class="card-body p-4 p-lg-5">
            <div class="text-center mb-4">
                <h1 class="brand-title">DailyDiary</h1>
                <p class="text-muted">Start your memory journal</p>
            </div>
            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>
            <form action="${pageContext.request.contextPath}/register" method="post">
                <div class="mb-3">
                    <label for="name" class="form-label">Full name</label>
                    <input type="text" name="name" id="name" class="form-control" required>
                </div>
                <div class="mb-3">
                    <label for="email" class="form-label">Email</label>
                    <input type="email" name="email" id="email" class="form-control" required>
                </div>
                <div class="mb-3">
                    <label for="password" class="form-label">Password</label>
                    <input type="password" name="password" id="password" class="form-control" minlength="6" required>
                </div>
                <button type="submit" class="btn btn-primary w-100">Create account</button>
            </form>
            <div class="text-center mt-3">
                <span class="text-muted">Already a member?</span>
                <a href="${pageContext.request.contextPath}/login.jsp">Log in</a>
            </div>
        </div>
    </div>
</div>
</body>
</html>
