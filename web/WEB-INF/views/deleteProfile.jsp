<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Delete profile | Profile Management</title>
    <link rel="icon" href="${pageContext.request.contextPath}/assets/favicon.ico">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/profile.css">
</head>
<body>
<header class="site-header">
    <div class="page-width header-content"><%@ include file="navigation.jspf" %></div>
</header>
<main class="page-width profile">
    <h1>Delete profile</h1>
    <form class="profile-form" method="post" action="${pageContext.request.contextPath}/profiles/delete">
        <input type="hidden" name="token" value="${requestScope.actionToken}">
        <input type="hidden" name="id" value="<c:out value='${requestScope.profile.studentId}'/>">
        <p>Delete the profile for <strong><c:out value="${requestScope.profile.fullName}"/></strong>
            (<c:out value="${requestScope.profile.studentId}"/>)? This permanently removes the record.</p>
        <c:url var="cancel" value="/profile">
            <c:param name="id" value="${requestScope.profile.studentId}"/>
        </c:url>
        <div class="profile-actions">
            <button class="delete-button" type="submit">Delete profile</button>
            <a href="${cancel}">Cancel</a>
        </div>
    </form>
</main>
</body>
</html>
