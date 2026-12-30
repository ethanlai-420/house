/**
 * @file 各別房產頁的「每月本金與利息」長條圖。
 *
 * 需要先載入 ECharts、`util/chart.js`（`cssVar`）、`util/dom.js`（`setElementText`）、`util/format.js`。
 */

/**
 * 讀取攤還表並顯示長條圖；讀取失敗時不顯示這張卡片。
 *
 * API：`GET /api/properties/{id}/schedule`，沒有房貸時會回 404，所以有房貸才呼叫。
 *
 * @param {string} id 房產 id
 */
async function loadSchedule(id) {
  // fetch `/api/properties/${id}/schedule`，取得 schedule
  const response = await fetch(`/api/properties/${id}/schedule`);

  if (!response.ok) return;

  // 將response轉換成json
  const schedule = await response.json();

  // 要先顯示卡片，再畫圖
  document.getElementById("scheduleCard").classList.remove("d-none");
  renderScheduleChart(schedule);
}

/**
 * 畫出每一期的本金與利息（堆疊長條）。
 *
 * - 已繳的期數實色、未繳的淡色，並標出目前期數
 * - 一開始只顯示目前期數附近，可以拖曳或用滾輪縮放
 * - 滑鼠移上去顯示該期的年月、本金、利息、房貸餘額
 *
 * @param {object} schedule 攤還表（`GET /api/properties/{id}/schedule` 的回傳）
 */
function renderScheduleChart(schedule) {
  const el = document.getElementById("scheduleChart");
  const chart = echarts.getInstanceByDom(el) || echarts.init(el);
  const { currentPeriod, totalPeriods, periods } = schedule;

  setElementText("scheduleMeta", `已繳 ${currentPeriod} / ${totalPeriods} 期`);

  // 已繳的實色、未繳的淡色
  const toBar = (p, value) => ({
    value,
    itemStyle: {
      // p.period 小於等於 currentPeriod 是 1，否則 0.4
      opacity: p.period <= currentPeriod ? 1 : 0.4,
    },
  });

  const option = {
    tooltip: {
      trigger: "axis",
      formatter: (params) => {
        const p = periods[params[0].dataIndex]; // 滑鼠所在的那一期
        const payment = p.principal + p.interest;

        // 算本金、利息各佔 payment 的百分比
        const principalPercent = (p.principal / payment) * 100;
        const interestPercent = (p.interest / payment) * 100;

        const text = [
          `第 ${p.period} 期｜${p.yearMonth.replace("-", "/")}`,
          `本金 ${formatFull(p.principal)}（${formatPercent(principalPercent)}）`,
          `利息 ${formatFull(p.interest)}（${formatPercent(interestPercent)}）`,
          `房貸餘額 ${formatFull(p.balance)}`,
        ].join("<br>");

        return text;
      },
    },
    grid: { left: 56, right: 8, top: 24, bottom: 28 },
    xAxis: {
      type: "category",
      data: periods.map((p) => p.period),
      axisLine: { show: false }, // 不畫橫軸的線
      axisTick: { show: false }, // 不畫刻度
    },
    yAxis: {
      type: "value",
      splitLine: {
        lineStyle: { type: "dashed", color: cssVar("--tblr-border-color") }, // 虛線格線，和卡片邊框同色
      },
    },
    series: [
      {
        name: "本金",
        type: "bar",
        stack: "total",
        itemStyle: { color: cssVar("--c-prin") },
        data: periods.map((p) => toBar(p, p.principal)),
        markLine: {
          silent: true, // 滑鼠移上去沒有反應，不會擋到長條的提示框
          symbol: "none", // 線的兩端不要箭頭、圓點
          lineStyle: {
            type: "dashed", // 虛線
            color: cssVar("--tblr-body-color"), // 和一般文字同色
          },
          label: {
            formatter: `目前 第 ${currentPeriod} 期`, // 線旁邊的文字
          },
          data: currentPeriod > 0 ? [{ xAxis: currentPeriod - 1 }] : [], // 畫在哪裡：橫軸的第幾格
        },
      },
      {
        name: "利息",
        type: "bar",
        stack: "total",
        itemStyle: { color: cssVar("--c-int") },
        data: periods.map((p) => toBar(p, p.interest)),
      },
    ],
    dataZoom: [
      {
        type: "inside", // 可以用滑鼠滾動縮放
        startValue: Math.max(0, currentPeriod - 60),
        endValue: Math.max(0, currentPeriod - 60) + 96,
      },
    ],
  };

  chart.setOption(option);
  window.addEventListener("resize", () => chart.resize());
}
