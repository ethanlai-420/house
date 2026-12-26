/**
 * @file 圖表工具：給 ECharts 用的共用函式與顏色。
 */

/**
 * 讀取 CSS 變數的實際值。ECharts 用 canvas 畫圖，看不懂 `var(--xxx)`，要先轉成色碼。
 *
 * 例：`cssVar("--c-prin")` → `"#2b5f9e"`（深色模式為 `"#6e9fd6"`）
 *
 * 會隨深淺色模式改變，所以要在畫圖時才呼叫，不要存成常數。
 *
 * @param {string} name CSS 變數名稱，含 `--`，例如 `"--c-prin"`
 * @returns {string} 色碼；變數不存在時是空字串
 */
function cssVar(name) {
  return getComputedStyle(document.documentElement)
    .getPropertyValue(name)
    .trim();
}

/**
 * UI 規範的分類色（三個模組共用），依序使用。
 * 模組 C 的占比圖第一色改用 `--c-prin`，其餘從 `CAT[1]` 開始。
 */
const CAT = ["#1a7a4a", "#7a8fa8", "#b0aca6", "#9a8a6a", "#c8c4bc"];
