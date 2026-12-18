# Codeleaf Wiki

A Java 21 Spring Boot MVC wiki for BIT235 Assessment 2, Part B. It extends the Part A sign-in project with registration, role-based navigation, searchable articles, categories and an administration console.

## Run the project

Open the folder containing `pom.xml` in VS Code. Use JDK 21 and the included Maven wrapper. The first run needs internet access to download Maven and its dependencies.

| Task | Windows PowerShell | macOS or Linux |
| --- | --- | --- |
| Run tests | `.\mvnw.cmd test` | `./mvnw test` |
| Start the wiki | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |

If the wrapper loses its executable bit during extraction, run `chmod +x mvnw` on macOS or Linux. Open [Codeleaf](http://localhost:8080/) and choose **Sign in**. Stop the application with Ctrl+C.

| Local sample account | Username | Password |
| --- | --- | --- |
| User | `reader` | `Read2026` |
| Administrator for marking | `1` | `1` |

The sample credentials are for a local demonstration only. The in-memory H2 database loads the accounts, four categories and eight articles from `schema.sql` and `data.sql` at startup. Edits survive sign-out but reset when the application restarts.

## Walk through the pages

1. Choose **Register**. Enter a unique username and confirm the password. Sign in to see the personalised home page. Registration creates a regular user.
2. Follow **Browse all articles**, search for `foreign keys`, then filter by **Databases**. Use **Clear search** to stay in that category. Each article links back to its category.
3. Sign out. Sign in as an administrator and open **Admin**. Create an article, edit it, then open **Delete articles**. Cancel once and confirm on the second attempt.
4. Create a category, find it under **Categories**, then rename it in the console. Move its articles elsewhere before deleting it.
5. Use **Users → Add Admin** to create a temporary administrator. Sign in with that account in a separate private window. Delete the temporary account from the original window. The next admin request in the private window returns to the sign-in page.

## Project structure

- Controllers map URLs to Thymeleaf views. Shared fragments provide navigation, account fields, article previews and the footer.
- Services check form input and content rules. Repositories use JDBC parameters. Each article references a single category.
- A shared account ID and unique username identify each user. The admin and user tables store BCrypt password hashes. The browser session holds the ID, username and role. The interceptor checks the ID against the database and restricts admin routes to administrators.
- POST forms include a session token. Saving content requires confirmation. Delete links open a review page before a POST removes a record.
- The JUnit tests exercise login, registration, session revocation, permissions, article and category changes, and invalid input.
