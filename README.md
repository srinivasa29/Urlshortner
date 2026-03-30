# urlshortener - Deploy Guide

This repository contains a Spring Boot URL shortener application.

This README gives step-by-step instructions to push the repo to GitHub and deploy without Docker (Render for backend, Netlify/Vercel for static frontend). All commands are for Windows cmd.exe.

## 1. Prepare repo and push to GitHub
From the project root (where `pom.xml` is):

```cmd
cd "C:\Users\manne\OneDrive\Desktop\Semister 7\Int334\urlshortener\urlshortener"

:: Initialize git (if not already a repo)
git init
git checkout -b main

git add -A
git commit -m "Prepare for deployment"

:: Create a GitHub repo in the web UI and copy the HTTPS remote URL
:: Then add remote and push:

git remote add origin https://github.com/<your-username>/<repo-name>.git
git push -u origin main
```

Replace `<your-username>` and `<repo-name>` with your GitHub username and desired repo name.

## 2. Render (Backend - no Docker required)
1. Sign in to https://render.com and create a new **Web Service**.
2. Connect your GitHub account and pick your repo.
3. Use the following settings:
   - Build Command:
     ```bash
     ./mvnw -DskipTests package
     ```
   - Start Command:
     ```bash
     java -jar target/urlshortener-0.0.1-SNAPSHOT.jar
     ```
4. Add environment variables in the Render dashboard (Environment):
   - SPRING_DATASOURCE_URL = jdbc:mysql://<DB_HOST>:3306/url_shortener?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   - SPRING_DATASOURCE_USERNAME = root
   - SPRING_DATASOURCE_PASSWORD = root123
   - app.jwt.secret = <a_secure_random_string>

Render will build and deploy automatically on push.

## 3. Static frontend on Netlify or Vercel
The static files are copied into `target/classes/static` during the Maven build. To serve only the static UI (index.html, CSS, JS):

Netlify settings:
- Build command:
  ```bash
  ./mvnw -DskipTests package
  ```
- Publish directory:
  ```text
  target\classes\static
  ```

Vercel settings:
- Build command: `./mvnw -DskipTests package`
- Output directory: `target/classes/static`

If Netlify/Vercel cannot run Maven or times out, consider building locally and pushing the static contents to a separate repo or branch.

## 4. Troubleshooting
- If build fails on Render: check build logs for Maven/JDK issues. Render uses the default JDK — ensure compatibility with Java 21.
- DB connection errors: verify `SPRING_DATASOURCE_URL` and that the DB is accessible from Render.
- CORS: If frontend is on a different host than backend, enable CORS in Spring Security config.

---
If you want, I can add a GitHub Actions workflow that builds the jar on push or that deploys the static site automatically. Tell me which action to take next.
