# Diksha — viva and demo guide

## 5–6 minute presentation flow

### 1. Introduction (30 seconds)

“My project is Diksha, an Advanced Java beverage package declaration screening prototype. It reads label text from a can photo, checks selected declarations with a rule engine, and shows evidence with a PASS, FAIL, or REVIEW result.”

### 2. Problem and goal (40 seconds)

“Package information is printed in small text across a curved can. It takes time to locate declarations manually. My goal is to make a quick first-pass checklist. The system supports a human review; it does not provide a legal certification.”

### 3. Show the demo (90 seconds)

1. Open the application.
2. Select **Use demo can**.
3. Click **Extract & assess**.
4. Show the result score and extracted fields.
5. Point to one finding and explain its evidence, rule name, and next step.
6. Click **Generate report** and describe the printable result.

### 4. Explain the Java flow (90 seconds)

“The browser sends JSON to `/api/analyze`. `AnalyzeServlet` receives the POST request and parses it with Jackson. `ComplianceService` extracts the fields and evaluates the rules. The servlet returns JSON. The browser renders the response. The OCR occurs in the browser, so the backend receives recognized text and context rather than the image.”

Show these files if asked:

- `java-backend/src/main/java/org/diksha/smartpack/AnalyzeServlet.java`
- `java-backend/src/main/java/org/diksha/smartpack/ComplianceService.java`
- `java-backend/src/main/java/org/diksha/smartpack/HealthServlet.java`
- `public/app.js`

### 5. Show beverage data (40 seconds)

“The library has a Coca-Cola Original reference profile and a Monster Energy Zero Ultra profile. The Monster White project references are 300 ml at Rs. 125 and 500 ml at Rs. 300. These are profile values, not OCR evidence, and I confirm a pack against the physical can before assessment.”

### 6. State limitations and close (30 seconds)

“OCR can misread text and the current checks are simple patterns. Low confidence produces REVIEW for missing fields. The rules cover a small educational scope and should not be used as an official legal decision. A next step is better OCR review and a mobile client using the same API.”

## Architecture at a glance

```text
Can image -> Browser OCR -> JSON request -> AnalyzeServlet
                                          -> ComplianceService
                                          -> JSON findings -> Browser result/report
```

## Viva questions and short answers

### 1. What is the purpose of Diksha?

It is an educational first-pass helper for finding selected declarations on beverage packages and presenting evidence-based findings.

### 2. Why did you use Java Servlets?

Servlets provide a Java server-side request and response model. They let the project expose an HTTP API that can be used by the browser now and another client later.

### 3. What is a Servlet?

A Servlet is a Java class managed by a servlet container. It receives HTTP requests, runs application logic, and writes HTTP responses.

### 4. What is the purpose of `AnalyzeServlet`?

It handles `POST /api/analyze`, reads JSON containing OCR text and context, calls the compliance service, and writes the resulting JSON response.

### 5. What does `ComplianceService` do?

It extracts selected fields from OCR text, checks them against project rules, and assembles findings with status, evidence, and next steps.

### 6. Why use Jackson?

Jackson maps JSON requests and Java objects. It avoids manually building JSON strings and handles escaping safely.

### 7. What is JSON?

JSON is a text format for structured data. This project uses it to exchange OCR text, scan context, extracted declarations, and findings between browser and server.

### 8. What does OCR mean?

OCR means optical character recognition. It tries to convert letters in an image into machine-readable text. OCR output can contain errors, especially with glare, curves, small print, or low resolution.

### 9. Why does OCR run in the browser?

In this MVP, running OCR in the browser avoids uploading the original label image to the backend. The backend receives the recognized text and context. It also keeps the API reusable.

### 10. What do PASS, FAIL, and REVIEW mean?

PASS means a rule's expected text pattern was detected. FAIL means a required pattern was not detected at sufficient confidence. REVIEW means the scan confidence is too low or a special applicability question needs a human check. They describe this prototype's checks, not official compliance.

### 11. How is scan confidence used?

The OCR confidence value is passed with the request. If it is below the prototype threshold of 65, undetected fields are marked REVIEW so the app does not claim that they are definitely absent.

### 12. What is a regular expression?

It is a pattern used to search or validate text. The project uses regular expressions to find formats such as `330 ml`, an MRP amount, emails, phone numbers, and date phrases.

### 13. Why are the rules not a complete legal check?

The code uses limited text patterns and does not fully understand label layout, exemptions, every current amendment, or product category details. It is a classroom screening prototype and needs expert review for real use.

### 14. What is the difference between the Node server and the Java backend?

`server.mjs` is a quick local demo server with a matching API. The Java module implements the API as Jakarta Servlets packaged as a WAR for Tomcat. The frontend can call either implementation using the same endpoint contract.

### 15. What does Maven do here?

Maven manages Java dependencies and build steps. The Maven WAR plugin packages the Servlet application into a `.war` file for a servlet container.

### 16. What does Tomcat do?

Tomcat is the servlet container. It loads the WAR, manages Servlet lifecycle, and routes HTTP requests to the servlet mappings.

### 17. What is the health endpoint?

`GET /api/health` returns a small JSON response to show that the Java web application is responding.

### 18. How can a mobile application use this project?

It can perform OCR or send user-entered text, then POST the same JSON shape to `/api/analyze` and render the returned findings. The endpoint is not tied to browser-specific state.

### 19. Where are the Monster White pack sizes stored?

They are in `public/beverages.js` as project reference variants: 300 ml / Rs. 125 and 500 ml / Rs. 300. The values should be checked against the physical can and are not inferred from an official profile.

### 20. What would you improve next?

Add a correction screen for extracted fields, crop and image enhancement, more OCR languages, clearer rule configuration, scan history with consent, and a mobile interface that reuses the Java API.

## One-minute code explanation

“The frontend builds `{ocrText, context}`. The Servlet uses Jackson to parse that request. It delegates the actual logic so HTTP handling stays separate from rule logic. The service extracts text and makes a list of findings. Then the Servlet serializes that Java result to JSON and the frontend renders the fields and report. This separation makes the API easier to reuse and maintain.”

## Be ready to answer

- Which file contains the endpoint mapping?
- What input does `/api/analyze` accept?
- How does low OCR confidence affect the result?
- Which values are reference data rather than scan evidence?
- What are the known limitations of regex-based extraction?
- How do you run the Java WAR with Maven and Tomcat?

Answer in your own words and be clear that the project is a prototype.
