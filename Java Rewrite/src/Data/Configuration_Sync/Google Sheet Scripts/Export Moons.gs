// Enemy sheet
const enemySheetName = 'Interior Enemy Configuration'; // Change if you rename the tab.
const startRow = 145; // First row of the moons list.
const endRow = 155; // Last moon row. Change when adding or removing moons.
const firstEnemyColumn = 'A'; // First of three columns: moon name, enemy list, risk grade.
const lastEnemyColumn = 'C'; // Last column of the three.

// Enemy power
const powerSheetName = 'Interior Enemy Risk Weights'; // Change if you rename the tab.
const firstPowerColumn = 'C'; // First risk grade column.
const lastPowerColumn = 'Q'; // Last risk grade column.
const powerGradeRow = 1; // Row containing the risk grades.
const powerRow = 41; // Row containing the enemy power for each grade.

// Scrap sheet
const scrapSheetName = 'Scrap Configuration'; // Change if you rename the tab.
const firstScrapColumn = 'C'; // Sheet column containing the first grade (D-).
const lastScrapColumn = 'Q'; // Sheet column containing the last grade (S+).
const gradeRow = 1; // Row of risk grade headers.
const scrapRow = 42; // Row of scrap lists. Change when adding or removing scrap moves the lists.

// Output and spreadsheet menu
const moonFileName = 'moon_configuration.json'; // File created in My Drive.
const exportMenuName = 'Export Lists'; // Shared menu for both exports.
const moonMenuLabel = 'Export moons'; // Moon export menu item.
const weatherMenuLabel = 'Export weather'; // Weather export menu item.

function exportMoons() {
  const spreadsheet = SpreadsheetApp.getActiveSpreadsheet();
  const enemies = spreadsheet.getSheetByName(enemySheetName);
  const scrap = spreadsheet.getSheetByName(scrapSheetName);
  if (!enemies || !scrap) {
    throw new Error(`Both the ${enemySheetName} and ${scrapSheetName} sheets are required.`);
  }
  const powerSheet = spreadsheet.getSheetByName(powerSheetName);
  if (!powerSheet) throw new Error(`Sheet named "${powerSheetName}" was not found.`);
  const powerGrades = powerSheet.getRange(`${firstPowerColumn}${powerGradeRow}:${lastPowerColumn}${powerGradeRow}`).getDisplayValues()[0];
  const powerValues = powerSheet.getRange(`${firstPowerColumn}${powerRow}:${lastPowerColumn}${powerRow}`).getValues()[0];
  const powers = new Map();
  powerGrades.forEach((header, index) => {
    const grade = header.trim().toUpperCase();
    if (!grade) return;
    if (powers.has(grade)) throw new Error(`Duplicate grade ${grade} in ${powerSheetName}.`);
    const power = powerValues[index];
    if (!Number.isFinite(power)) throw new Error(`Expected numeric power for ${grade} in ${powerSheetName} row ${powerRow}.`);
    powers.set(grade, power);
  });
  const grades = scrap.getRange(`${firstScrapColumn}${gradeRow}:${lastScrapColumn}${gradeRow}`).getDisplayValues()[0];
  const lists = scrap.getRange(`${firstScrapColumn}${scrapRow}:${lastScrapColumn}${scrapRow}`).getDisplayValues()[0];
  const scrapByRisk = new Map();
  grades.forEach((header, index) => {
    const grade = header.trim().toUpperCase();
    if (!grade) return;
    if (scrapByRisk.has(grade)) throw new Error('Duplicate Scrap header: ' + grade);
    scrapByRisk.set(grade, lists[index]);
  });

  const rows = enemies.getRange(`${firstEnemyColumn}${startRow}:${lastEnemyColumn}${endRow}`).getDisplayValues();
  const moons = [];
  for (const [name, enemyList, risk] of rows) {
    const moonName = name.trim();
    if (!moonName) continue;
    const riskLevel = risk.trim().toUpperCase();
    if (!powers.has(riskLevel) || !scrapByRisk.has(riskLevel)) {
      throw new Error('Cannot match risk "' + risk + '" to power and scrap for ' + moonName);
    }
    moons.push({ moonName, enemyList, powerLevel: powers.get(riskLevel), riskLevel, scrap: scrapByRisk.get(riskLevel) });
  }

  const file = DriveApp.createFile(moonFileName, JSON.stringify(moons, null, 2), MimeType.PLAIN_TEXT); // Creates a new file at the top level of My Drive.
  Logger.log('Created file: ' + file.getUrl() + '✅'); // Prints the file link in the Apps Script execution log.
}

function onOpen() {
  SpreadsheetApp.getUi().createMenu(exportMenuName)
    .addItem(moonMenuLabel, 'exportMoons')
    .addItem(weatherMenuLabel, 'exportWeather')
    .addToUi();
}
