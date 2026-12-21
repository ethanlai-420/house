// 金額數字轉換：NT$ / 千分位 / 萬
function formatWan(value) {
  const amountInWan = Math.round(value / 10000).toLocaleString("zh-TW");
  return `NT$ ${amountInWan}萬`;
}

// 金額數字轉換：NT$ / 千分位
function formatFull(value) {
  const amountInFormat = value.toLocaleString("zh-TW");
  return `NT$ ${amountInFormat}`;
}

// 比例轉換：% / 小數點一位
function formatPercent(value) {
  const percentInFormat = value != null ? `${value.toFixed(1)}%` : "—";
  return percentInFormat;
}
