package com.casualgames.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Serves the landing page that lists all playable casual games.
 * The actual games are self-contained static HTML/JS/CSS pages
 * located under src/main/webapp/games/*.html
 *
 * Replaces the old Spring @Controller HomeController - no framework
 * dependency, runs on any standalone Servlet 6.0 / JSP 3.1 container
 * (e.g. Tomcat 10.1+).
 *
 * The @WebServlet annotation is informational only here; the actual
 * mapping (to the context root "") is done in web.xml so it doesn't
 * collide with Tomcat's default servlet for /css/* and /games/*.
 */
@WebServlet(name = "HomeServlet")
public class HomeServlet extends HttpServlet {

    /** Simple record describing a game card shown on the home page. */
    public record GameInfo(String title, String description, String icon, String url) {}

    private static final List<GameInfo> GAMES = List.of(
            new GameInfo("Classic Snake", "Guide the snake to eat food and grow longer without hitting the walls or yourself.", "\uD83D\uDC0D", "games/snake.html"),
            new GameInfo("Tic Tac Toe", "The timeless 2-player game. Get three in a row to win.", "\u274C\u2B55", "games/tictactoe.html"),
            new GameInfo("Block Builder", "Stack falling blocks perfectly on top of each other and build the tallest tower.", "\uD83E\uDDF1", "games/blockbuilder.html"),
            new GameInfo("Memory Match", "Flip the cards and find all the matching pairs before you run out of moves.", "\uD83E\uDDE0", "games/memorymatch.html"),
            new GameInfo("2048", "Slide numbered tiles to combine them and reach the 2048 tile.", "\uD83D\uDD22", "games/game2048.html")
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("games", GAMES);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/index.jsp");
        dispatcher.forward(request, response);
    }
}
