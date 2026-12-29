window.SMARTPACK_BEVERAGES = [
  {
    id: "coca-cola-original",
    accent: "coke",
    brand: "Coca-Cola",
    name: "Coca-Cola Original",
    category: "Carbonated soft drink",
    label: "India reference profile",
    sourceName: "Official Coca-Cola India product page",
    sourceUrl: "https://www.coca-cola.com/in/en/brands/coca-cola/products-coca-cola",
    scanFocus: "Verify the standard LMPC panel, then check ingredient, nutrition, caffeine and vegetarian declarations on the actual can.",
    facts: [
      ["Can formats", "180 ml, 300 ml and 330 ml listed in India"],
      ["Nutrition", "44 kcal and 10.6 g total / added sugars per 100 ml"],
      ["Ingredients", "Carbonated water, sugar, acidity regulator 338, caffeine, colour 150d and natural flavours"],
      ["Caffeine", "8.7 mg / 100 g"],
    ],
    sampleText: "Product Name: Coca-Cola Original - Carbonated Beverage\nReference product facts (official India page):\nCan formats: 180 ml, 300 ml, 330 ml\nNutrition per 100 ml: Energy 44 kcal; Carbohydrates 10.9 g; Total Sugars 10.6 g; Added Sugars 10.6 g; Sodium 8.5 mg; Total Fat 0 g; Protein 0 g\nIngredients: Carbonated Water, Sugar, Acidity Regulator (338), Caffeine (8.7 mg/100 g), Colour (150d), Flavours (Natural flavoring substances)\nVegetarian product\nReference note: Scan the actual can to capture Net Quantity, MRP, inclusive-of-taxes wording, manufacturer/packer details, date declaration and consumer-care details."
  },
  {
    id: "monster-zero-ultra",
    accent: "monster",
    brand: "Monster Energy",
    name: "Zero Ultra - White Monster",
    category: "Zero-sugar energy drink",
    label: "India reference profile",
    sourceName: "Official Monster Energy India product page",
    sourceUrl: "https://www.monsterenergy.com/en-in/energy-drinks/monster-ultra/zero-ultra/",
    scanFocus: "Give the energy-drink label extra scrutiny: caffeine quantity, ingredients, nutrition, consumer caution text, plus the full LMPC declaration panel.",
    facts: [
      ["Flavour profile", "Light, refreshing citrus / lemon"],
      ["Energy", "9 kcal listed on the official India page"],
      ["Total sugars", "0 g"],
      ["Caffeine", "105 mg listed on the official India page"],
    ],
    variants: [
      { pack: "300 ml can", quantity: "300 ml", mrp: "MRP Rs. 125", mrpValue: 125 },
      { pack: "500 ml can", quantity: "500 ml", mrp: "MRP Rs. 300", mrpValue: 300 }
    ],
    variantNote: "Pack-size and MRP reference for this project. Confirm the exact MRP on the scanned can.",
    sampleText: "Product Name: Monster Energy Ultra - Zero Ultra (White Monster)\nProduct Type: Zero-sugar carbonated energy drink\nReference product facts (official India page):\nFlavour Profile: Light Refreshing Citrus, Lemon\nEnergy: 9 kcal\nTotal Sugars: 0 g\nCaffeine: 105 mg\nReference note: Scan the actual can to capture Net Quantity, MRP, inclusive-of-taxes wording, importer/manufacturer details, country of origin where applicable, date declaration, consumer-care details and the visible consumer caution text."
  }
];
