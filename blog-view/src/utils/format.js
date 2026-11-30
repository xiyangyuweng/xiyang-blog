export function formatNumber(value) {
  const number = Number(value);

  if (!Number.isFinite(number)) {
    return "0";
  }

  return new Intl.NumberFormat("zh-CN", {
    notation: number >= 10000 ? "compact" : "standard",
    maximumFractionDigits: 1,
  }).format(number);
}

export function daysSince(dateValue) {
  const start = new Date(`${dateValue}T00:00:00+08:00`);

  if (Number.isNaN(start.getTime())) {
    return 0;
  }

  return Math.max(
    0,
    Math.floor((Date.now() - start.getTime()) / 86_400_000) + 1,
  );
}
