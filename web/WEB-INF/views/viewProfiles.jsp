<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>View Profiles | Profile Management</title>
    <link rel="icon" href="${pageContext.request.contextPath}/assets/favicon.ico">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/profile.css">
</head>
<body>
<header class="site-header">
    <div class="page-width header-content"><%@ include file="navigation.jspf" %></div>
</header>
<main class="page-width profile">
    <h1>Student profiles</h1>
    <c:set var="filtering" value="${not empty requestScope.query or not empty requestScope.programme or not empty requestScope.hobby}"/>
    <form class="search-form" method="get" action="${pageContext.request.contextPath}/profiles">
        <label for="q">Search by name or student ID</label>
        <input type="search" id="q" name="q" maxlength="100" value="<c:out value='${requestScope.query}'/>">
        <div class="form-fields filters">
            <div>
                <label for="filter-programme">Programme</label>
                <input type="search" id="filter-programme" name="programme" maxlength="100"
                       value="<c:out value='${requestScope.programme}'/>">
            </div>
            <div>
                <label for="filter-hobby">Hobby</label>
                <input type="search" id="filter-hobby" name="hobby" maxlength="100"
                       value="<c:out value='${requestScope.hobby}'/>">
            </div>
        </div>
        <div class="profile-actions">
            <button type="submit">Apply filters</button>
            <c:if test="${filtering}">
                <a href="${pageContext.request.contextPath}/profiles">Clear filters</a>
            </c:if>
        </div>
    </form>
    <c:choose>
        <c:when test="${empty requestScope.profiles}">
            <p>${filtering ? 'No profiles match your search or filters.' : 'No profiles have been added yet.'}</p>
        </c:when>
        <c:otherwise>
            <div class="profile-table" role="region" aria-label="Saved profiles" tabindex="0">
                <table aria-label="Student profiles">
                    <thead>
                        <tr>
                            <th scope="col">Name</th><th scope="col" class="student-id">Student ID</th>
                            <th scope="col" class="age">Age</th><th scope="col">Programme</th>
                            <th scope="col">Hobby</th><th scope="col">Interest</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="profile" items="${requestScope.profiles}">
                            <c:url var="details" value="/profile">
                                <c:param name="id" value="${profile.studentId}"/>
                            </c:url>
                            <tr>
                                <th scope="row"><a href="${details}"><c:out value="${profile.fullName}"/></a></th>
                                <td class="student-id"><c:out value="${profile.studentId}"/></td>
                                <td class="age"><c:out value="${profile.age}"/></td>
                                <td><c:out value="${profile.programme}"/></td>
                                <td><c:out value="${profile.hobby}"/></td>
                                <td><c:out value="${profile.interest}"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
