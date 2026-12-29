# DIKSHA
## Beverage Package Declaration Screening System
### Advanced Java Project Report

**Prepared by:** Diksha  
**Project type:** Advanced Java mini project  
**Application domain:** Beverage package label screening  
**Project version:** 1.0

> Add the college name, department, academic year, guide name, roll number, and submission date required by your institution before submitting this report.

## Abstract

Diksha is a prototype that helps a user review declarations printed on packaged beverages. The user uploads or captures a label photograph. Browser-based optical character recognition (OCR) converts visible text into a text string. A Java Servlet API accepts this string and scan context, extracts selected package fields, applies an explainable rule checklist, and returns a `PASS`, `FAIL`, or `REVIEW` result. Each check includes the detected evidence, a rule label, and a recommended next step. The interface can also print a simple report.

The prototype focuses on common package declarations such as product name, net quantity, maximum retail price (MRP), inclusive-tax wording, manufacturer or packer details, date markings, consumer-care contact, and unit sale price. It includes example beverage profiles for Coca-Cola Original and Monster Energy Zero Ultra (White Monster). These product profiles are reference information; package-specific declarations must be read from the actual can. The project demonstrates client-server communication, Java Servlets, JSON, text extraction, rule-based decision logic, and a responsive browser interface. It is an educational screening aid and is not an official legal decision system.

## 1. Introduction

Packaged beverage cans contain information that consumers and reviewers may need to find quickly. Small text, curved surfaces, glare, and varied layouts make manual review slower. Diksha demonstrates one way to assist that review: read text from a photo, identify a small set of declarations, and report what was detected with evidence.

The project's Advanced Java implementation uses a Jakarta Servlet endpoint. The browser handles the interface and OCR; the server accepts the resulting OCR text as JSON. This division keeps image processing on the client in the current MVP and makes the API reusable by another client, such as a future mobile application.

## 2. Problem statement

A user reviewing a beverage can has to locate multiple declarations across its label. A simple automated helper can reduce the effort of finding these declarations, but OCR can be imperfect and a single label photograph may not show every panel. The project therefore needs to display evidence and confidence, and use `REVIEW` when low scan confidence makes an apparent absence uncertain.

## 3. Objectives

1. Provide an interface to upload, capture, or use a sample can image.
2. Recognise text from an image in the browser and allow manual text entry as a fallback.
3. Extract selected package declarations from OCR text.
4. Apply a small, readable rule engine and return PASS, FAIL, or REVIEW.
5. Show evidence, the rule label, and a next step for each check.
6. Generate a printable summary report.
7. Implement an Advanced Java Servlet API that can also serve a mobile client.

## 4. Scope

### Included

- Packaged/canned beverage demonstration.
- Text extraction for product name, quantity, MRP, tax wording, maker details, dates, contact details, unit sale price, and country of origin when imported context is selected.
- One educational rule set with a scan-confidence threshold.
- Coca-Cola Original and Monster Energy Zero Ultra reference profiles.
- Monster White project pack references: 300 ml / Rs. 125 and 500 ml / Rs. 300, to be confirmed on the physical can.
- A Node.js local demo server and a separate Java Servlet WAR backend.

### Not included

- Product authentication or counterfeit detection.
- A complete interpretation of all current laws and exemptions.
- Guaranteed OCR accuracy for every photo, font, language, or label surface.
- A database, accounts, saved scan history, or production user management.
- An enforcement, legal, or commercial compliance certification.

## 5. Existing and proposed approach

Manual review requires a person to search the package for each declaration and record any omissions. Diksha proposes an assistive workflow: capture, OCR, extract, assess, and report. A human still checks the original package and resolves uncertain findings.

## 6. System architecture

```mermaid
flowchart LR
    U[User] --> UI[Browser UI]
    UI --> IMG[Can label photo]
    IMG --> OCR[Browser OCR]
    UI --> TXT[Manual text fallback]
    OCR --> API[POST /api/analyze]
    TXT --> API
    API --> SERVLET[Java AnalyzeServlet]
    SERVLET --> RULES[ComplianceService]
    RULES --> EXT[Field extraction]
    EXT --> CHECK[Rule checks]
    CHECK --> JSON[JSON result]
    JSON --> UI
    UI --> REPORT[Printable report]
```

### Request flow

1. The user selects an image or enters label text.
2. Tesseract.js runs in the browser for a real image. The sample demo uses a prepared sample text.
3. The browser sends OCR text and context fields as JSON to `POST /api/analyze`.
4. `AnalyzeServlet` validates the request shape and calls `ComplianceService`.
5. `ComplianceService` extracts values, evaluates checks, and creates the result object.
6. The browser renders findings and can print a report from the result.

## 7. Modules

| Module | Responsibility |
| --- | --- |
| Browser interface (`public/`) | Image input, product reference cards, text fallback, results and print report |
| Browser OCR | Reads text from a selected can image in the user's browser |
| Java `AnalyzeServlet` | Accepts JSON at `/api/analyze`, handles malformed/oversized input, returns JSON |
| Java `HealthServlet` | Returns a small health response from `/api/health` |
| `ComplianceService` | Extracts declarations, applies checks, calculates status and detection score |
| Node demo server (`server.mjs`) | Runs local static assets and an optional Node API using a matching response format |
| Beverage reference library | Shows selected known product facts and project-provided package values |

## 8. Technology stack

- **Language:** Java 17 for the Servlet backend; JavaScript for the browser interface and Node demonstration server.
- **Web API:** Jakarta Servlet 6.0.
- **JSON:** Jackson Databind.
- **Build:** Maven WAR packaging.
- **Servlet container:** Apache Tomcat 10.1 or later.
- **OCR:** Tesseract.js loaded by the browser from a CDN for real photographs.
- **Frontend:** HTML, CSS, and browser JavaScript.

## 9. Data and rule design

### Input model

```json
{
  "ocrText": "text recognised from the label",
  "context": {
    "category": "canned_beverage",
    "packageKind": "single",
    "imported": false,
    "confidence": 96
  }
}
```

### Output model

The response has `status`, `score`, `applicability`, `extracted`, `findings`, `scanQuality`, and `generatedAt`. A finding includes an identifier, label, status, rule description, evidence, remediation, and an optional note.

### Checks represented by the prototype

- Product name detected.
- Net quantity and a recognised unit detected.
- MRP and rupee amount detected.
- Inclusive-of-tax wording detected.
- Manufacturer/packer/importer line and a basic address clue detected.
- Manufacturing or packing date detected.
- Best-before or use-by declaration detected.
- Consumer-care information and a phone or email detected.
- Unit sale price detected for a single-package path.
- Country-of-origin line checked when imported context applies.
- Low-confidence scans use REVIEW for missing fields instead of claiming a definite absence.

The checks are deliberately simple string and regular-expression matches. They do not understand the full layout, legal applicability, every date format, or all package exemptions. Rule labels are educational references to the project scope; they are not legal advice.

## 10. Core algorithm

```text
receive OCR text and context
normalise line breaks and whitespace
extract known declaration patterns
if possible small-package exemption clue is found:
    return REVIEW with applicability note
for each standard declaration:
    if evidence is detected: mark PASS
    else if OCR confidence is below threshold: mark REVIEW
    else: mark FAIL
skip or adapt conditional checks using package context
calculate score = passed checks / all evaluated checks * 100
return status, extracted values, findings, score, confidence and timestamp
```

## 11. Project folder structure

```text
Diksha-Advanced-Java-Project/
├── public/
│   ├── index.html
│   ├── app.js
│   ├── rule-engine.js
│   ├── beverages.js
│   └── *.css, demo-can.svg
├── java-backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/org/diksha/smartpack/
│       │   ├── AnalyzeServlet.java
│       │   ├── HealthServlet.java
│       │   └── ComplianceService.java
│       └── webapp/WEB-INF/web.xml
├── server.mjs
├── Project-Report.md
├── Viva-Guide.md
├── Report-Prompt.md
└── RUN-GUIDE.md
```

## 12. Input and output examples

### Example input text

```text
Product Name: Sparkle Lemon Soda - Carbonated Beverage
Net Quantity: 330 ml
MRP Rs. 40.00 (inclusive of all taxes)
Unit Sale Price: Rs. 0.12 per ml
Manufactured & Packed by: Diksha Demo Foods Pvt. Ltd., Plot 12, MIDC Road, Mumbai, Maharashtra 400001, India
Mfd: 08/2026
Best Before 6 months from manufacture
Consumer Care: 1800 123 4567 | care@diksha.example
```

With high confidence this sample demonstrates the PASS path. The result depends on the actual text and the simple patterns in code; it is not a determination that a real product complies.

### Example low-confidence behavior

If a field is not detected and OCR confidence is below 65, the finding is REVIEW and explains that the scan may be too weak to confirm absence. With higher confidence, an undetected field becomes FAIL in this prototype.

## 13. Verification plan

These are recommended manual demo scenarios, not a claim that a formal test suite has been executed:

| Scenario | Expected observation |
| --- | --- |
| Demo text with all sample declarations and high confidence | PASS with extracted evidence |
| Text missing MRP at high confidence | FAIL for MRP with a next step |
| Text missing dates at low confidence | REVIEW for date findings |
| Imported context without origin text | FAIL or REVIEW for origin based on confidence |
| Non-single package type | Unit sale price is treated as a conditional check in the current prototype |
| Empty or malformed API JSON | HTTP 400 and a short error response |
| Health endpoint request | JSON response with `ok: true` |

Run through these scenarios manually before a viva or submission and replace this section with your institution's requested test evidence if required.

## 14. Limitations and future enhancements

The current OCR is client-side and depends on image quality and the OCR library being available. The extraction engine is pattern-based, so unusual formatting may be missed. The backend does not save scan records. The rules are intentionally limited and should be reviewed against current applicable regulations by a qualified person before any real-world use.

Future work could add image correction and crop controls, multilingual OCR, a review/edit screen for extracted fields, structured rule configuration, persistence with user consent, automated API tests, and a mobile client that reuses the same JSON endpoint.

## 15. Conclusion

Diksha demonstrates an end-to-end label screening workflow and a Java Servlet API for explainable results. It connects browser input, OCR, request handling, extraction, rule evaluation, and reporting in a project that can be presented in an Advanced Java viva. Its evidence and confidence notes make its prototype nature visible to the user, while the source structure leaves a clear path for a future mobile client.

## References

1. Ministry of Consumer Affairs, Government of India, [Legal Metrology (Packaged Commodities) Rules, 2011 and amendments](https://consumeraffairs.nic.in/sites/default/files/file-uploads/latestnews/LM_PCR_All_Amendements.pdf).
2. Department of Consumer Affairs, [Legal Metrology FAQs](https://consumeraffairs.nic.in/sites/default/files/file-uploads/latestnews/LM_FAQs.pdf).
3. Food Safety and Standards Authority of India, [Labelling and Display Regulations and amendments](https://fssai.gov.in/food-law/regulations/amendments/labelling-display).
4. [Official Coca-Cola India product page](https://www.coca-cola.com/in/en/brands/coca-cola/products-coca-cola).
5. [Official Monster Energy India Zero Ultra product page](https://www.monsterenergy.com/en-in/energy-drinks/monster-ultra/zero-ultra/).
6. Eclipse Foundation, [Jakarta Servlet 6.0 specification](https://jakarta.ee/specifications/servlet/6.0/).

**Important:** Legal references can change. Confirm current rules and product-specific facts before relying on them. This student prototype is not an official compliance checker.
