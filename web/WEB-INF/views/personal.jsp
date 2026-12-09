<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ahmad Zuhairy bin Ahmad Affenday | Personal Profile</title>
    <link rel="icon" href="${pageContext.request.contextPath}/assets/favicon.ico">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/profile.css">
</head>
<body>
<header class="site-header">
    <div class="page-width header-content">
        <%@ include file="navigation.jspf" %>
    </div>
</header>
<main class="page-width profile">
    <section class="about" aria-labelledby="profile-name">
        <img class="portrait" src="${pageContext.request.contextPath}/assets/profile.jpg"
             width="960" height="1280" alt="Ahmad Zuhairy in front of green hills">
        <div>
            <h1 id="profile-name">Ahmad Zuhairy bin Ahmad Affenday</h1>
            <dl>
                <dt>Age</dt><dd>22</dd>
                <dt>Hobbies</dt><dd>Gaming and building small software projects</dd>
                <dt>Interest</dt><dd>Bowling</dd>
            </dl>
        </div>
    </section>
    <section class="video-section" aria-labelledby="video-heading">
        <h2 id="video-heading">Interest Video</h2>
        <p>A short clip of me bowling.</p>
        <video controls preload="metadata" aria-label="Ahmad Zuhairy bowling"
               poster="${pageContext.request.contextPath}/assets/bowling-poster.jpg">
            <source src="${pageContext.request.contextPath}/assets/bowling.mp4" type="video/mp4">
            Your browser does not support embedded video.
        </video>
    </section>
</main>
</body>
</html>
