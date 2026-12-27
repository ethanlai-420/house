// 從網址讀 id：/realestate/detail.html?id=1 → "1"
const id = new URLSearchParams(window.location.search).get("id");

async function loadDetail() {
  // TODO 1：fetch `/api/properties/${id}`，再用 response.json() 取得 detail
  const response = await fetch(`/api/properties/${id}`);

  const detail = await response.json();
  console.log(detail); // 確認後刪掉

  renderKpi(detail);
  renderBasicInfor(detail);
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

function renderBasicInfor(detail) {
  // 地點
  document.getElementById("location").textContent =
    `${detail.city} | ${detail.district}`;

  // 屋齡
  document.getElementById("age").textContent = `${detail.age} 年`;

  // 坪數
  document.getElementById("ping").textContent = `${detail.ping} 坪`;
}

loadDetail();
