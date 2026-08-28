<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Casual Games Arcade</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<header class="site-header">
    <div class="logo">&#127918; Casual&nbsp;Games&nbsp;Arcade</div>
    <p class="tagline">Pick a game. Play instantly. No install, no sign-up.</p>
</header>

<main class="game-grid">
    <c:forEach var="game" items="${games}">
        <a class="game-card" href="${game.url()}">
            <div class="game-icon">${game.icon()}</div>
            <h2>${game.title()}</h2>
            <p>${game.description()}</p>
            <span class="play-btn">Play Now &#9654;</span>
        </a>
    </c:forEach>
</main>

<footer class="site-footer">
    <p>Deployed on Apache Tomcat &middot; Have fun! &#127881;</p>
</footer>

</body>
</html>
