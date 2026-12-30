async function loadSchedule(id) {
  // TODO 1：fetch `/api/properties/${id}/schedule`，取得 schedule
  const response = await fetch(`/api/properties/${id}/schedule`);

  // （!response.ok 就 return，卡片維持隱藏）
  if (!response.ok) return;

  // 將response轉換成json
  const schedule = await response.json();

  // 要先顯示卡片，再畫圖
  document.getElementById("scheduleCard").classList.remove("d-none");
  renderScheduleChart(schedule);
}

function renderScheduleChart(schedule) {
  const el = document.getElementById("scheduleChart");
  const chart = echarts.getInstanceByDom(el) || echarts.init(el);
  const { periods } = schedule;

  chart.setOption({
    grid: { left: 56, right: 8, top: 24, bottom: 28 },
    xAxis: {
      type: "category",
      data: periods.map((p) => p.period),
    },
    yAxis: { type: "value" },
    series: [
      {
        name: "本金",
        type: "bar",
        stack: "total",
        itemStyle: { color: cssVar("--c-prin") },
        data: periods.map((p) => p.principal),
      },
      // TODO 2: 利息，照本金的寫法，顏色用 --c-int
      {
        name: "利息",
        type: "bar",
        stack: "total",
        itemStyle: { color: cssVar("--c-int") },
        data: periods.map((p) => p.interest),
      },
    ],
  });

  window.addEventListener("resize", () => chart.resize());
}
