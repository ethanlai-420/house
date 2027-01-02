/**
 * @file 新增房產對話框（realestate/index.html）。
 *
 * 載入時讀取兩份資料，填入下拉選單：
 * - `/realestate/data/tw-districts.json` → 縣市、鄉鎮市區（連動）
 * - `GET /api/properties/payment-accounts` → 扣款帳戶
 *
 * 需要先載入：util/dom.js、util/format.js、overview.js。
 */

/**
 * 縣市 → 行政區清單，由 `loadDistricts` 填入。
 *
 * 例：`{ "嘉義市": ["東區", "西區"], … }`
 */
let districtsByCity = {};

/**
 * 扣款帳戶清單，由 `loadAccounts` 填入。
 *
 * 例：`[{ id: 1, name: "國泰世華銀行", balance: 3000000 }, …]`
 */
let accounts = [];

/**
 * 讀取行政區資料，並填入縣市選單。
 *
 * 只在載入頁面時呼叫一次；行政區選單要等選了縣市才會產生。
 */
async function loadDistricts() {
  const response = await fetch("/realestate/data/tw-districts.json");
  districtsByCity = await response.json();

  const citySelect = document.getElementById("city");
  for (const city of Object.keys(districtsByCity)) {
    addOption(citySelect, city, city);
  }
}

/**
 * 依目前選的縣市，重新產生行政區選單。
 *
 * - 沒有選縣市：只有「請先選擇縣市」，並停用選單
 * - 有選縣市：「請選擇」＋該縣市的所有行政區
 */
function renderDistrictOptions() {
  const selectedCity = document.getElementById("city").value;
  const districtSelect = document.getElementById("district");

  // 先清空，避免留下前一個縣市的行政區
  districtSelect.replaceChildren();

  if (selectedCity === "") {
    addOption(districtSelect, "", "請先選擇縣市");
    districtSelect.disabled = true;
    return;
  }

  addOption(districtSelect, "", "請選擇");
  for (const district of districtsByCity[selectedCity]) {
    addOption(districtSelect, district, district);
  }
  districtSelect.disabled = false;
}

/**
 * 讀取扣款帳戶，並填入帳戶選單，顯示「國泰世華銀行｜NT$ 3,000,000」。
 *
 * 會先清空選單，所以可以重複呼叫；新增房產後要再呼叫一次，餘額才會更新。
 */
async function loadAccounts() {
  const response = await fetch("/api/properties/payment-accounts");
  accounts = await response.json(); // 不加 const，才會存進外面的 accounts

  const accountSelect = document.getElementById("accountId");
  accountSelect.replaceChildren();
  addOption(accountSelect, "", "請選擇");

  for (const account of accounts) {
    addOption(
      accountSelect,
      account.id,
      `${account.name}｜${formatFull(account.balance)}`,
    );
  }
}

/**
 * 讀取金額輸入框的數字。
 *
 * 例：輸入框是 `"2,400,000"` → `2400000`；空白 → `0`
 *
 * @param {string} id 輸入框的 id，例如 `"downPayment"`
 * @returns {number} 金額（元）
 */
function readAmount(id) {
  return Number(document.getElementById(id).value.replaceAll(",", ""));
}

/**
 * 金額輸入框：邊打邊加上千分位，只接受數字，最多 15 位（和資料庫的 DECIMAL(15,0) 相同）。
 *
 * 寫回新的內容後，瀏覽器會把游標移到最後，所以要記住原本的位置再放回去。
 * 記的是「游標左邊有幾個數字」，不是第幾個字，因為加了逗號後字的位置會改變。
 *
 * @param {InputEvent} event 輸入事件，由瀏覽器傳入；`event.target` 是正在輸入的輸入框
 */
function formatAmountInput(event) {
  const input = event.target;

  // 1. 記住游標左邊有幾個數字
  const digitsBeforeCursor = input.value
    .slice(0, input.selectionStart)
    .replace(/\D/g, "").length;

  // 2. 只留數字、去掉開頭多餘的 0、最多 15 位
  const digits = input.value
    .replace(/\D/g, "")
    .replace(/^0+(?=\d)/, "")
    .slice(0, 15);

  // 3. 加上千分位寫回去
  input.value = digits === "" ? "" : Number(digits).toLocaleString("zh-TW");

  // 4. 把游標放回原本的數字後面
  let position = 0;
  let count = 0;
  while (count < digitsBeforeCursor && position < input.value.length) {
    if (/\d/.test(input.value[position])) count++;
    position++;
  }
  input.setSelectionRange(position, position);
}

/**
 * 依目前輸入的金額與帳戶，更新三個地方：
 *
 * - 房屋總價 ＝ 自備款 ＋ 貸款金額（只用來顯示，不送給後端）
 * - 房貸欄位：貸款金額是 0 時隱藏
 * - 扣款提示：選了帳戶才顯示，扣款金額就是自備款
 */
function updatePriceFields() {
  const downPayment = readAmount("downPayment");
  const loanAmount = readAmount("loanAmount");

  setElementText("newTotalPrice", formatFull(downPayment + loanAmount));

  document
    .getElementById("mortgageFields")
    .classList.toggle("d-none", loanAmount === 0);

  // 選單的值是文字，要轉成數字才能和 account.id 比較；沒選帳戶時 account 是 undefined
  const accountId = Number(document.getElementById("accountId").value);
  const account = accounts.find((a) => a.id === accountId);
  const hint = account
    ? `將從${account.name}扣款 ${formatFull(downPayment)}`
    : "";
  setElementText("withdrawHint", hint);
}

// ===== 事件 =====

document
  .getElementById("city")
  .addEventListener("change", renderDistrictOptions);

// 先加千分位，再更新總價
for (const id of ["downPayment", "loanAmount"]) {
  const element = document.getElementById(id);
  element.addEventListener("input", formatAmountInput);
  element.addEventListener("input", updatePriceFields);
}

document
  .getElementById("accountId")
  .addEventListener("change", updatePriceFields);

// ===== 載入頁面時執行 =====

// 貸款開始日期不能晚於今天（台灣時間）；sv-SE 的日期格式剛好是 YYYY-MM-DD
document.getElementById("startDate").max = new Date().toLocaleDateString(
  "sv-SE",
  { timeZone: "Asia/Taipei" },
);

loadDistricts();
loadAccounts();
