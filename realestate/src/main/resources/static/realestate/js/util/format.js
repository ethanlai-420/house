/**
 * @file 格式化工具：把後端傳來的數字轉成畫面上顯示的文字。
 *
 * 金額一律由後端算好（整數元），前端只負責顯示，不要用格式化後的結果再計算。
 */

/**
 * 金額換算成「萬」，四捨五入到整數，用在 KPI 卡片。
 *
 * 例：`30500000` → `"NT$ 3,050萬"`
 *
 * @param {number} value 金額（元）
 * @returns {string} 例如 `"NT$ 3,050萬"`
 */
function formatWan(value) {
  const amountInWan = Math.round(value / 10000).toLocaleString("zh-TW");
  return `NT$ ${amountInWan}萬`;
}

/**
 * 完整金額，加上千分位，用在列表與明細。
 *
 * 例：`12000000` → `"NT$ 12,000,000"`
 *
 * @param {number} value 金額（元）
 * @returns {string} 例如 `"NT$ 12,000,000"`
 */
function formatFull(value) {
  const amountInFormat = value.toLocaleString("zh-TW");
  return `NT$ ${amountInFormat}`;
}

/**
 * 百分比，固定顯示 1 位小數。
 *
 * 例：`13.5` → `"13.5%"`、`40` → `"40.0%"`（JSON 的 40.0 傳到 JS 會變成 40，所以要補回小數位數）
 *
 * @param {number | null} value 百分比數值，例如 13.5
 * @returns {string} 例如 `"13.5%"`；`null` 或 `undefined` 時回傳 `"—"`
 */
function formatPercent(value) {
  const percentInFormat = value != null ? `${value.toFixed(1)}%` : "—";
  return percentInFormat;
}
