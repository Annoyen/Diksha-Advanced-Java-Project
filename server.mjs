import { createServer } from "node:http";
import { readFile } from "node:fs/promises";
import { existsSync } from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const root = path.dirname(fileURLToPath(import.meta.url));
const publicDir = path.join(root, "public");
const port = Number(process.env.PORT || 4173);
const typeFor = (f) => ({".html":"text/html; charset=utf-8",".css":"text/css; charset=utf-8",".js":"text/javascript; charset=utf-8",".svg":"image/svg+xml"}[path.extname(f)] || "application/octet-stream");
const clip = (s, max = 155) => String(s || "").replace(/\s+/g, " ").trim().slice(0, max);
const linesOf = (s) => String(s || "").split(/[\r\n;]+/).map((x) => clip(x, 500)).filter(Boolean);
const first = (lines, re) => lines.find((line) => re.test(line)) || "";
const present = (text, fallback = "Not detected in supplied scan.") => text ? clip(text) : fallback;
const hasDateOrDuration = (text) => /\b(?:\d{1,2}[./-]\d{2,4}|\d{4}[./-]\d{1,2}|(?:jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)[a-z]*\.?\s+\d{2,4}|\d{1,2}\s+(?:jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)[a-z]*|\d+\s*(?:days?|months?|years?))\b/i.test(text || "");

function extract(raw) {
  const lines = linesOf(raw);
  const all = lines.join(" ");
  const match = (re) => all.match(re);
  const quantity = match(/(?:net\s*(?:quantity|qty|vol(?:ume)?)\s*[:\-]?\s*)?(\d+(?:\.\d+)?)\s*(ml|l|g|kg)\b/i);
  const mrp = match(/\b(?:m\.?\s*r\.?\s*p\.?|mrp)\s*[:\-]?\s*(?:₹|rs\.?|inr)\s*(\d+(?:[.,]\d{1,2})?)/i);
  const maker = first(lines, /\b(?:manufactured|packed|marketed|imported)\s+by\b/i);
  const care = first(lines, /\b(?:consumer|customer)\s*(?:care|helpline|support)|\b(?:tel|phone|call)\b|\b[\w.+-]+@[\w.-]+\.[a-z]{2,}\b/i);
  return {
    productName: first(lines, /\b(?:product\s*name|common\s*name|generic\s*name|beverage|carbonated|soft\s*drink|juice|soda|water)\b/i) || first(lines, /[a-z]{3,}/i),
    netQuantity: quantity ? quantity[1] + " " + quantity[2].toLowerCase() : "",
    mrp: mrp ? "Rs. " + mrp[1].replace(",", ".") : "",
    mrpLine: first(lines, /\b(?:m\.?\s*r\.?\s*p\.?|mrp)\b/i),
    taxWording: first(lines, /\binclusive\s+of\s+(?:all\s+)?tax(?:es)?\b/i),
    makerDetails: maker,
    makerAddressPresent: /\b(?:address|india|road|rd\.?|street|nagar|marg|mumbai|delhi|pune|bengaluru|maharashtra|karnataka|pin(?:code)?|-\s*\d{6})\b/i.test(maker),
    packingDate: first(lines, /\b(?:mfd|mfg|packed\s+(?:on|date)|pkd|date\s+of\s+(?:manufacture|packing)|manufactur(?:ing|e)\s*(?:date|month))\b/i),
    bestBefore: first(lines, /\b(?:best\s*(?:before|by)|use\s*by|expiry|expires?|exp\.?)\b/i),
    consumerCare: care,
    consumerPhone: (match(/\b(?:1[38]00[\s-]?\d{3}[\s-]?\d{4}|(?:\+91[\s-]?)?[6-9]\d{9}|0\d{2,4}[\s-]?\d{6,8})\b/) || [""])[0],
    consumerEmail: (match(/\b[\w.+-]+@[\w.-]+\.[a-z]{2,}\b/i) || [""])[0],
    unitSalePrice: first(lines, /\b(?:unit\s*sale\s*price|usp)\b|\b(?:₹|rs\.?|inr)\s*\d+(?:\.\d{1,2})?\s*(?:\/|per)\s*(?:100\s*)?(?:ml|l|g|kg)\b/i),
    countryOfOrigin: first(lines, /\b(?:country\s+of\s+(?:origin|manufacture)|made\s+in)\b/i),
    textPreview: clip(all, 450),
  };
}

function assess(raw, context = {}) {
  const confidence = Number(context.confidence || 0);
  const packageKind = context.packageKind || "single";
  const data = extract(raw);
  const findings = [];
  const missing = confidence < 65 ? "review" : "fail";
  const add = (id, label, ok, rule, proof, fix) => findings.push({
    id, label, status: ok ? "pass" : missing, rule, evidence: present(proof),
    remediation: ok ? "Detected in scan." : fix,
    note: !ok && missing === "review" ? "Scan confidence is too low to confirm this declaration is absent. Retake a sharp, well-lit photo." : "",
  });
  const q = data.netQuantity.match(/(\d+(?:\.\d+)?)\s*(ml|l|g|kg)/i);
  if (q && Number(q[1]) <= 10 && /^(ml|g)$/i.test(q[2])) {
    return { status:"REVIEW",score:0,applicability:"Potential small-package exemption",extracted:data,scanQuality:confidence,generatedAt:new Date().toISOString(),findings:[{id:"applicability",label:"Applicability check",status:"review",rule:"LMPC Rules - Rule 26 exemption pathway",evidence:"Detected net quantity: " + data.netQuantity,remediation:"Confirm the exemption pathway before standard label checks.",note:"Packages at or below 10 g / 10 ml can need a different applicability decision."}] };
  }
  add("product","Common or generic product name",Boolean(data.productName),"LMPC Rules, 2011 - Rule 6",data.productName,"Print the common or generic name clearly on the principal display panel.");
  add("quantity","Net quantity with a valid unit",Boolean(data.netQuantity),"LMPC Rules, 2011 - Rule 6",data.netQuantity,"Add net quantity using a standard unit such as ml, L, g or kg.");
  add("mrp","MRP declaration",Boolean(data.mrp),"LMPC Rules, 2011 - Rule 6",data.mrpLine,"State MRP with a rupee value on the principal display panel.");
  add("tax","MRP is inclusive of all taxes",Boolean(data.taxWording),"LMPC Rules, 2011 - Rule 6",data.taxWording || data.mrpLine,'Add the words "inclusive of all taxes" beside the MRP.');
  add("maker","Manufacturer / packer details and address",Boolean(data.makerDetails && data.makerAddressPresent),"LMPC Rules, 2011 - Rule 6",data.makerDetails,"Add manufacturer, packer or importer name with a complete address.");
  add("date","Month/year of manufacture or packing",hasDateOrDuration(data.packingDate),"LMPC Rules, 2011 - Rule 6",data.packingDate,"Add a readable manufacturing or packing month and year.");
  add("best-before","Food best-before / use-by declaration",hasDateOrDuration(data.bestBefore),"Food declaration check (LMPC Rule 6 / FSSAI-aligned)",data.bestBefore,"Add a clear best-before or use-by declaration for the beverage.");
  add("consumer","Consumer-care contact",Boolean(data.consumerCare && (data.consumerPhone || data.consumerEmail)),"LMPC Rules, 2011 - Rule 6",data.consumerCare,"Include consumer-care contact details, including a telephone number and email where available.");
  if (packageKind === "single") {
    add("unit-price","Unit sale price",Boolean(data.unitSalePrice && /(?:₹|rs\.?|inr)\s*\d+\.\d{2}\s*(?:\/|per)/i.test(data.unitSalePrice)),"LMPC Rules - conditional unit sale price requirement",data.unitSalePrice,"State unit sale price (for example, Rs. 0.42 per ml), rounded to two decimals.");
  } else {
    findings.push({id:"unit-price",label:"Unit sale price",status:"pass",rule:"LMPC Rules - conditional requirement",evidence:"Package marked as " + packageKind + ".",remediation:"Not evaluated for this declared package type.",note:"Unit-sale-price treatment differs for combination, group and multi-piece packages."});
  }
  if (context.imported || /\bimported\s+by\b/i.test(raw)) add("country","Country of origin for imported package",Boolean(data.countryOfOrigin),"LMPC Rules, 2011 - Rule 6 (imported package)",data.countryOfOrigin,"State country of origin/manufacture on the imported package.");
  const failed = findings.filter((x) => x.status === "fail").length;
  const reviewed = findings.filter((x) => x.status === "review").length;
  const passed = findings.filter((x) => x.status === "pass").length;
  return {status:failed ? "FAIL" : reviewed ? "REVIEW" : "PASS",score:Math.round(passed / findings.length * 100),applicability:"Retail canned beverage - standard declaration path",extracted:data,findings,scanQuality:confidence,generatedAt:new Date().toISOString()};
}

function send(res, status, body, contentType = "application/json; charset=utf-8") {
  res.writeHead(status, {"Content-Type":contentType,"Cache-Control":"no-store"});
  res.end(typeof body === "string" || Buffer.isBuffer(body) ? body : JSON.stringify(body));
}
const server = createServer(async (req, res) => {
  const url = new URL(req.url, "http://" + (req.headers.host || "localhost"));
  if (req.method === "GET" && url.pathname === "/api/health") return send(res, 200, {ok:true,service:"SmartPack rule engine"});
  if (req.method === "POST" && url.pathname === "/api/analyze") {
    let body = ""; for await (const chunk of req) { body += chunk; if (body.length > 1000000) return send(res,413,{error:"Request too large."}); }
    try { const data = JSON.parse(body); return send(res,200,assess(data.ocrText || "",data.context || {})); } catch { return send(res,400,{error:"Please send a valid scan payload."}); }
  }
  if (req.method !== "GET") return send(res,405,{error:"Method not allowed."});
  let requested; try { requested = decodeURIComponent(url.pathname); } catch { return send(res,400,"Bad request","text/plain"); }
  const file = path.resolve(publicDir, requested === "/" ? "index.html" : requested.slice(1));
  if (!file.startsWith(publicDir) || !existsSync(file)) return send(res,404,"Not found","text/plain; charset=utf-8");
  try { return send(res,200,await readFile(file),typeFor(file)); } catch { return send(res,500,"Unable to load app.","text/plain; charset=utf-8"); }
});
server.listen(port,"127.0.0.1",() => console.log("SmartPack is running at http://127.0.0.1:" + port));
