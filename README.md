# Plagiarism Detection Using Word Frequency

Web app that compares two or more texts using TF-IDF weighted word vectors and reports a single cosine similarity percentage.
It is an educational similarity indicator, not a plagiarism verdict.

**Architecture:** HTML/CSS frontend -> Java Servlets -> service/business logic -> DAO classes (JDBC) -> MySQL.
No Spring Boot or other framework.

## Features
- Paste text or upload `.txt`, `.pdf`, `.docx` files (2 to 10 documents)
- Punctuation removal, lower-casing, tokenization, optional stop-word filter
- Word-frequency counting and list of common words
- Every document pair compared; one TF-IDF cosine percentage with a low / moderate / high band
- CRUD with MySQL:
  - **Create** - documents and reports are saved when you compare
  - **Read** - reports list, single report, documents list, single document
  - **Update** - rename a stored document
  - **Delete** - delete a report, or a document (its report pairs are removed too)

## Reported similarity: TF-IDF cosine only
TF-IDF assigns each word a term-frequency weight and an inverse-document-frequency weight (computed over the documents in the submitted comparison). Cosine similarity compares the resulting vectors:
```
cosine_percent = 100 * dot(tfidf_A, tfidf_B) / (norm(tfidf_A) * norm(tfidf_B))
```
Identical nonempty texts -> 100%. No shared words -> 0%.
The existing Dice/word-overlap fields are retained internally and in MySQL for **database compatibility and supporting word-frequency statistics**, but are **not displayed or used to rank reports**. Reports previously created by the v2 version already contain cosine values. Older pre-v2 reports may contain placeholder cosine = 0; recompare those documents if needed.


## Project layout
```
sql/schema.sql                         tables: documents, comparison_runs, comparison_reports
src/main/java/com/plagiarism/
  model/      Doc, PairResult, PairRecord, StoredDocument, RunSummary, RunDetail, ReportRow
  util/       TextProcessor, SimilarityCalculator, TfidfCosine, MatchHighlighter, DocumentTextExtractor, InputValidator   (core logic, validation)
  dao/        DBConnection, DocumentDao, RunDao                     (JDBC: PreparedStatement, ResultSet)
  service/    ComparisonService                                     (compare + save in one transaction)
  servlet/    CompareServlet, ReportServlet, HistoryServlet, DocumentServlet
  view/       HtmlPages                                             (HTML output)
  console/    ConsoleApp                                            (Java-only version, no database)
src/main/webapp/                       index.html, style.css, app.js, WEB-INF/web.xml
```

## Run the web app (Tomcat 10.1 or newer)
1. **New install:** Create database: `mysql -u root -p < sql/schema.sql`. **Already running old project:** migrate existing database first with `mysql -u root -p < sql/migrate_v2.sql` (do not rerun migration twice).
2. Before starting Tomcat, set database credentials **only in the terminal environment**, not in any committed `.java`, `.sql`, or `.env` file. Prefer a dedicated MySQL account with privileges on `plagiarism_db`, rather than sharing a local root account. On Windows Command Prompt:
   ```cmd
   set "JAVA_HOME=C:\Program Files\Java\jdk-26.0.1"
   set "DB_URL=jdbc:mysql://localhost:3306/plagiarism_db"
   set "DB_USER=your_local_mysql_user"
   set /p "DB_PASSWORD=Enter local MySQL password: "
   cd /d E:\Tools\apache-tomcat-10.1.63\bin
   catalina.bat run
   ```
   **Do not paste passwords into GitHub or screenshots.** The password typed via `set /p` is visible on screen. For private/team deployment, use an appropriate secret manager or a locally configured, ignored Tomcat `setenv.bat`. Each teammate should use their own database credentials.
   The app intentionally refuses a database connection if `DB_USER` or `DB_PASSWORD` is missing.
3. Build: `mvn clean package` (creates `target/plagiarism-detector.war`)
4. Copy the WAR into Tomcat's `webapps/` folder and start Tomcat.
5. Open http://localhost:8080/plagiarism-detector/

Notes
- Tomcat limits form posts to 2 MB by default. For very large texts raise `maxPostSize` on the Connector in `conf/server.xml`.
- Tomcat 9 or older uses `javax.servlet` instead of `jakarta.servlet`. Change the imports, set the dependency to
  `javax.servlet:javax.servlet-api:4.0.1`, and use a `web.xml` for Servlet 4.0.
- In Eclipse/IntelliJ you can instead add Tomcat as a server and run the project directly.

## Run the Java-only console version (no Tomcat, no MySQL)
```
mkdir out
javac -d out src/main/java/com/plagiarism/model/*.java src/main/java/com/plagiarism/util/*.java src/main/java/com/plagiarism/console/*.java
java -cp out com.plagiarism.console.ConsoleApp essay1.txt essay2.txt
```
Run it with no file names to type or paste the texts instead.


## Added in v2 (Java project enhancements; no AI API)
- **PDF and DOCX uploads**: Java Servlet receives multipart form uploads; Apache PDFBox extracts selectable text from PDF; Apache POI extracts Word DOCX text. Existing TXT and pasted text continue to work. PDFs made only of scanned pictures need OCR and will not yield text. Max 5 MB per file; maximum extracted text length remains 1 million characters.
- **TF-IDF + cosine**: Java `TfidfCosine` calculates corpus-based IDF (`log((N+1)/(df+1))+1`), multiplies term counts by IDF, and computes cosine. **Only the cosine percentage** appears in reports and report history, including score bands and sorting. Dice values remain in the database for backward compatibility but are not shown.
- **Matching passage highlights**: Java `MatchHighlighter` marks exact sequences of 3+ consecutive normalized words shared by both documents. Only the first 4,500 characters of each text are shown in the preview; this is **not semantic/paraphrase detection**. All text is HTML-escaped before display.
- **Security improvement**: no database password stored in Java source. Set `DB_PASSWORD` in Tomcat's environment. Rotate the password previously committed to Git, since removing it from the new copy does not remove Git history.

New Java packages require Maven to download `pdfbox` and `poi-ooxml` dependencies. Build with `mvn clean package`, then redeploy the WAR to Tomcat. A Java console version remains available with the original word-overlap method, but to compile *only* the console app without Maven, exclude the new `DocumentTextExtractor.java` source (it requires PDFBox/POI). Example:
```
mkdir -p out
javac -d out src/main/java/com/plagiarism/model/*.java src/main/java/com/plagiarism/util/TextProcessor.java src/main/java/com/plagiarism/util/SimilarityCalculator.java src/main/java/com/plagiarism/util/TfidfCosine.java src/main/java/com/plagiarism/util/InputValidator.java src/main/java/com/plagiarism/console/*.java
```

## Security and collaboration notes
- **No database password is included in this ZIP**, `schema.sql`, or the Java source. SQL schema files define tables; they should never contain credentials.
- **If a real password was committed in your earlier GitHub repository, rotate it now.** Removing the password from the latest commit does **not** erase its Git history. Treat the old password as compromised and update teammates' credentials as needed.
- Each teammate creates their own `plagiarism_db` from `sql/schema.sql`. On an already-migrated database, do **not** rerun `sql/migrate_v2.sql` (duplicate column error).
- The current prototype has no login and stores uploaded document text as plaintext in MySQL. Run locally with non-sensitive test documents until authentication, access controls and retention rules are added.
