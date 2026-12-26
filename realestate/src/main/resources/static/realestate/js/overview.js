/**
 * @file 房屋總覽頁（realestate/index.html）。
 *
 * 載入時呼叫兩支 API：
 * - `GET /api/properties/summary` → 上方 KPI 卡片
 * - `GET /api/properties` → 房產占比圖、房產列表（同一份資料，只讀一次）
 *
 * 需要先載入：ECharts、util/chart.js、util/dom.js、util/format.js。
 */

/**
 * 讀取房屋總覽，填入上方 3 張 KPI 卡片。
 *
 * 沒有房產時，後端回傳金額 0、`ltvPercent` 為 `null`，貸款成數顯示「—」。
 */
async function loadSummary() {
  // 用 fetch 請求 /api/properties/summary，用 await 等回應
  const response = await fetch("/api/properties/summary");

  // 用 await 把回應轉成 JSON
  const summary = await response.json();

  // 把 summary 裡的 totalPrice、count、remainingPrincipal、ltvPercent、equity 填入對應的 HTML 元素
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

/**
 * 讀取目前使用者的房產列表，交給占比圖和列表畫出來。
 *
 * 兩個畫面用同一份資料，只呼叫一次 API。
 * 之後新增房產（步驟 6）後，重新呼叫這個函式就能更新畫面。
 */
async function loadPropertyBriefs() {
  const response = await fetch("/api/properties");
  const briefs = await response.json();

  renderShareChart(briefs);
  renderPropertyBriefList(briefs);
}

/**
 * 畫出房產占比圖（ECharts 堆疊長條）。
 *
 * - 依總價由大到小排序（複製一份，不改變 `briefs` 原本的順序）
 * - 占比 ＝ 這間的總價 ÷ 全部總價 × 100，前端計算
 * - 顏色：第一段 `--c-prin`，其餘依 UI 規範 `CAT`；每次畫圖時重新讀取，深色模式才會正確
 * - 圖例：名稱｜百分比；tooltip：名稱、金額｜百分比
 * - 點擊某一段 → 前往那一間的明細頁
 *
 * 沒有房產時，隱藏圖表、顯示「尚無房產，點右上角新增」。
 * 重複呼叫時沿用同一張圖表，點擊事件也不會重複。
 *
 * @param {Array<object>} briefs `GET /api/properties` 回傳的房產列表
 */
function renderShareChart(briefs) {
  const chartEl = document.getElementById("shareChart");
  const emptyEl = document.getElementById("shareEmpty");

  if (briefs.length === 0) {
    chartEl.classList.add("d-none"); // 隱藏圖表
    emptyEl.classList.remove("d-none"); // 顯示提示
    return; // 提早結束，後面的排序、畫圖不用執行
  }

  // 顯示圖表、隱藏提示（之後新增房產、重新載入時，要恢復成有圖的狀態）
  chartEl.classList.remove("d-none");
  emptyEl.classList.add("d-none");

  // 1. 依總價由大到小排序（先複製一份，不要改到 briefs 的順序)
  const sortedBriefs = [...briefs].sort((a, b) => b.totalPrice - a.totalPrice);

  // 2. 算出全部的總價
  const sumOfTotalPrice = sortedBriefs.reduce(
    (sum, brief) => sum + brief.totalPrice,
    0,
  );

  // 3. 計算每一間房產的佔比
  const shares = sortedBriefs.map((brief) => ({
    name: brief.name,
    totalPrice: brief.totalPrice,
    shareOfEach: (brief.totalPrice / sumOfTotalPrice) * 100,
    id: brief.id,
  }));

  // 4. 準備 series：每間一個
  const series = shares.map((share) => ({
    name: share.name,
    type: "bar",
    stack: "total",
    data: [share.shareOfEach],
    barWidth: 8,
    emphasis: { focus: "series" },
  }));

  // 5. 建立圖表、設定 option
  const chart = echarts.getInstanceByDom(chartEl) || echarts.init(chartEl);
  const colors = [cssVar("--c-prin"), CAT[1], CAT[2], CAT[3], CAT[4]];

  const option = {
    color: colors,
    tooltip: {
      trigger: "item",
      formatter: (params) => {
        const share = shares.find((s) => s.name === params.seriesName);

        // 回傳 圓點＋名稱、換行、金額｜百分比
        return `${params.marker}${share.name}<br>${formatFull(share.totalPrice)}｜${formatPercent(share.shareOfEach)}`;
      },
    },
    grid: { left: 0, right: 0, top: 0, height: 16 },
    xAxis: { type: "value", max: 100, show: false },
    yAxis: { type: "category", data: [""], show: false },
    legend: {
      bottom: 0,
      left: 0,
      icon: "circle",
      formatter: (name) => {
        const share = shares.find((s) => s.name === name);
        return `${share.name}｜${formatPercent(share.shareOfEach)}`;
      },
    },
    series: series,
  };

  chart.setOption(option);

  // 點擊某一段 → 前往那一間的明細頁
  chart.off("click");
  chart.on("click", (params) => {
    const share = shares[params.seriesIndex];
    goToDetail(share.id);
  });
}

/**
 * 畫出房產列表，每間房產一列。
 *
 * - 沒有房貸：房貸餘額、還款進度顯示灰色「—」（依 `hasMortgage` 判斷）
 * - 有房貸：還款進度顯示迷你進度條＋百分比
 * - 點整列 → 前往那一間的明細頁
 *
 * 沒有房產時，顯示一列橫跨 7 欄的「尚無房產，點右上角新增」。
 *
 * @param {Array<object>} briefs `GET /api/properties` 回傳的房產列表，維持 API 的順序
 */
function renderPropertyBriefList(briefs) {
  // 找到 tbody（id="propertyList"），先清空子節點
  const tbody = document.getElementById("propertyList");
  tbody.replaceChildren();

  // 無房產：建立row -> 顯示提示(跨欄置中) -> 加入tbody -> return後結束function
  if (briefs.length === 0) {
    const tr = document.createElement("tr"); // 建立一個row
    const td = addCell(
      tr,
      "尚無房產，點右上角新增",
      "text-secondary text-center py-3",
    );
    td.colSpan = 7; // 橫跨 7 欄
    tbody.append(tr);
    return; // 提早結束，後面程序不用執行
  }

  //  有房產：迴圈（建立 tr → 建立 7 個 td 並填入資料 → 把 tr 加進 tbody）
  for (const brief of briefs) {
    const tr = document.createElement("tr"); // 建立一個row

    // 放入td：名稱
    addCell(tr, brief.name);

    // 放入td：地區
    addCell(tr, brief.city + brief.district);

    // 放入td：總價
    addCell(tr, formatFull(brief.totalPrice), "text-end");

    // 放入td：房貸餘額
    if (brief.hasMortgage) {
      addCell(tr, formatFull(brief.remainingPrincipal), "text-end");
    } else {
      addCell(tr, "—", "text-end text-secondary");
    }

    // 放入td：淨值
    addCell(tr, formatFull(brief.equity), "text-end");

    // 放入td：房貸還款進度
    const progressTd = addCell(tr, "", "text-end");

    if (brief.hasMortgage) {
      // 建立進度條+進度%的容器
      const progressBox = document.createElement("div");
      progressBox.className =
        "d-flex align-items-center justify-content-end gap-2";

      progressTd.append(progressBox);

      // 建立進度條（已包括軌道與實質進度條）
      const progressBar = createProgressBar(
        brief.paidPrincipalPercent,
        "re-progress-mini",
      );

      const progressText = document.createElement("span");
      progressText.textContent = formatPercent(brief.paidPrincipalPercent);

      progressBox.append(progressBar);
      progressBox.append(progressText);
    } else {
      progressTd.textContent = "—";
      progressTd.className = "text-end text-secondary";
    }

    // 放入td：進入個別房產明細頁面
    addCell(tr, "›", "text-end text-secondary");

    // 加上點擊事件，取得brief的房產id欄位值，帶入goToDetail，進入明細頁
    tr.addEventListener("click", () => goToDetail(brief.id));

    // 整個tr加入滑鼠停留時，游標轉換為手指（class = "cursor-pointer"）
    tr.classList.add("cursor-pointer");

    // 一個row完成後，再放入tbody
    tbody.append(tr);
  }
}

/**
 * 前往某一間房產的明細頁（`/realestate/detail.html?id=房產id`）。
 *
 * 網址格式只定義在這裡，列表和占比圖都呼叫它。
 * 明細頁在步驟 7 完成，之前會是 404。
 *
 * @param {number} id 房產 id
 */
function goToDetail(id) {
  const url = `/realestate/detail.html?id=${id}`;
  location.href = url;
}

loadSummary();
loadPropertyBriefs();

// 監聽視窗大小的改變，讓圖表重新調整，適應使用者改變視窗大小
window.addEventListener("resize", () => {
  const chart = echarts.getInstanceByDom(document.getElementById("shareChart"));
  chart?.resize();
});
