/** ISO date prefix yyyy-MM-dd -> DD-MM-YYYY for display only. */
export function formatDateDdMmYyyy(value) {
  if (!value) return "—";
  const v = String(value);
  const m = v.match(/^(\d{4})-(\d{2})-(\d{2})/);
  if (!m) return v;
  return `${m[3]}-${m[2]}-${m[1]}`;
}
