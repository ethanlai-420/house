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

document
  .getElementById("city")
  .addEventListener("change", renderDistrictOptions);
loadDistricts();
