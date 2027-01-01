// Weather sheet
const sheetName = 'Weather Configuration'; // Change if you rename the sheet tab.
const weatherNameRow = 1; // Row containing the weather names for all three groups.
const weatherConfigRow = 79; // Row containing the finished TEXTJOIN spawn lists.
const weatherScrapAmount = 1; // Scrap amount multiplier for all three groups.
const weatherScrapValue = 1; // Scrap value multiplier for all three groups.

// Weather group dividers
const weatherDividers = {
  NormalWeather: 'VANILLA',
  ModdedWeather: 'MODDED',
  CombinationAndTransitioningWeather: 'COMBINATIONS/TRANSITIONING'
}; // Change the labels if you rename the dividers on the sheet.

// Output
const weatherFileName = 'weathers.json'; // File created in My Drive.

function exportWeather() {
  const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(sheetName);
  if (!sheet) throw new Error('Sheet named "' + sheetName + '" was not found.');
  const width = Math.max(1, sheet.getLastColumn());
  const names = sheet.getRange(weatherNameRow, 1, 1, width).getDisplayValues()[0];
  const lists = sheet.getRange(weatherConfigRow, 1, 1, width).getDisplayValues()[0];
  const weather = {};
  const groupsByLabel = new Map();
  for (const [key, label] of Object.entries(weatherDividers)) {
    groupsByLabel.set(label.trim().toUpperCase(), key);
  }
  let group;
  names.forEach((header, index) => {
    const name = header.trim();
    const key = groupsByLabel.get(name.toUpperCase());
    if (key) {
      if (weather[key]) throw new Error('Duplicate weather divider: ' + name);
      group = Object.create(null);
      weather[key] = group;
      return;
    }
    if (!group) return; // Ignore labels such as Custom Tag before the first divider.
    const spawnChance = lists[index].trim();
    if (!name && !spawnChance) return;
    if (!name) throw new Error(`Missing weather name in row ${weatherNameRow}, column ${index + 1}.`);
    if (name in group) throw new Error('Duplicate weather name: ' + name);
    if (!spawnChance || spawnChance.startsWith('#')) throw new Error(`Missing or invalid spawn list for ${name} in row ${weatherConfigRow}.`);
    group[name] = { SpawnChance: spawnChance, ScrapAmount: weatherScrapAmount, ScrapValue: weatherScrapValue };
  });
  for (const [label, key] of groupsByLabel) {
    if (!weather[key]) throw new Error(`Missing weather divider "${label}" in row ${weatherNameRow}.`);
  }
  const file = DriveApp.createFile(weatherFileName, JSON.stringify(weather, null, 2), MimeType.PLAIN_TEXT); // Creates the file in My Drive.
  Logger.log('Created file: ' + file.getUrl()); // Prints the link in the execution log.
}

