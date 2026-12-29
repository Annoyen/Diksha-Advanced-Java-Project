package org.diksha.smartpack;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Extracts declarations and applies the project's educational screening rules. */
public final class ComplianceService {
    private static final Pattern QUANTITY = Pattern.compile(
            "(?:net\\s*(?:quantity|qty|vol(?:ume)?)\\s*[:\\-]?\\s*)?(\\d+(?:\\.\\d+)?)\\s*(ml|l|g|kg)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern MRP = Pattern.compile(
            "\\b(?:m\\.?\\s*r\\.?\\s*p\\.?|mrp)\\s*[:\\-]?\\s*(?:₹|rs\\.?|inr)\\s*(\\d+(?:[.,]\\d{1,2})?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern EMAIL = Pattern.compile("\\b[\\w.+-]+@[\\w.-]+\\.[a-z]{2,}\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE = Pattern.compile("\\b(?:1[38]00[\\s-]?\\d{3}[\\s-]?\\d{4}|(?:\\+91[\\s-]?)?[6-9]\\d{9}|0\\d{2,4}[\\s-]?\\d{6,8})\\b");
    private static final Pattern DATE_OR_DURATION = Pattern.compile(
            "\\b(?:\\d{1,2}[./-]\\d{2,4}|\\d{4}[./-]\\d{1,2}|(?:jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)[a-z]*\\.?\\s+\\d{2,4}|\\d{1,2}\\s+(?:jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)[a-z]*|\\d+\\s*(?:days?|months?|years?))\\b", Pattern.CASE_INSENSITIVE);

    public Map<String, Object> assess(String rawText, JsonNode context) {
        String raw = rawText == null ? "" : rawText;
        int confidence = Math.max(0, Math.min(100, context.path("confidence").asInt(0)));
        String packageKind = context.path("packageKind").asText("single");
        boolean imported = context.path("imported").asBoolean(false);
        Map<String, String> extracted = extract(raw);
        List<Map<String, Object>> findings = new ArrayList<>();
        String missingStatus = confidence < 65 ? "review" : "fail";
        String applicability = "Retail canned beverage - standard declaration path";

        Matcher quantity = QUANTITY.matcher(extracted.get("netQuantity"));
        if (quantity.find() && Double.parseDouble(quantity.group(1)) <= 10
                && (quantity.group(2).equalsIgnoreCase("ml") || quantity.group(2).equalsIgnoreCase("g"))) {
            Map<String, Object> finding = new LinkedHashMap<>();
            finding.put("id", "applicability");
            finding.put("label", "Applicability check");
            finding.put("status", "review");
            finding.put("rule", "LMPC Rules - Rule 26 exemption pathway");
            finding.put("evidence", "Detected net quantity: " + extracted.get("netQuantity"));
            finding.put("remediation", "Confirm the exemption pathway before standard label checks.");
            finding.put("note", "Packages at or below 10 g / 10 ml can need a different applicability decision.");
            findings.add(finding);
            return result("REVIEW", 0, "Potential small-package exemption", extracted, findings, confidence);
        }

        add(findings, "product", "Common or generic product name", present(extracted.get("productName")),
                "LMPC Rules, 2011 - Rule 6", extracted.get("productName"),
                "Print the common or generic name clearly on the principal display panel.", missingStatus);
        add(findings, "quantity", "Net quantity with a valid unit", present(extracted.get("netQuantity")),
                "LMPC Rules, 2011 - Rule 6", extracted.get("netQuantity"),
                "Add net quantity using a standard unit such as ml, L, g or kg.", missingStatus);
        add(findings, "mrp", "MRP declaration", present(extracted.get("mrp")),
                "LMPC Rules, 2011 - Rule 6", extracted.get("mrpLine"),
                "State MRP with a rupee value on the principal display panel.", missingStatus);
        add(findings, "tax", "MRP is inclusive of all taxes", present(extracted.get("taxWording")),
                "LMPC Rules, 2011 - Rule 6", firstNonEmpty(extracted.get("taxWording"), extracted.get("mrpLine")),
                "Add the words 'inclusive of all taxes' beside the MRP.", missingStatus);
        add(findings, "maker", "Manufacturer / packer details and address",
                !extracted.get("makerDetails").isBlank() && Boolean.parseBoolean(extracted.get("makerAddressPresent")),
                "LMPC Rules, 2011 - Rule 6", extracted.get("makerDetails"),
                "Add manufacturer, packer or importer name with a complete address.", missingStatus);
        add(findings, "date", "Month/year of manufacture or packing", hasDate(extracted.get("packingDate")),
                "LMPC Rules, 2011 - Rule 6", extracted.get("packingDate"),
                "Add a readable manufacturing or packing month and year.", missingStatus);
        add(findings, "best-before", "Food best-before / use-by declaration", hasDate(extracted.get("bestBefore")),
                "Food declaration check (LMPC Rule 6 / FSSAI-aligned)", extracted.get("bestBefore"),
                "Add a clear best-before or use-by declaration for the beverage.", missingStatus);
        boolean hasContact = !extracted.get("consumerCare").isBlank()
                && (!extracted.get("consumerPhone").isBlank() || !extracted.get("consumerEmail").isBlank());
        add(findings, "consumer", "Consumer-care contact", present(hasContact),
                "LMPC Rules, 2011 - Rule 6", extracted.get("consumerCare"),
                "Include consumer-care contact details, including a telephone number and email where available.", missingStatus);

        if ("single".equals(packageKind)) {
            String unitPrice = extracted.get("unitSalePrice");
            boolean validUnitPrice = UNIT_PRICE.matcher(unitPrice).find();
            add(findings, "unit-price", "Unit sale price", validUnitPrice,
                    "LMPC Rules - conditional unit sale price requirement", unitPrice,
                    "State unit sale price (for example, Rs. 0.42 per ml), rounded to two decimals.", missingStatus);
        } else {
            findings.add(finding("unit-price", "Unit sale price", "pass", "LMPC Rules - conditional requirement",
                    "Package marked as " + packageKind + ".", "Not evaluated for this declared package type.",
                    "Unit-sale-price treatment differs for combination, group and multi-piece packages."));
        }
        if (imported || Pattern.compile("\\bimported\\s+by\\b", Pattern.CASE_INSENSITIVE).matcher(raw).find()) {
            add(findings, "country", "Country of origin for imported package", !extracted.get("countryOfOrigin").isBlank(),
                    "LMPC Rules, 2011 - Rule 6 (imported package)", extracted.get("countryOfOrigin"),
                    "State country of origin/manufacture on the imported package.", missingStatus);
        }

        long passed = findings.stream().filter(item -> "pass".equals(item.get("status"))).count();
        long failed = findings.stream().filter(item -> "fail".equals(item.get("status"))).count();
        long reviewed = findings.stream().filter(item -> "review".equals(item.get("status"))).count();
        String status = failed > 0 ? "FAIL" : reviewed > 0 ? "REVIEW" : "PASS";
        int score = findings.isEmpty() ? 0 : (int) Math.round((passed * 100.0) / findings.size());
        return result(status, score, applicability, extracted, findings, confidence);
    }

    private static final Pattern UNIT_PRICE = Pattern.compile(
            "(?:₹|rs\\.?|inr)\\s*\\d+\\.\\d{2}\\s*(?:/|per)", Pattern.CASE_INSENSITIVE);

    private static Map<String, String> extract(String raw) {
        List<String> lines = new ArrayList<>();
        for (String line : raw.split("[\\r\\n;]+")) {
            String cleaned = line.replaceAll("\\s+", " ").trim();
            if (!cleaned.isEmpty()) lines.add(cleaned.length() > 500 ? cleaned.substring(0, 500) : cleaned);
        }
        String all = String.join(" ", lines);
        Matcher quantity = QUANTITY.matcher(all);
        Matcher mrp = MRP.matcher(all);
        String mrpLine = first(lines, Pattern.compile("\\b(?:m\\.?\\s*r\\.?\\s*p\\.?|mrp)\\b", Pattern.CASE_INSENSITIVE));
        String maker = first(lines, Pattern.compile("\\b(?:manufactured|packed|marketed|imported)\\s+by\\b", Pattern.CASE_INSENSITIVE));
        String care = first(lines, Pattern.compile("\\b(?:consumer|customer)\\s*(?:care|helpline|support)|\\b(?:tel|phone|call)\\b|[\\w.+-]+@[\\w.-]+\\.[a-z]{2,}", Pattern.CASE_INSENSITIVE));
        String phone = match(PHONE, all);
        String email = match(EMAIL, all);
        String productName = first(lines, Pattern.compile("\\b(?:product\\s*name|common\\s*name|generic\\s*name|beverage|carbonated|soft\\s*drink|juice|soda|water)\\b", Pattern.CASE_INSENSITIVE));
        if (productName.isEmpty()) productName = first(lines, Pattern.compile("[a-z]{3,}", Pattern.CASE_INSENSITIVE));
        String tax = first(lines, Pattern.compile("\\binclusive\\s+of\\s+(?:all\\s+)?tax(?:es)?\\b", Pattern.CASE_INSENSITIVE));
        String packingDate = first(lines, Pattern.compile("\\b(?:mfd|mfg|packed\\s+(?:on|date)|pkd|date\\s+of\\s+(?:manufacture|packing)|manufactur(?:ing|e)\\s*(?:date|month))\\b", Pattern.CASE_INSENSITIVE));
        String bestBefore = first(lines, Pattern.compile("\\b(?:best\\s*(?:before|by)|use\\s*by|expiry|expires?|exp\\.?)\\b", Pattern.CASE_INSENSITIVE));
        String unitPrice = first(lines, Pattern.compile("\\b(?:unit\\s*sale\\s*price|usp)\\b|(?:₹|rs\\.?|inr)\\s*\\d+(?:\\.\\d{1,2})?\\s*(?:/|per)\\s*(?:100\\s*)?(?:ml|l|g|kg)\\b", Pattern.CASE_INSENSITIVE));
        String country = first(lines, Pattern.compile("\\b(?:country\\s+of\\s+(?:origin|manufacture)|made\\s+in)\\b", Pattern.CASE_INSENSITIVE));
        boolean address = Pattern.compile("\\b(?:address|india|road|rd\\.?|street|nagar|marg|mumbai|delhi|pune|bengaluru|maharashtra|karnataka|pin(?:code)?|-\\s*\\d{6})\\b", Pattern.CASE_INSENSITIVE).matcher(maker).find();

        Map<String, String> data = new LinkedHashMap<>();
        data.put("productName", productName);
        data.put("netQuantity", quantity.find() ? quantity.group(1) + " " + quantity.group(2).toLowerCase() : "");
        data.put("mrp", mrp.find() ? "Rs. " + mrp.group(1).replace(',', '.') : "");
        data.put("mrpLine", mrpLine);
        data.put("taxWording", tax);
        data.put("makerDetails", maker);
        data.put("makerAddressPresent", Boolean.toString(address));
        data.put("packingDate", packingDate);
        data.put("bestBefore", bestBefore);
        data.put("consumerCare", care);
        data.put("consumerPhone", phone);
        data.put("consumerEmail", email);
        data.put("unitSalePrice", unitPrice);
        data.put("countryOfOrigin", country);
        String preview = all.length() > 450 ? all.substring(0, 450) : all;
        data.put("textPreview", preview);
        return data;
    }

    private static boolean hasDate(String text) {
        return DATE_OR_DURATION.matcher(text == null ? "" : text).find();
    }

    private static String match(Pattern pattern, String value) {
        Matcher matcher = pattern.matcher(value);
        return matcher.find() ? matcher.group() : "";
    }

    private static String first(List<String> lines, Pattern pattern) {
        for (String line : lines) if (pattern.matcher(line).find()) return line;
        return "";
    }

    private static String firstNonEmpty(String a, String b) {
        return a == null || a.isBlank() ? (b == null ? "" : b) : a;
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }

    private static void add(List<Map<String, Object>> findings, String id, String label, boolean ok,
                            String rule, String evidence, String remediation, String missingStatus) {
        String status = ok ? "pass" : missingStatus;
        String note = !ok && "review".equals(missingStatus)
                ? "Scan confidence is too low to confirm this declaration is absent. Retake a sharp, well-lit photo."
                : "";
        findings.add(finding(id, label, status, rule, present(evidence) ? evidence : "Not detected in supplied scan.",
                ok ? "Detected in scan." : remediation, note));
    }

    private static Map<String, Object> finding(String id, String label, String status, String rule,
                                                String evidence, String remediation, String note) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", id);
        item.put("label", label);
        item.put("status", status);
        item.put("rule", rule);
        item.put("evidence", evidence == null || evidence.isBlank() ? "Not detected in supplied scan." : evidence);
        item.put("remediation", remediation);
        item.put("note", note);
        return item;
    }

    private static Map<String, Object> result(String status, int score, String applicability,
                                               Map<String, String> extracted, List<Map<String, Object>> findings,
                                               int confidence) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("score", score);
        body.put("applicability", applicability);
        body.put("extracted", extracted);
        body.put("findings", findings);
        body.put("scanQuality", confidence);
        body.put("generatedAt", Instant.now().toString());
        return body;
    }
}
