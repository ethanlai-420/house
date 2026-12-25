function cssVar(name) {
  return getComputedStyle(document.documentElement)
    .getPropertyValue(name)
    .trim();
}

const CAT = ["#1a7a4a", "#7a8fa8", "#b0aca6", "#9a8a6a", "#c8c4bc"];
