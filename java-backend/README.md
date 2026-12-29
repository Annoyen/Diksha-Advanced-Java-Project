# Java Servlet backend

This module is the Java edition of the Diksha beverage label screening prototype. It uses Jakarta Servlets for HTTP endpoints and Jackson for JSON. The browser sends OCR text and scan context to `POST /api/analyze`; Java extracts visible label declarations and returns evidence-led PASS / FAIL / REVIEW checks.

## Build and run

Requirements: JDK 17+, Maven 3.9+, and Apache Tomcat 10.1+.

1. Copy the root browser interface into the web application directory from the repository root:

   ```powershell
   Copy-Item -Path .\public\* -Destination .\java-backend\src\main\webapp\ -Recurse -Force
   ```

2. Build the WAR:

   ```powershell
   Set-Location .\java-backend
   mvn clean package
   ```

3. Copy `target\diksha-smartpack.war` to Tomcat's `webapps` directory and start Tomcat.
4. Open `http://localhost:8080/diksha-smartpack/`.
5. Check `http://localhost:8080/diksha-smartpack/api/health` for the Java service health response.

The app uses the same `/api/analyze` contract as the Node demonstration server. OCR runs in the browser; the backend receives recognized text, not the original image.

## API payload

```json
{
  "ocrText": "Product Name: Sparkle Lemon Soda\nNet Quantity: 330 ml\nMRP Rs. 40.00 (inclusive of all taxes)",
  "context": { "category": "canned_beverage", "packageKind": "single", "imported": false, "confidence": 96 }
}
```

`POST /api/analyze` responds with `status`, `score`, `applicability`, `extracted`, `findings`, `scanQuality`, and `generatedAt` fields. The project rules are educational screening logic and need qualified review before commercial or enforcement use.
