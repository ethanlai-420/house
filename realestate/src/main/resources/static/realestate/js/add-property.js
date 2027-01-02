/**
 * @file 新增房產對話框（realestate/index.html）。
 *
 * 需要先載入：util/dom.js、util/format.js、overview.js。
 */

/** 縣市 → 行政區清單，由 loadDistricts 填入。 */
let districtsByCity = {};

/** 讀取行政區資料，並填入縣市選單。 */
async function loadDistricts() {
  // TODO 1：fetch "/realestate/data/tw-districts.json"，轉成 JSON物件，存進 districtsByCity
  const response = await fetch("/realestate/data/tw-districts.json");
  districtsByCity = await response.json();

  // TODO 2：每個縣市呼叫一次 addOption，加進 id="city" 的選單
  const citySelect = document.getElementById("city");

  for (const city of Object.keys(districtsByCity)) {
    addOption(citySelect, city, city);
  }
}

/** 依目前選的縣市，重新產生行政區選單。 */
function renderDistrictOptions() {
  // TODO 3：取得目前選的縣市、行政區選單，並清空行政區選單
  const selectedCity = document.getElementById("city").value;
  const districtSelect = document.getElementById("district");
  districtSelect.replaceChildren();

  // TODO 4：沒有選縣市 → 加入「請先選擇縣市」、停用選單、提早結束
  if (selectedCity === "") {
    addOption(districtSelect, "", "請先選擇縣市");
    districtSelect.disabled = true;
    return;
  }

  // TODO 5：有選縣市 → 加入「請選擇」，再加入該縣市的每個行政區，啟用選單
  addOption(districtSelect, "", "請選擇");

  for (const district of districtsByCity[selectedCity]) {
    addOption(districtSelect, district, district);
  }

  districtSelect.disabled = false;
}

/** 扣款帳戶清單，由 loadAccounts 填入。 */
let accounts = [];

/** 讀取扣款帳戶，並填入帳戶選單；新增房產後要重新呼叫，餘額才會更新。 */
async function loadAccounts() {
  // TODO 1：fetch "/api/properties/payment-accounts"，存進 accounts
  const response = await fetch("/api/properties/payment-accounts");
  const accounts = await response.json();

  // TODO 2：找到 id="accountId" 的選單，清空，加入「請選擇」
  const accountSelect = document.getElementById("accountId");
  accountSelect.replaceChildren();
  addOption(accountSelect, "", "請選擇");

  // TODO 3：走訪 accounts，每個帳戶 addOption
  for (const account of accounts) {
    addOption(
      accountSelect,
      account.id,
      `${account.name}｜${formatFull(account.balance)}`,
    );
  }
  //         值：account.id
  //         文字：國泰世華銀行（NT$ 3,000,000）→ 用樣板字串和 formatFull(account.balance)
}

document
  .getElementById("city")
  .addEventListener("change", renderDistrictOptions);

loadDistricts();
loadAccounts();
