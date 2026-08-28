# 🎮 Casual Games Arcade

A plain **Java Servlet + JSP** web application, packaged as a **WAR**, that serves a
small arcade of 5 casual games. Designed to deploy cleanly to a **standalone Apache
Tomcat** (no embedded server, no Spring Boot) via a **Jenkins pipeline**.

1. **Classic Snake** — arrow keys / WASD / swipe
2. **Tic Tac Toe** — 2 players or vs. computer
3. **Block Builder** — stack falling blocks to build the tallest tower
4. **Memory Match** — flip cards to find matching pairs
5. **2048** — slide and merge numbered tiles

The landing page (`/`) lists all games as cards, rendered by a JSP; clicking one opens
a self-contained HTML5 Canvas / JavaScript game page served directly by Tomcat's
default servlet. Best scores are saved locally in the browser (`localStorage`) — no
database required.

## Why WAR instead of the earlier Spring Boot version

The original version used `spring-boot-starter-web` with an **embedded** Tomcat and
ran as an executable JAR (`java -jar ...`). That's convenient for local dev, but it
doesn't fit a "build once, deploy to our existing Tomcat" pipeline: the embedded
Tomcat classes conflict with the container's own libraries, and Jenkins/Tomcat teams
generally expect a `.war` they can drop into `webapps/` or push through the manager
API. This version removes Spring entirely and uses plain **Jakarta Servlet + JSP**,
so the only runtime dependency is the container itself.

## Project structure

```
casual-games-web/
├── pom.xml                 # packaging=war, servlet/jsp APIs are "provided"
├── Jenkinsfile              # build + deploy pipeline
└── src/
    └── main/
        ├── java/
        │   └── com/casualgames/servlet/
        │       └── HomeServlet.java        # replaces the old Spring HomeController
        └── webapp/
            ├── WEB-INF/
            │   ├── web.xml                  # servlet mapping + welcome file
            │   └── views/
            │       └── index.jsp            # replaces the old Thymeleaf index.html
            ├── css/
            │   └── style.css                # shared styling (unchanged)
            └── games/
                ├── snake.html
                ├── tictactoe.html
                ├── blockbuilder.html
                ├── memorymatch.html
                └── game2048.html
```

## Requirements

- Java 17+
- Maven 3.6+
- A standalone Apache Tomcat 10.1.x (Jakarta EE 10 / Servlet 6.0 / JSP 3.1)

> **Using Tomcat 9 instead of 10.1?** Tomcat 9 still uses the `javax.servlet.*` /
> `javax.servlet.jsp.*` namespace, not `jakarta.*`. Swap the dependency coordinates in
> `pom.xml` (`javax.servlet:javax.servlet-api:4.0.1` and the matching JSP/JSTL
> artifacts) and change every `jakarta.servlet.*` import in `HomeServlet.java` to
> `javax.servlet.*`, and update `web.xml`'s schema to `web-app_4_0.xsd`.

## Build the WAR

```bash
cd casual-games-web
mvn clean package
```

This produces `target/casual-games-web.war`.

## Deploy manually (no Jenkins)

Copy the WAR into Tomcat's `webapps/` directory — Tomcat will auto-deploy it:

```bash
cp target/casual-games-web.war $CATALINA_HOME/webapps/
```

Then open:

```
http://localhost:8080/casual-games-web/
```

(The context path comes from the WAR filename, `casual-games-web`, unless you rename
it to `ROOT.war` to serve it at `http://localhost:8080/`.)

## Deploy via Jenkins

The included `Jenkinsfile` runs a standard pipeline:

1. **Checkout** the repo
2. **Build & Test** — `mvn clean verify`
3. **Archive** the built WAR as a Jenkins artifact
4. **Deploy** — pushes the WAR to Tomcat using the [Tomcat Manager `text` API]
   (`/manager/text/deploy`) via `curl`
5. **Verify** — hits the deployed context root and checks for an HTTP 200

Before running it:

- Set `TOMCAT_URL` in the `Jenkinsfile` to your Tomcat host.
- In Tomcat's `conf/tomcat-users.xml`, create a user with the **`manager-script`**
  role (the `manager` GUI role is not enough for the `text` API):

  ```xml
  <role rolename="manager-script"/>
  <user username="jenkins-deployer" password="CHANGE_ME" roles="manager-script"/>
  ```

- In Jenkins, add a **"Username with password"** credential with ID
  `tomcat-manager-creds` matching that user.
- Make sure the `Maven3` and `JDK17` tool names referenced in the `Jenkinsfile`
  match what's configured under **Manage Jenkins → Tools** (or replace them with
  your own tool names / a `withMaven`/`sh mvn` setup, whichever your Jenkins uses).

Tomcat's manager app must also be reachable from the Jenkins agent, and its
`context.xml` must allow requests from the Jenkins host (by default `manager` and
`host-manager` only accept connections from `127.0.0.1`/`::1` — see
`$CATALINA_HOME/webapps/manager/META-INF/context.xml`).

## Notes

- All 5 games are plain HTML/CSS/JavaScript with no build step — Tomcat serves them
  as static files straight from `webapp/games/`.
- `HomeServlet` is mapped to the **exact context root** (`url-pattern` of `""` in
  `web.xml`), not `/`, specifically so it doesn't shadow Tomcat's default servlet for
  `/css/*` and `/games/*` static requests.
- Links inside the game pages use **relative** paths (`../css/style.css`, `../`) so
  the app works under any context path, not just the root — you can deploy it as
  `casual-games-web.war` or rename it to `ROOT.war` without editing the HTML.
- To add a 6th game, drop a new `webapp/games/<name>.html` file and add a
  `GameInfo` entry to the `GAMES` list in `HomeServlet.java`.
