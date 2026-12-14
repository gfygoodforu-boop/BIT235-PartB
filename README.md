# Codeleaf Wiki

BIT235 Assessment 2, Part B. A Spring Boot MVC wiki built on the Part A login project. Visitors can search and read articles. Administrators can create, edit and delete articles and categories.

## Run locally

Use JDK 21. Open a terminal in the folder containing `pom.xml`. The Maven wrapper downloads Maven and the required dependencies on the first run.

| Task | Windows PowerShell | macOS / Linux |
| --- | --- | --- |
| Run tests | `.\mvnw.cmd test` | `./mvnw test` |
| Start the wiki | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |

If the wrapper lost its executable bit during extraction, run `chmod +x mvnw` on macOS or Linux.

Open [the home page](http://localhost:8080/). Click **Admin**. For marking, use username `1` and password `1`. This account is for local coursework only. Stop the server with Ctrl+C.

## Try the workflow

1. Open an article from **Home** and follow its category link. Search for `foreign keys` under **Articles**.
2. Log in and choose **Admin → Categories → New category**. Create a category.
3. Choose **Admin → Articles → New article** and save an article in that category. Check the result in a second, signed-out browser.
4. Edit the title and change the category. Delete the empty category. A category with articles cannot be deleted.
5. Open the article deletion page and cancel once. Then confirm deletion. Log out and revisit [the admin console](http://localhost:8080/admin) to check the login redirect.

## Design

- The controllers handle HTTP requests and pass model attributes to Thymeleaf. Shared fragments supply navigation, form tokens and the footer.
- Services validate input and enforce content rules. Repositories use Spring JDBC with bound parameters. Each article references one category through a foreign key.
- The embedded H2 database starts with four categories and eight articles. Spring loads `schema.sql` and `data.sql` at startup. Edits persist across requests and logouts and reset on restart. No external database setup is required.
- The admin table holds BCrypt hashes. The login controller changes the session ID after authentication. An interceptor protects the admin area, and each POST requires a token from the current session.
- The JUnit tests exercise authentication, service rules and MVC requests against the embedded database.
