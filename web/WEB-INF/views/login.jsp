<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign in | Profile Management</title>
    <link rel="icon" href="${pageContext.request.contextPath}/assets/favicon.ico">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/profile.css">
</head>
<body class="login-page">
<main class="login-card">
    <h1>Profile Management</h1>
    <p class="intro">Sign in to add and view student profiles.</p>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <label for="username">Username</label>
        <input id="username" name="username" autocomplete="username" required>
        <label for="password">Password</label>
        <input id="password" name="password" type="password" autocomplete="current-password" required>
        <p class="error" role="alert">${requestScope.error}</p>
        <button type="submit">Sign in</button>
    </form>
</main>
</body>
</html>
