const $ = (selector) => document.querySelector(selector);
const imageInput = $("#imageInput");
const dropzone = $("#dropzone");
const imagePreview = $("#imagePreview");
const manualText = $("#manualText");
const analyzeButton = $("#analyzeButton");
const activeResult = $("#activeResult");
const emptyResult = $("#emptyResult");
let selectedFile = null;
let isDemoSelection = false;

const demoText = "Product Name: Sparkle Lemon Soda - Carbonated Beverage\nNet Quantity: 330 ml\nMRP Rs. 40.00 (inclusive of all taxes)\nUnit Sale Price: Rs. 0.12 per ml\nManufactured & Packed by: Diksha Demo Foods Pvt. Ltd., Plot 12, MIDC Road, Mumbai, Maharashtra 400001, India\nMfd: 08/2026\nBest Before 6 months from manufacture\nConsumer Care: 1800 123 4567 | care@diksha.example";
const escapeHTML = (value) => String(value || "").replace(/[&<>"']/g, (char) => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#039;"}[char]));

function renderBeverageLibrary() {
  const library = $("#beverageLibrary");
  const profiles = window.SMARTPACK_BEVERAGES || [];
  library.innerHTML = profiles.map((profile) => {
    const facts = profile.facts.map((fact) => `<li><span>${escapeHTML(fact[0])}</span><b>${escapeHTML(fact[1])}</b></li>`).join("");
    const variants = (profile.variants || []).map((variant) => `<span><b>${escapeHTML(variant.pack)}</b><em>${escapeHTML(variant.mrp)}</em></span>`).join("");
    const variantSection = variants ? `<section class="pack-reference"><p>Pack reference</p><div>${variants}</div><small>${escapeHTML(profile.variantNote || "Confirm pack-specific values from the scan.")}</small></section>` : "";
    return `<article class="profile-card ${profile.accent}">
      <div class="profile-top"><div class="profile-photo-frame"><img class="profile-photo" src="${escapeHTML(profile.imageUrl || "")}" alt="${escapeHTML(profile.imageAlt || profile.name)}" loading="lazy" referrerpolicy="no-referrer" onerror="this.hidden=true; this.parentElement.classList.add('photo-unavailable')"><span class="profile-photo-fallback" aria-hidden="true"><i></i></span></div><div><p>${escapeHTML(profile.brand)}</p><h3>${escapeHTML(profile.name)}</h3><small>${escapeHTML(profile.category)}</small></div></div>
      <p class="reference-label">${escapeHTML(profile.label)}</p>
      <ul>${facts}</ul>
      ${variantSection}
      <div class="profile-focus"><strong>Diksha scan focus</strong><p>${escapeHTML(profile.scanFocus)}</p></div>
      <div class="profile-actions"><button type="button" data-profile="${escapeHTML(profile.id)}">Load reference facts</button><a href="${escapeHTML(profile.sourceUrl)}" target="_blank" rel="noreferrer">Official source ↗</a></div>
    </article>`;
  }).join("");
}
$("#beverageLibrary").addEventListener("click", (event) => {
  const button = event.target.closest("[data-profile]");
  if (button) loadBeverageProfile(button.dataset.profile);
});
renderBeverageLibrary();

const declarationEditor = {
  form: $("#declarationForm"),
  profile: $("#editorProfile"),
  variant: $("#editorVariant"),
  insight: $("#variantInsight"),
  quantity: $("#editorQuantity"),
  mrp: $("#editorMrp"),
  tax: $("#editorTax"),
  packConfirmed: $("#editorPackConfirmed"),
  unitPrice: $("#editorUnitPrice"),
  maker: $("#editorMaker"),
  address: $("#editorAddress"),
  date: $("#editorDate"),
  bestBefore: $("#editorBestBefore"),
  phone: $("#editorPhone"),
  email: $("#editorEmail"),
  country: $("#editorCountry"),
  status: $("#editorStatus"),
};
const beverageProfiles = () => window.SMARTPACK_BEVERAGES || [];
const currentProfile = () => beverageProfiles().find((profile) => profile.id === declarationEditor.profile.value);

function setEditorStatus(message, kind = "") {
  declarationEditor.status.textContent = message;
  declarationEditor.status.className = kind;
}
function clearPackInputs() {
  declarationEditor.quantity.value = "";
  declarationEditor.mrp.value = "";
  declarationEditor.unitPrice.value = "";
  declarationEditor.packConfirmed.checked = false;
}
function populateEditorProfiles() {
  beverageProfiles().forEach((profile) => declarationEditor.profile.add(new Option(profile.name, profile.id)));
}
function populateEditorVariants(clearValues = true) {
  const profile = currentProfile();
  declarationEditor.variant.innerHTML = "";
  if (!profile) {
    declarationEditor.variant.add(new Option("Choose a product first", ""));
    declarationEditor.variant.disabled = true;
    declarationEditor.insight.textContent = "Choose a product and physical pack to load available reference values.";
    if (clearValues) clearPackInputs();
    return;
  }
  const variants = profile.variants || [];
  if (!variants.length) {
    declarationEditor.variant.add(new Option("Enter values from physical can", ""));
    declarationEditor.variant.disabled = true;
    declarationEditor.insight.textContent = "This product has no preloaded pack values. Copy quantity and MRP from the physical can.";
    if (clearValues) clearPackInputs();
    return;
  }
  declarationEditor.variant.add(new Option("Choose a physical pack", ""));
  variants.forEach((variant, index) => declarationEditor.variant.add(new Option(variant.pack + " · " + variant.mrp, String(index))));
  declarationEditor.variant.disabled = false;
  declarationEditor.insight.textContent = "Choose the physical pack to load the team-supplied net quantity and MRP reference.";
  if (clearValues) clearPackInputs();
}
function calculateUnitSalePrice() {
  const quantity = declarationEditor.quantity.value.trim().match(/(\d+(?:\.\d+)?)\s*(ml|l|g|kg)\b/i);
  const mrp = Number(declarationEditor.mrp.value);
  if (!quantity || !Number.isFinite(mrp) || mrp <= 0) {
    declarationEditor.unitPrice.value = "";
    return "";
  }
  const size = Number(quantity[1]);
  const unit = quantity[2].toLowerCase();
  let base = size;
  let caption = unit;
  if (unit === "ml") { base = size; caption = "ml"; }
  else if (unit === "l") { base = size; caption = "litre"; }
  else if (unit === "g") { base = size; caption = "g"; }
  else if (unit === "kg") { base = size; caption = "kg"; }
  const unitPrice = "Rs. " + (mrp / base).toFixed(2) + " per " + caption;
  declarationEditor.unitPrice.value = unitPrice;
  return unitPrice;
}
function applySelectedVariant() {
  const profile = currentProfile();
  const index = Number(declarationEditor.variant.value);
  const variant = profile && profile.variants && profile.variants[index];
  if (!variant) {
    declarationEditor.insight.textContent = "Choose a physical pack to load the team-supplied net quantity and MRP reference.";
    return;
  }
  declarationEditor.quantity.value = variant.quantity || variant.pack.replace(/\s+can$/i, "");
  declarationEditor.mrp.value = String(variant.mrpValue || "").trim();
  declarationEditor.packConfirmed.checked = false;
  const unitPrice = calculateUnitSalePrice();
  declarationEditor.insight.textContent = variant.pack + " selected: " + variant.mrp + ". Suggested unit sale price: " + unitPrice + ". Confirm each printed value on the can.";
}
function loadBeverageProfile(id) {
  const profile = beverageProfiles().find((item) => item.id === id);
  if (!profile) return;
  manualText.value = profile.sampleText;
  declarationEditor.profile.value = id;
  populateEditorVariants(true);
  $("#packageKind").value = "single";
  $("#imported").checked = false;
  setReady();
  $("#scanHint").textContent = profile.name + " reference facts loaded. Upload the actual can to verify its package-specific declarations.";
  $("#declarationEditor").scrollIntoView({behavior:"smooth", block:"center"});
}
function applyDeclarationRecord() {
  const profile = currentProfile();
  const missing = [];
  if (!profile) missing.push("product profile");
  if (!declarationEditor.quantity.value.trim()) missing.push("net quantity");
  if (!declarationEditor.mrp.value.trim()) missing.push("MRP");
  if (currentProfile() && currentProfile().variants && currentProfile().variants.length && declarationEditor.variant.value !== "" && !declarationEditor.packConfirmed.checked) missing.push("physical-can confirmation for the selected pack");
  if (!declarationEditor.tax.checked) missing.push("tax wording confirmation");
  if (!declarationEditor.unitPrice.value.trim()) missing.push("unit sale price");
  if (!declarationEditor.maker.value.trim()) missing.push("manufacturer / packer");
  if (!declarationEditor.address.value.trim()) missing.push("address");
  if (!declarationEditor.date.value.trim()) missing.push("packing date");
  if (!declarationEditor.bestBefore.value.trim()) missing.push("best-before / use-by");
  if (!declarationEditor.phone.value.trim() && !declarationEditor.email.value.trim()) missing.push("consumer-care phone or email");
  if (missing.length) {
    setEditorStatus("Add the remaining visible label details: " + missing.join(", ") + ".", "error");
    return;
  }
  const mrp = Number(declarationEditor.mrp.value).toFixed(2);
  const consumer = [declarationEditor.phone.value.trim(), declarationEditor.email.value.trim()].filter(Boolean).join(" | ");
  const declarations = [
    "Product Name: " + profile.name + " - " + profile.category,
    "Net Quantity: " + declarationEditor.quantity.value.trim(),
    "MRP Rs. " + mrp + " (inclusive of all taxes)",
    "Unit Sale Price: " + declarationEditor.unitPrice.value.trim(),
    "Manufactured & Packed by: " + declarationEditor.maker.value.trim() + ", " + declarationEditor.address.value.trim(),
    "Mfd: " + declarationEditor.date.value.trim(),
    "Best Before: " + declarationEditor.bestBefore.value.trim(),
    "Consumer Care: " + consumer,
  ];
  if (declarationEditor.country.value.trim()) {
    declarations.push("Country of Origin: " + declarationEditor.country.value.trim());
    $("#imported").checked = true;
  }
  declarations.push("", "Reference product facts:", profile.sampleText);
  manualText.value = declarations.join("\n");
  setReady();
  setEditorStatus("Declaration record added. Select Extract & assess to run the full rule check.", "success");
  document.querySelector(".scan-panel").scrollIntoView({behavior:"smooth", block:"center"});
}
declarationEditor.profile.addEventListener("change", () => populateEditorVariants(true));
declarationEditor.variant.addEventListener("change", applySelectedVariant);
declarationEditor.quantity.addEventListener("input", calculateUnitSalePrice);
declarationEditor.mrp.addEventListener("input", calculateUnitSalePrice);
declarationEditor.form.addEventListener("submit", (event) => {
  event.preventDefault();
  applyDeclarationRecord();
});
populateEditorProfiles();
populateEditorVariants(false);

function setReady() {
  analyzeButton.disabled = !(selectedFile || manualText.value.trim());
  $("#scanHint").textContent = selectedFile ? "Tip: capture the MRP and consumer-care panel in sharp, even light." : "Label text is ready. Add a photo too to show visual OCR in the demo.";
}
function showFile(file, demo = false) {
  if (!file || !file.type.startsWith("image/")) return;
  selectedFile = file;
  isDemoSelection = demo;
  const reader = new FileReader();
  reader.onload = () => { imagePreview.src = reader.result; imagePreview.hidden = false; $("#dropzoneEmpty").hidden = true; $("#replacePhoto").hidden = false; };
  reader.readAsDataURL(file);
  setReady();
}
imageInput.addEventListener("change", () => showFile(imageInput.files[0]));
manualText.addEventListener("input", setReady);
["dragenter","dragover"].forEach((event) => dropzone.addEventListener(event, (e) => { e.preventDefault(); dropzone.classList.add("dragging"); }));
["dragleave","drop"].forEach((event) => dropzone.addEventListener(event, (e) => { e.preventDefault(); dropzone.classList.remove("dragging"); }));
dropzone.addEventListener("drop", (event) => showFile(event.dataTransfer.files[0]));

$("#demoButton").addEventListener("click", async () => {
  manualText.value = demoText;
  try {
    const response = await fetch("demo-can.svg");
    const blob = await response.blob();
    showFile(new File([blob], "smartpack-demo-can.svg", {type:"image/svg+xml"}), true);
  } catch { setReady(); }
  $("#scanHint").textContent = "Demo can loaded. Select Extract & assess to show the full compliance flow.";
});

function showLoading(title, copy) {
  emptyResult.hidden = true; activeResult.hidden = false;
  activeResult.innerHTML = `<div class="loading"><span class="rings"><i></i><i></i><i></i></span><p class="eyebrow">Processing scan</p><h2>${title}</h2><p>${copy}</p></div>`;
}
async function loadTesseract() {
  if (window.Tesseract) return window.Tesseract;
  await new Promise((resolve, reject) => {
    const tag = document.createElement("script");
    tag.src = "https://cdn.jsdelivr.net/npm/tesseract.js@5/dist/tesseract.min.js";
    tag.onload = resolve; tag.onerror = reject; document.head.appendChild(tag);
  });
  return window.Tesseract;
}
async function scanImage() {
  const referenceText = manualText.value.trim();
  if (!selectedFile || isDemoSelection) return {text:referenceText,confidence:96};
  const Tesseract = await loadTesseract();
  const response = await Tesseract.recognize(selectedFile, "eng", {logger: (event) => {
    if (event.status === "recognizing text") {
      const title = activeResult.querySelector("h2");
      if (title) title.textContent = "Reading the label… " + Math.round(event.progress * 100) + "%";
    }
  }});
  return {text:[referenceText,response.data.text].filter(Boolean).join("\n"),confidence:Math.round(response.data.confidence)};
}

analyzeButton.addEventListener("click", async () => {
  analyzeButton.disabled = true;
  analyzeButton.querySelector("span").textContent = "Processing";
  try {
    showLoading(selectedFile && !manualText.value.trim() ? "Preparing image OCR..." : "Checking declarations...", "The image stays on your device; Diksha assesses extracted declarations against its demo rules.");
    const ocr = await scanImage();
    const context = {category:"canned_beverage",packageKind:$("#packageKind").value,imported:$("#imported").checked,confidence:ocr.confidence};
    let result;
    try {
      const response = await fetch("api/analyze", {method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify({ocrText:ocr.text,context})});
      if (!response.ok) throw new Error("The hosted rule API is unavailable.");
      result = await response.json();
    } catch (apiError) {
      if (!window.SmartPackRuleEngine) throw apiError;
      result = window.SmartPackRuleEngine.assess(ocr.text, context);
    }
    renderResult(result);
  } catch (error) {
    showLoading("We could not read that image.", (error.message || "Try again.") + " Paste the visible label text in the fallback box to continue the demo.");
  } finally {
    analyzeButton.querySelector("span").textContent = "Extract & assess";
    setReady();
  }
});

function renderResult(result) {
  activeResult.innerHTML = "";
  activeResult.append($("#resultTemplate").content.cloneNode(true));
  emptyResult.hidden = true; activeResult.hidden = false;
  const status = result.status.toLowerCase();
  const pill = $("#statusPill");
  pill.textContent = result.status; pill.className = status;
  $("#resultTitle").textContent = result.status === "PASS" ? "Label checks passed" : result.status === "FAIL" ? "Compliance gaps found" : "Review recommended";
  $("#resultSubline").textContent = result.applicability;
  $("#resultScore").textContent = result.score ? result.score + "% declarations detected" : "Applicability check";
  $("#confidenceText").textContent = result.scanQuality + "%";
  $("#confidenceFill").style.width = Math.max(3, result.scanQuality) + "%";
  const fields = [["Product",result.extracted.productName],["Net quantity",result.extracted.netQuantity],["MRP",result.extracted.mrp],["Packing date",result.extracted.packingDate],["Best before",result.extracted.bestBefore],["Consumer care",result.extracted.consumerPhone || result.extracted.consumerEmail || result.extracted.consumerCare]];
  $("#summaryGrid").innerHTML = fields.map(([label,value]) => `<article><span>${escapeHTML(label)}</span><b>${escapeHTML(value || "Not detected")}</b></article>`).join("");
  $("#findings").innerHTML = result.findings.map((item) => {
    const icon = item.status === "pass" ? "✓" : item.status === "fail" ? "!" : "?";
    const action = item.status === "pass" ? "" : `<p class="note"><strong>Next step:</strong> ${escapeHTML(item.remediation)}</p>`;
    const note = item.note ? `<p class="note">${escapeHTML(item.note)}</p>` : "";
    return `<article class="finding ${item.status}"><div><span class="icon">${icon}</span><b>${escapeHTML(item.label)}</b><small>${item.status}</small></div><p><strong>Evidence:</strong> ${escapeHTML(item.evidence)}<br><strong>Rule:</strong> ${escapeHTML(item.rule)}</p>${note}${action}</article>`;
  }).join("");
  $("#reportButton").addEventListener("click", () => generateReport(result));
}

function generateReport(result) {
  const report = window.open("", "_blank", "width=960,height=800");
  if (!report) return;
  const color = result.status === "PASS" ? "#067647" : result.status === "FAIL" ? "#b42318" : "#b54708";
  const rows = result.findings.map((item) => "<tr><td><b>" + escapeHTML(item.label) + "</b><br><small>" + escapeHTML(item.rule) + "</small></td><td class='" + item.status + "'>" + escapeHTML(item.status.toUpperCase()) + "</td><td>" + escapeHTML(item.evidence) + "</td><td>" + escapeHTML(item.status === "pass" ? "Detected in scan." : item.remediation) + "</td></tr>").join("");
  const cards = [["Applicability",result.applicability],["Scan confidence",result.scanQuality + "%"],["Detection score",result.score + "%"],["Product",result.extracted.productName || "Not detected"],["Net quantity",result.extracted.netQuantity || "Not detected"],["MRP",result.extracted.mrp || "Not detected"]].map((item) => "<div class='card'><span>" + escapeHTML(item[0]) + "</span><b>" + escapeHTML(item[1]) + "</b></div>").join("");
  report.document.write("<!doctype html><html><head><title>Diksha Advanced Java Project Report</title><style>body{font-family:Arial,sans-serif;color:#0c2139;margin:42px;line-height:1.45}header{border-bottom:3px solid #155eef;padding-bottom:22px;display:flex;justify-content:space-between;gap:25px}h1{margin:0;font-size:29px}.brand{color:#155eef;font-weight:bold}.tag{color:" + color + ";background:#f5f8ff;padding:7px 11px;border-radius:20px;font-weight:bold;font-size:12px;height:max-content}p{color:#52657b}.grid{display:grid;grid-template-columns:repeat(3,1fr);gap:12px;margin:25px 0}.card{border:1px solid #dbe3ed;border-radius:8px;padding:12px}.card span{display:block;color:#64748b;font-size:10px;text-transform:uppercase;letter-spacing:.06em}.card b{display:block;margin-top:5px;font-size:13px}table{border-collapse:collapse;width:100%;font-size:12px}th{background:#071d35;color:#fff;text-align:left;padding:10px}td{border:1px solid #dbe3ed;vertical-align:top;padding:10px}.pass{color:#067647;font-weight:bold}.fail{color:#b42318;font-weight:bold}.review{color:#b54708;font-weight:bold}small{color:#64748b}.footer{font-size:10px;margin-top:25px;color:#64748b}@media print{body{margin:20px}}</style></head><body><header><div><div class='brand'>DIKSHA</div><h1>Package Compliance Screening Report</h1><p>Advanced Java project · Retail canned beverage · Generated " + new Date(result.generatedAt).toLocaleString() + "</p></div><div class='tag'>" + result.status + "</div></header><section class='grid'>" + cards + "</section><h2>Evidence-led checklist</h2><table><thead><tr><th>Declaration / rule</th><th>Status</th><th>Evidence</th><th>Recommended action</th></tr></thead><tbody>" + rows + "</tbody></table><p class='footer'>Diksha is an Advanced Java course project prototype based on the Legal Metrology (Packaged Commodities) Rules, 2011. It does not replace an official inspection or legal opinion.</p><script>window.onload=function(){window.print()}<\/script></body></html>");
  report.document.close();
}
