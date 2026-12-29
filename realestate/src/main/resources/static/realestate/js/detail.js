/**
 * @file 各別房產頁：依網址的 `id` 讀取房產明細，顯示 KPI、基本資訊、價格資訊、下一期應繳。
 *
 * 網址：`/realestate/detail.html?id=1`
 */

const id = new URLSearchParams(window.location.search).get("id");

/**
 * 讀取房產明細並顯示整頁；找不到房產（404）時，只顯示「找不到這間房產」。
 *
 * API：`GET /api/properties/{id}`
 */
async function loadDetail() {
  // fetch `/api/properties/${id}`，再用 response.json() 取得 detail
  const response = await fetch(`/api/properties/${id}`);

  if (!response.ok) {
    // notFound 拿掉 d-none、detailContent 加上 d-none（用 classList）
    document.getElementById("notFound").classList.remove("d-none");
    document.getElementById("detailContent").classList.add("d-none");
    return; // 跳出函式，不渲染明細頁
  }

  const detail = await response.json();

  renderKpi(detail);
  renderBasicInfo(detail);
  renderPriceRows(detail);
  renderNext(detail);
}

/**
 * 顯示標題、麵包屑與三張 KPI。
 *
 * 房貸餘額與副標分三種情況：
 * - 沒有房貸：`"—"`、「無房貸」
 * - 已還清：`"NT$ 0"`、「已還清」
 * - 還在繳：房貸餘額、貸款成數
 *
 * @param {object} detail 房產明細（`GET /api/properties/{id}` 的回傳）
 */
function renderKpi(detail) {
  // 標題：房產名稱
  document.getElementById("name").textContent = detail.name;

  // 麵包屑導航
  document.getElementById("breadcrumbName").textContent = detail.name;

  // 總價
  document.getElementById("totalPrice").textContent = formatFull(
    detail.totalPrice,
  );

  // 房貸餘額&貸款成數：分為無房貸、已還清、仍在繳
  const balance = document.getElementById("remainingPrincipal");
  const ltv = document.getElementById("ltvPercent");

  if (!detail.hasMortgage) {
    balance.textContent = "—";
    ltv.textContent = "無房貸";
  } else if (detail.mortgage.next === null) {
    balance.textContent = formatFull(detail.remainingPrincipal);
    ltv.textContent = "已還清";
  } else {
    balance.textContent = formatFull(detail.remainingPrincipal);
    ltv.textContent = `貸款成數：${formatPercent(detail.ltvPercent)}`;
  }

  // 淨值
  document.getElementById("equity").textContent = formatFull(detail.equity);
}

/**
 * 顯示基本資訊：地點、屋齡、坪數。
 *
 * @param {object} detail 房產明細
 */
function renderBasicInfo(detail) {
  // 地點
  document.getElementById("location").textContent =
    `${detail.city} | ${detail.district}`;

  // 屋齡
  document.getElementById("age").textContent = `${detail.age} 年`;

  // 坪數
  document.getElementById("ping").textContent = `${detail.ping} 坪`;
}

/**
 * 在價格資訊表格加一列：左邊標題、右邊數值。
 *
 * @example
 * addPriceRow(tbody, "房貸年利率", "2.2%");
 *
 * @param {HTMLTableSectionElement} tbody 要放入的表格
 * @param {string} label 標題
 * @param {string} value 已經格式化的文字
 */
function addPriceRow(tbody, label, value) {
  // 建立 tr
  const tr = document.createElement("tr");

  // 用 addCell 加兩格，第二格的 class 是 "text-end"
  addCell(tr, label); // 左邊：傳進來什麼標題就放什麼
  addCell(tr, value, "text-end"); // 右邊：傳進來什麼數值就放什麼

  // 把 tr 放進 tbody
  tbody.append(tr);
}

/**
 * 顯示價格資訊表格。
 *
 * 自備款、房貸金額、房屋總價每間都有；年利率、期數等列只有有房貸時才顯示。
 *
 * @param {object} detail 房產明細
 */
function renderPriceRows(detail) {
  const { price, mortgage, totalPrice } = detail;
  const tbody = document.getElementById("priceRows");
  tbody.replaceChildren(); // 先清空，避免重複

  // 自備款、貸款金額（每間都有）
  const downPaymentPercent = formatPercent(
    (price.downPayment / totalPrice) * 100,
  ); // 自備款比例
  const loanAmountPercent = formatPercent(
    (price.loanAmount / totalPrice) * 100,
  ); // 房貸比例

  addPriceRow(
    tbody,
    "自備款",
    `${downPaymentPercent} ｜ ${formatFull(price.downPayment)}`,
  );
  addPriceRow(
    tbody,
    "房貸金額",
    `${loanAmountPercent} ｜ ${formatFull(price.loanAmount)}`,
  );

  if (detail.hasMortgage) {
    // 有房貸才有的列
    addPriceRow(tbody, "房貸年利率", formatPercent(price.annualRate));
    addPriceRow(
      tbody,
      "房貸期數",
      `${price.years} 年 ｜ ${mortgage.totalPeriods} 期`,
    );
    addPriceRow(tbody, "貸款開始日期", price.startDate.replaceAll("-", " / "));
    addPriceRow(
      tbody,
      "每月應繳",
      `${formatFull(mortgage.monthlyPayment)} / 月`,
    );
    addPriceRow(
      tbody,
      "已繳期數",
      `${mortgage.paidPeriods} / ${mortgage.totalPeriods} 期`,
    );
  }

  // 房屋總價
  addPriceRow(tbody, "房屋總價", formatFull(totalPrice));
}

/**
 * 顯示下一期應繳：第幾期、金額、本金與利息的比例。
 *
 * - 沒有房貸：不顯示這張卡片
 * - 已還清：顯示「已還清」，不顯示圖例與長條
 *
 * @param {object} detail 房產明細
 */
function renderNext(detail) {
  if (!detail.hasMortgage) return; // 沒有房貸：卡片維持隱藏

  // 拿掉 nextCard 的 d-none
  document.getElementById("nextCard").classList.remove("d-none");

  const next = detail.mortgage.next;

  if (next === null) {
    // nextPayment 顯示「已還清」，並隱藏 nextBar
    document.getElementById("nextPayment").textContent = "已繳清";
    document.getElementById("nextBar").classList.add("d-none");
    return;
  }

  // 填 nextPeriod、nextPayment、nextBreakdown
  document.getElementById("nextPeriod").textContent = `第 ${next.period} 期`;
  document.getElementById("nextPayment").textContent =
    `${formatFull(next.payment)}`;

  // 算本金、利息各佔 next.payment 的百分比，設定兩段長條的寬度
  const nextPrincipalBar = document.getElementById("nextPrincipalBar");
  const nextInterestBar = document.getElementById("nextInterestBar");

  // 算百分比
  const principalPercent = (next.principal / next.payment) * 100;
  const interestPercent = (next.interest / next.payment) * 100;

  // 設定寬度
  nextPrincipalBar.style.width = `${principalPercent}%`;
  nextInterestBar.style.width = `${interestPercent}%`;

  // 建立比例長條圖的圖例
  document.getElementById("nextPrincipal").textContent =
    `${next.principal.toLocaleString("zh-TW")}（${formatPercent(principalPercent)}）`;

  document.getElementById("nextInterest").textContent =
    `${next.interest.toLocaleString("zh-TW")}（${formatPercent(interestPercent)}）`;
}

loadDetail();
