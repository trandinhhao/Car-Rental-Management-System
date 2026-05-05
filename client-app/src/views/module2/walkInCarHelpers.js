/** Backend lưu biển số không có dấu chấm; UI hiển thị có dấu chấm (DD phần số cuối). */
export function normalizeLicensePlate(value) {
  return String(value ?? "").replaceAll(".", "").trim();
}

export function formatLicensePlateForDisplay(value) {
  const raw = normalizeLicensePlate(value);
  const parts = raw.split("-");
  if (parts.length !== 2) return raw;
  const [prefix, digits] = parts;
  if (!digits || digits.length <= 2) return raw;
  return `${prefix}-${digits.slice(0, -2)}.${digits.slice(-2)}`;
}

export function mapWalkInCarRow(c) {
  const raw = normalizeLicensePlate(c.licensePlate);
  return {
    id: c.id,
    carName: c.carName,
    licensePlate: formatLicensePlateForDisplay(raw),
    licensePlateRaw: raw,
    brand: c.brand,
    seatCount: c.seatCount,
    pricePerDay: c.pricePerDay != null ? Number(c.pricePerDay) : 0,
    categoryId: c.category?.id,
    categoryName: c.category?.categoryName ?? "—",
    status: c.status,
  };
}
