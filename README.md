# Diksha — Advanced Java Project

Diksha is a beverage package declaration screening prototype. It lets a user upload or capture a can label, reads visible text with browser OCR, extracts key declarations, applies a small explainable rule set, and prepares a printable evidence report.

## Get the complete project

Download and extract [Diksha-Advanced-Java-Project-Full.zip](./Diksha-Advanced-Java-Project-Full.zip). The archive contains the complete structured source tree, Java Servlet module, browser assets, and documentation. The top-level files in this GitHub repository also include the report and viva documents for quick viewing.

- [Project report](./Project-Report.md)
- [Run guide](./RUN-GUIDE.md)
- [Viva guide and questions](./Viva-Guide.md)
- [Reusable report prompt](./Report-Prompt.md)

## Fast local demo

After extracting the archive, open PowerShell in the extracted project folder and run:

```powershell
node .\server.mjs
```

Open `http://127.0.0.1:4173`, choose **Use demo can**, then select **Extract & assess**. Browser OCR uses Tesseract.js from a CDN on a real image scan. If OCR misses text, paste the visible words into the label-text box.

The live preview is available at [chalk-juniper-brook.pagey.site](https://chalk-juniper-brook.pagey.site/).

The GitHub Pages URL for this repository is [Annoyen.github.io/Diksha-Advanced-Java-Project](https://annoyen.github.io/Diksha-Advanced-Java-Project/) after the Pages workflow completes.

## Swing desktop catalog

The live page includes a download for the standalone Java Swing catalog. It presents product images and India reference information for Coca-Cola Original and Monster Energy Zero Ultra (White Monster). Use Java 17 or later to run the downloaded JAR:

```powershell
java -jar .\Diksha-Swing-Catalog.jar
```

The browser and Swing catalogs include official product facts and project pack references. Confirm MRP, quantity and declarations on the physical package before using them for a scan. Swing product images load from the official brand pages and need an internet connection.

## Java backend

The complete archive includes `java-backend/`, a Java 17 Jakarta Servlet WAR application with `POST /api/analyze` and `GET /api/health`. Copy the archive's `public/` files into the Servlet webapp, build with Maven, and deploy the WAR to Tomcat 10.1 or later. The Java API uses the same request and response contract as the optional Node demo server.

## Beverage reference data

- Coca-Cola Original has an India reference profile for product facts and pack sizes.
- Monster Energy Zero Ultra (White Monster) has project-provided references for 300 ml / Rs. 125 and 500 ml / Rs. 300. Confirm exact values on the physical can before using them as evidence.

Sources: [Coca-Cola India](https://www.coca-cola.com/in/en/brands/coca-cola/products-coca-cola) · [Monster Energy India](https://www.monsterenergy.com/en-in/energy-drinks/monster-ultra/zero-ultra/).

## Scope and limitations

The prototype checks text detection and produces educational screening results. OCR can miss, misread, or join label text. Reference product facts do not prove what is printed on a particular package. The software does not authenticate a product, validate every current legal requirement, or replace a physical inspection and qualified legal review. See the report's references for the source material used to shape the demo rules.
