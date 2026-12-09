<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="editing" value="${not empty requestScope.originalId}"/>
<c:set var="formTitle" value="${editing ? 'Edit profile' : 'New profile'}"/>
<c:url var="formAction" value="${editing ? '/profiles/edit' : '/profiles/new'}"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${formTitle} | Profile Management</title>
    <link rel="icon" href="${pageContext.request.contextPath}/assets/favicon.ico">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/profile.css">
</head>
<body>
<header class="site-header">
    <div class="page-width header-content"><%@ include file="navigation.jspf" %></div>
</header>
<main class="page-width profile">
    <h1>${formTitle}</h1>
    <form class="profile-form" method="post" action="${formAction}">
        <input type="hidden" name="token" value="${requestScope.actionToken}">
        <c:if test="${editing}">
            <input type="hidden" name="id" value="<c:out value='${requestScope.originalId}'/>">
        </c:if>
        <c:if test="${not empty requestScope.error}">
            <p class="error" role="alert"><c:out value="${requestScope.error}"/></p>
        </c:if>
        <div class="form-fields">
            <div>
                <label for="studentId">Student ID</label>
                <input id="studentId" name="studentId" maxlength="20" pattern="[A-Za-z0-9\-]{1,20}"
                       aria-describedby="id-help" value="<c:out value='${requestScope.form.studentId}'/>" required>
                <small id="id-help">Up to 20 letters, numbers or hyphens.</small>
            </div>
            <div>
                <label for="fullName">Full name</label>
                <input id="fullName" name="fullName" maxlength="100"
                       value="<c:out value='${requestScope.form.fullName}'/>" required>
            </div>
            <div>
                <label for="age">Age</label>
                <input id="age" name="age" type="number" min="1" max="120"
                       value="<c:out value='${requestScope.formAge}'/>" required>
            </div>
            <div>
                <label for="programme">Programme</label>
                <input id="programme" name="programme" maxlength="100"
                       value="<c:out value='${requestScope.form.programme}'/>" required>
            </div>
            <div>
                <label for="hobby">Hobby</label>
                <input id="hobby" name="hobby" maxlength="100"
                       value="<c:out value='${requestScope.form.hobby}'/>" required>
            </div>
            <div>
                <label for="interest">Interest</label>
                <input id="interest" name="interest" maxlength="100"
                       value="<c:out value='${requestScope.form.interest}'/>" required>
            </div>
        </div>
        <div class="profile-actions">
            <button type="submit">${editing ? 'Save changes' : 'Save profile'}</button>
            <c:if test="${editing}">
                <c:url var="cancel" value="/profile">
                    <c:param name="id" value="${requestScope.originalId}"/>
                </c:url>
                <a href="${cancel}">Cancel</a>
            </c:if>
        </div>
    </form>
</main>
</body>
</html>
