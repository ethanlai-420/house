// 從網址讀 id：/realestate/detail.html?id=1 → "1"
const id = new URLSearchParams(window.location.search).get("id");

async function loadDetail() {
  // fetch `/api/properties/${id}`，再用 response.json() 取得 detail
  const response = await fetch(`/api/properties/${id}`);
  const detail = await response.json();

  renderKpi(detail);
  renderBasicInfo(detail);
  renderPriceRows(detail);
}

function renderKpi(detail) {
  // 標題：房產名稱
  document.getElementById("name").textContent = detail.name;

  // 麵包屑導航
  document.getElementById("breadcrumbName").textContent = detail.name;

  // 總價
  document.getElementById("totalPrice").textContent = formatFull(
    detail.totalPrice,
  );

  // 房貸餘額
  document.getElementById("remainingPrincipal").textContent = formatFull(
    detail.remainingPrincipal,
  );

  // 貸款成數
  document.getElementById("ltvPercent").textContent =
    `貸款成數：${formatPercent(detail.ltvPercent)}`;

  // 淨值
  document.getElementById("equity").textContent = formatFull(detail.equity);
}

function renderBasicInfo(detail) {
  // 地點
  document.getElementById("location").textContent =
    `${detail.city} | ${detail.district}`;

  // 屋齡
  document.getElementById("age").textContent = `${detail.age} 年`;

  // 坪數
  document.getElementById("ping").textContent = `${detail.ping} 坪`;
}

function addPriceRow(tbody, label, value) {
  // 建立 tr
  const tr = document.createElement("tr");

  // 用 addCell 加兩格，第二格的 class 是 "text-end"
  addCell(tr, label); // 左邊：傳進來什麼標題就放什麼
  addCell(tr, value, "text-end"); // 右邊：傳進來什麼數值就放什麼

  // 把 tr 放進 tbody
  tbody.append(tr);
}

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
    `${downPaymentPercent}｜${formatFull(price.downPayment)}`,
  );
  addPriceRow(
    tbody,
    "房貸金額",
    `${loanAmountPercent}｜${formatFull(price.loanAmount)}`,
  );

  if (detail.hasMortgage) {
    // 有房貸才有的列
    addPriceRow(tbody, "房貸年利率", formatPercent(price.annualRate));
    addPriceRow(
      tbody,
      "房貸期數",
      `${price.years} 年｜${mortgage.totalPeriods} 期`,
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

loadDetail();
