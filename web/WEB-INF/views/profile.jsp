<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Profile Details | Profile Management</title>
    <link rel="icon" href="${pageContext.request.contextPath}/assets/favicon.ico">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/profile.css">
</head>
<body>
<header class="site-header">
    <div class="page-width header-content"><%@ include file="navigation.jspf" %></div>
</header>
<main class="page-width profile">
    <h1><c:out value="${requestScope.profile.fullName}"/></h1>
    <dl class="profile-details">
        <dt>Student ID</dt><dd><c:out value="${requestScope.profile.studentId}"/></dd>
        <dt>Age</dt><dd><c:out value="${requestScope.profile.age}"/></dd>
        <dt>Programme</dt><dd><c:out value="${requestScope.profile.programme}"/></dd>
        <dt>Hobby</dt><dd><c:out value="${requestScope.profile.hobby}"/></dd>
        <dt>Interest</dt><dd><c:out value="${requestScope.profile.interest}"/></dd>
    </dl>
    <c:url var="editUrl" value="/profiles/edit">
        <c:param name="id" value="${requestScope.profile.studentId}"/>
    </c:url>
    <c:url var="deleteUrl" value="/profiles/delete">
        <c:param name="id" value="${requestScope.profile.studentId}"/>
    </c:url>
    <div class="profile-actions">
        <a href="${editUrl}">Edit profile</a>
        <a class="delete-link" href="${deleteUrl}">Delete profile</a>
    </div>
</main>
</body>
</html>
