# Run guide

## Option A — quick browser demo with Node.js

1. Install Node.js 22 or later.
2. Open PowerShell in the repository folder.
3. Start the demo server:

   ```powershell
   node .\server.mjs
   ```

4. Open `http://127.0.0.1:4173`.
5. Select **Use demo can** and then **Extract & assess**. For your own can, capture the panel with the declarations in focus and good light. If OCR misses text, paste the visible words into the **Label text** box.

Stop the server with `Ctrl+C`.

## Option B — Java Servlet edition

Requirements: JDK 17+, Maven 3.9+, and Apache Tomcat 10.1+.

Run these commands from the repository root:

```powershell
Copy-Item -Path .\public\* -Destination .\java-backend\src\main\webapp\ -Recurse -Force
Set-Location .\java-backend
mvn clean package
```

Copy `target\diksha-smartpack.war` to Tomcat's `webapps` folder and start Tomcat. Open:

- App: `http://localhost:8080/diksha-smartpack/`
- Health: `http://localhost:8080/diksha-smartpack/api/health`

The Java module is the Advanced Java course backend. OCR remains in the browser; the servlet receives text and context through JSON.

## API example

Request to `POST /api/analyze`:

```json
{
  "ocrText": "Product Name: Sparkle Lemon Soda\nNet Quantity: 330 ml\nMRP Rs. 40.00 (inclusive of all taxes)\nUnit Sale Price: Rs. 0.12 per ml",
  "context": {
    "category": "canned_beverage",
    "packageKind": "single",
    "imported": false,
    "confidence": 96
  }
}
```

The response includes a top-level `status` (`PASS`, `FAIL`, or `REVIEW`), the detected fields, score, confidence, and a list of findings with evidence, rule name, and next step.

## Common issues

- **Port 4173 already used:** stop the process using the port, or set a different `PORT` before starting `server.mjs`.
- **Camera/file picker blocked:** use the upload control and select a saved photo. Camera capture requires browser permission and a secure browser context on many devices.
- **OCR script cannot load:** confirm internet access for the Tesseract.js CDN, or paste label text manually.
- **Tomcat 404 after deployment:** confirm the WAR filename is `diksha-smartpack.war`, Tomcat is running, and the URL includes `/diksha-smartpack/`.
- **Java API returns 400:** send valid JSON with `ocrText` as a string and `context` as an object.

## Demo data note

The Monster White reference pack values are project-provided: 300 ml / Rs. 125 and 500 ml / Rs. 300. Confirm them against the physical can. The app intentionally requires actual package text for the label declaration assessment.
