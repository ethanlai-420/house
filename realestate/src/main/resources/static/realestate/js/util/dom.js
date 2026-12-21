/**
 * DOM 工具：建立、操作頁面元素。
 */

/**
 * 建立一個儲存格（td），放進指定的列（tr）。
 *
 * 文字用 textContent 設定，不會被當成 HTML 解析。
 *
 * 例：
 *   addCell(tr, "板橋溫馨三房");
 *   addCell(tr, "NT$ 12,000,000", "text-end");
 *   const td = addCell(tr, "13.5%", "text-end");  // 之後可以再放進度條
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
