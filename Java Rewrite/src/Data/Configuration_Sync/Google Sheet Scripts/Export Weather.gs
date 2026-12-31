// Weather sheet
const sheetName = 'Weather Configuration'; // Change if you rename the sheet tab.
const weatherNameRow = 1; // Row containing the weather names for all three groups.
const weatherConfigRow = 79; // Row containing the finished TEXTJOIN spawn lists.
const weatherScrapAmount = 1; // Scrap amount multiplier for all three groups.
const weatherScrapValue = 1; // Scrap value multiplier for all three groups.

// Normal weather
const normalStartColumn = 'C'; // First normal weather column.
const normalEndColumn = 'H'; // Last normal weather column.

// Modded weather
const moddedStartColumn = ''; // First standalone modded weather column. Leave both blank if unused.
const moddedEndColumn = ''; // Last standalone modded weather column.

// Combination and transitioning weather
const combinationStartColumn = 'I'; // First combination or transitioning weather column.
const combinationEndColumn = 'AB'; // Last visible weather column. Extend if the group continues.

// Output
const weatherFileName = 'weather.json'; // File created in My Drive.

function exportWeather() {
  const sheet = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(sheetName);
  if (!sheet) throw new Error('Sheet named "' + sheetName + '" was not found.');
  const weather = {
    NormalWeather: readWeatherGroup(sheet, normalStartColumn, normalEndColumn),
    ModdedWeather: readWeatherGroup(sheet, moddedStartColumn, moddedEndColumn),
    CombinationAndTransitioningWeather: readWeatherGroup(sheet, combinationStartColumn, combinationEndColumn)
  };
  const file = DriveApp.createFile(weatherFileName, JSON.stringify(weather, null, 2), MimeType.PLAIN_TEXT); // Creates the file in My Drive.
  Logger.log('Created file: ' + file.getUrl()); // Prints the link in the execution log.
}

function readWeatherGroup(sheet, startColumn, endColumn) {
  const group = Object.create(null);
  if (!startColumn && !endColumn) return group;
  if (!startColumn || !endColumn) throw new Error('Set both start and end columns for each weather group.');
  const headers = `${startColumn}${weatherNameRow}:${endColumn}${weatherNameRow}`;
  const names = sheet.getRange(headers).getDisplayValues()[0];
  const range = `${startColumn}${weatherConfigRow}:${endColumn}${weatherConfigRow}`;
  const lists = sheet.getRange(range).getDisplayValues()[0];
  names.forEach((header, index) => {
    const name = header.trim();
    const spawnChance = lists[index].trim();
    if (!name && !spawnChance) return;
    if (!name) throw new Error('Missing weather name in ' + headers);
    if (name in group) throw new Error('Duplicate weather name in ' + headers + ': ' + name);
    if (!spawnChance || spawnChance.startsWith('#')) throw new Error('Missing or invalid spawn list for ' + name + ' in ' + range);
    group[name] = { SpawnChance: spawnChance, ScrapAmount: weatherScrapAmount, ScrapValue: weatherScrapValue };
  });

  return group;
}
