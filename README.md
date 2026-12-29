# Diksha — Advanced Java Project

A beverage package compliance screening project, branded for Diksha.

The current runnable demo uses HTML, CSS and browser JavaScript, with an optional Node.js API in `server.mjs`. It does not yet include a Java Servlet/JSP backend. Keep that distinction clear in the report and viva unless the Java backend is added.

## What it does

1. Captures or uploads a beverage label photo.
2. Reads text in the browser with OCR. Tesseract.js loads from its public CDN on the first image scan.
3. Extracts package declarations and applies the beverage rule set.
4. Shows PASS, FAIL or REVIEW with evidence, then creates a printable report.

## Run it

Open PowerShell in this folder and run:

    & 'C:\Users\acer\.cache\codex-runtimes\codex-primary-runtime\dependencies\node\bin\node.exe' .\server.mjs

Then open http://127.0.0.1:4173.

## Try the demo

Choose **Use demo can**, then **Extract & assess**. For a real package check, photograph the physical can's back or side so MRP, dates, maker details and consumer-care details are visible. If OCR struggles, paste the readable text into the fallback box.

## Beverage reference library

- **Coca-Cola Original:** India can formats, nutrition, ingredients and caffeine reference data.
- **Monster Energy Zero Ultra (White Monster):** flavour, energy, total-sugar and caffeine reference data, plus the project pack references: 300 ml / MRP Rs. 125 and 500 ml / MRP Rs. 300.

These profiles are reference data, not compliance verdicts. Check the physical package for net quantity, MRP, tax wording, maker/importer, dates, consumer-care details and country of origin where relevant.

## Package declaration editor

For Monster White, selecting a pack loads reference values:

- 300 ml / MRP Rs. 125 / calculated reference Rs. 0.42 per ml
- 500 ml / MRP Rs. 300 / calculated reference Rs. 0.60 per ml

Confirm the printed quantity and MRP on the actual can, then copy the manufacturer/packer, address, packing date, best-before, and consumer-care details. The calculated unit sale price is a suggestion; the rules check that the declaration appears in the package text.

## Product references

- https://www.coca-cola.com/in/en/brands/coca-cola/products-coca-cola
- https://www.monsterenergy.com/en-in/energy-drinks/monster-ultra/zero-ultra/

The API has no UI-specific state. A mobile app can call the same POST /api/analyze endpoint with OCR text plus package context.

Diksha is an educational screening aid, not an official enforcement decision or legal opinion.
