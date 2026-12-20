async function loadSummary() {
  // TODO 1：用 fetch 請求 /api/properties/summary，用 await 等回應
  const response = await fetch("/api/properties/summary");
  console.log(response);

  // TODO 2：用 await 把回應轉成 JSON
  const summary = await response.json();

  // TODO 3：用 console.log 印出結果
  console.log(summary);

  // TODO 4：把 data 裡的 totalPrice、count、remainingPrincipal、ltvPercent、equity 填入對應的 HTML 元素
  const totalPrice = formatWan(summary.totalPrice);
  document.getElementById("totalPrice").textContent = totalPrice;

  const count = `${summary.count}筆房產`;
  document.getElementById("count").textContent = count;

  const remainingPrincipal = formatWan(summary.remainingPrincipal);
  document.getElementById("remainingPrincipal").textContent =
    remainingPrincipal;

  const ltvPercent = formatPercent(summary.ltvPercent);
  document.getElementById("ltvPercent").textContent = `貸款成數：${ltvPercent}`;

  const equity = formatWan(summary.equity);
  document.getElementById("equity").textContent = equity;
}

async function loadPropertyBriefs() {
  const response = await fetch("/api/properties");
  const briefs = await response.json();

  // TODO 找到 tbody（id="propertyList"），先清空子節點（底下的表格row）
  const tbody = document.getElementById("propertyList");
  tbody.replaceChildren();

  //  迴圈：建立 tr → 建立 7 個 td 並填入資料 → 把 tr 加進 tbody
  for (const brief of briefs) {
    const tr = document.createElement("tr"); // 建立一個row

    // 放入td：名稱
    const nameTd = document.createElement("td");
    nameTd.textContent = brief.name;
    tr.append(nameTd);

    // 放入td：地區
    const regionTd = document.createElement("td");
    regionTd.textContent = brief.city + brief.district;
    tr.append(regionTd);

    // 放入td：總價
    const totalPriceTd = document.createElement("td");
    totalPriceTd.className = "text-end";
    totalPriceTd.textContent = formatFull(brief.totalPrice);
    tr.append(totalPriceTd);

    // 放入td：房貸餘額
    const remainingPrincipalTd = document.createElement("td");
    remainingPrincipalTd.className = "text-end";
    remainingPrincipalTd.textContent = formatFull(brief.remainingPrincipal);
    tr.append(remainingPrincipalTd);

    // 放入td：淨值
    const equityTd = document.createElement("td");
    equityTd.className = "text-end";
    equityTd.textContent = formatFull(brief.equity);
    tr.append(equityTd);

    // 放入td：房貸還款進度
    const paidPrincipalPercentTd = document.createElement("td");
    paidPrincipalPercentTd.className = "text-end";
    paidPrincipalPercentTd.textContent = formatPercent(
      brief.paidPrincipalPercent,
    );
    tr.append(paidPrincipalPercentTd);

    // 放入td：進入個別房產明細頁面
    const learnMoreTd = document.createElement("td");
    learnMoreTd.className = "text-end text-secondary";
    learnMoreTd.textContent = "›";
    tr.append(learnMoreTd);

    // 一個row完成後，再放入tbody
    tbody.append(tr);
  }
}

function formatWan(value) {
  const amountInWan = Math.round(value / 10000).toLocaleString("zh-TW");
  return `NT$ ${amountInWan}萬`;
}

function formatFull(value) {
  const amountInFormat = value.toLocaleString("zh-TW");
  return `NT$ ${amountInFormat}`;
}

function formatPercent(value) {
  const percentInFormat = value != null ? `${value.toFixed(1)}%` : "—";
  return percentInFormat;
}

loadSummary();
loadPropertyBriefs();
