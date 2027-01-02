/**
 * @file DOM 工具：建立、操作頁面元素。
 */

/**
 * 建立一個儲存格（td），放進指定的列（tr）。
 *
 * 文字用 `textContent` 設定，不會被當成 HTML 解析。
 *
 * @example
 * addCell(tr, "板橋溫馨三房");
 * addCell(tr, "NT$ 12,000,000", "text-end");
 * const td = addCell(tr, "", "text-end");  // 之後可以再放進度條
 *
 * @param {HTMLTableRowElement} tr 要放入的列
 * @param {string} text 顯示的文字
 * @param {string} [className=""] CSS class，可省略；多個 class 用空白分隔
 * @returns {HTMLTableCellElement} 建立好的 td，需要時可以再加入其他元素
 */
function addCell(tr, text, className = "") {
  // 1. 建立 td
  const td = document.createElement("td");

  // 2. 設 class
  td.className = className;

  // 3. 設文字
  td.textContent = text;

  // 4. 放進 tr
  tr.append(td);

  // 5. 回傳 td
  return td;
}

/**
 * 建立模組 C 的進度條（軌道＋已完成的部分），顏色用 `--c-prin-rest`（未完成）、`--c-prin`（已完成）。
 *
 * 只負責進度條本身；旁邊的文字（例如 "13.5%"）由各頁面自己排版。
 * 樣式定義在 realestate.css 的 `.re-progress`。
 *
 * @example
 * createProgressBar(13.5, "re-progress-mini");  // 列表的迷你進度條（96×4px）
 * createProgressBar(13.5);                       // 明細頁，尺寸由外層決定
 *
 * @param {number} percent 已完成的百分比**數值**，例如 13.5（不要傳 `formatPercent` 的結果）；
 *   不能是 `null`，沒有房貸時呼叫端要先判斷，不要建立進度條
 * @param {string} [className=""] 額外的 CSS class，用來調整尺寸，例如 `"re-progress-mini"`
 * @returns {HTMLDivElement} 軌道元素（`.progress`），裡面已包含 `.progress-bar`
 */
function createProgressBar(percent, className = "") {
  // 建立軌道 div：class 是 "progress re-progress" 再加上 className
  const reProgressDiv = document.createElement("div");
  reProgressDiv.className = `progress re-progress ${className}`;

  // 建立 progress-bar，設定寬度
  const progressBarDiv = document.createElement("div");
  progressBarDiv.className = "progress-bar";
  progressBarDiv.style.width = `${percent}%`;

  // 把 progress-bar 放進軌道
  reProgressDiv.append(progressBarDiv);

  // 回傳軌道
  return reProgressDiv;
}

/**
 * 設定某個元素的文字。
 *
 * @example
 * setElementText("totalPrice", "NT$ 12,000,000");
 *
 * @param {string} id 元素的 id
 * @param {string} text 要顯示的文字
 */
function setElementText(id, text) {
  document.getElementById(id).textContent = text;
}

/**
 * 在下拉選單最後加入一個選項。
 *
 * @example
 * addOption(citySelect, "新北市", "新北市");
 *
 * @param {HTMLSelectElement} select 下拉選單
 * @param {string | number} value 選項的值，送給後端用
 * @param {string} text 顯示的文字
 */
function addOption(select, value, text) {
  const option = document.createElement("option");
  option.value = value;
  option.textContent = text;
  select.append(option);
}
