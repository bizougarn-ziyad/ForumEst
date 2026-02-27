# University Forum (Servlet + JSP + JDBC + MySQL)

A simple classic forum web app for university modules using:
- Jakarta Servlets (Tomcat 11 compatible)
- JSP for views
- JDBC + MySQL
- DAO + JavaBeans model classes

Core behavior is standard HTTP request/response with page refresh (no WebSockets).

## 1. Project Structure

```text
ForumEst/
  database/
    schema.sql
  src/main/java/com/university/forum/
    dao/
      ModuleDAO.java
      ReplyDAO.java
      StudentDAO.java
      ThreadDAO.java
    filter/
      AuthFilter.java
    model/
      ForumThread.java
      Module.java
      Reply.java
      Student.java
    servlet/
      HomeServlet.java
      LoginServlet.java
      LogoutServlet.java
      SignupServlet.java
      ModuleServlet.java
      ThreadServlet.java
    util/
      DBUtil.java
      DateUtil.java
      HtmlUtil.java
  src/main/webapp/
    assets/css/style.css
    WEB-INF/
      views/
        home.jsp
        login.jsp
        signup.jsp
        module.jsp
        thread.jsp
      web.xml
    index.jsp
```

## 2. Database Setup

1. Create schema/tables and seed data:
   - Run `database/schema.sql` in MySQL.
2. Update DB credentials in `src/main/webapp/WEB-INF/web.xml`:
   - `db.url`
   - `db.username`
   - `db.password`
3. Set your university email domain in `web.xml`:
   - `school.email.domain` (example: `@university.edu`)

## 3. Required Library

Add MySQL JDBC driver to the project:
- `mysql-connector-j-8.x.x.jar` in `src/main/webapp/WEB-INF/lib/`

Tomcat already provides Servlet/JSP APIs at runtime.

## 4. Run (Eclipse + Tomcat)

1. Import/open `ForumEst` in Eclipse.
2. Make sure Tomcat 11 runtime is configured.
3. Right click project -> `Run As` -> `Run on Server`.
4. Open:
   - `http://localhost:8080/ForumEst/`
5. Login with sample credentials:
   - Card ID: `S10001`
   - Password: `pass123`

## 5. Request Flow Summary

### Login
1. `GET /login` -> `LoginServlet` forwards to `login.jsp`.
2. `POST /login` -> `LoginServlet` uses `StudentDAO.authenticate(...)`.
3. On success, store student in `HttpSession` as `loggedStudent` and redirect to `/home`.

### Sign Up
1. `GET /signup` -> `SignupServlet` forwards to `signup.jsp`.
2. `POST /signup` -> validates:
   - first name
   - last name
   - school email
   - student card ID
   - password
3. `StudentDAO` checks duplicates for card ID and school email.
4. New student row is created in `students`, then redirect to `/login?registered=1`.

### View Modules
1. `GET /home` -> `HomeServlet` fetches all modules via `ModuleDAO`.
2. Forward to `home.jsp`.

### Create/View Threads
1. `GET /module?id=...` -> `ModuleServlet` loads module + threads.
2. `POST /module` -> `ModuleServlet` validates input and writes thread with `ThreadDAO.createThread(...)`.
3. Redirect back to `GET /module?id=...`.

### Create/View Replies
1. `GET /thread?id=...` -> `ThreadServlet` loads thread + replies.
2. `POST /thread` -> `ThreadServlet` writes:
   - top-level reply, or
   - nested reply when `parentReplyId` is provided.
3. Redirect back to `GET /thread?id=...`.

### Authentication Protection
- `AuthFilter` intercepts all requests.
- Unauthenticated users are redirected to `/login`.

## 6. Future AJAX Polling Readiness

The app is currently full page refresh only.  
`ReplyDAO` already includes `findRepliesAfterId(threadId, lastReplyId)` so you can later add a small JSON servlet endpoint for periodic `fetch()` polling without restructuring core logic.
