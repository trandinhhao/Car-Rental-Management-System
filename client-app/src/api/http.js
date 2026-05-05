import { GATEWAY_BASE } from "./config.js";

async function parseError(res) {
  let text = "";
  try {
    text = await res.text();
  } catch {
    /* ignore */
  }
  // Never expose backend raw error payload directly to end users.
  let parsedMessage = "";
  if (text) {
    try {
      const data = JSON.parse(text);
      if (typeof data?.message === "string" && data.message.trim()) {
        parsedMessage = data.message.trim();
      }
    } catch {
      // ignore non-JSON payload
    }
  }

  const fallbackMessage =
    res.status >= 500
      ? "Có lỗi, vui lòng thử lại."
      : "Yêu cầu không hợp lệ, vui lòng kiểm tra lại dữ liệu.";
  throw new Error(parsedMessage || fallbackMessage);
}

export async function getJson(path, { searchParams } = {}) {
  const url = new URL(path.startsWith("http") ? path : `${GATEWAY_BASE.replace(/\/$/, "")}${path.startsWith("/") ? path : `/${path}`}`);
  if (searchParams) {
    Object.entries(searchParams).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== "") url.searchParams.set(k, String(v));
    });
  }
  const res = await fetch(url.toString(), { headers: { Accept: "application/json" } });
  if (!res.ok) await parseError(res);
  if (res.status === 204) return null;
  return res.json();
}

export async function postJson(path, body) {
  const url = path.startsWith("http") ? path : `${GATEWAY_BASE.replace(/\/$/, "")}${path.startsWith("/") ? path : `/${path}`}`;
  const res = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json", Accept: "application/json" },
    body: JSON.stringify(body),
  });
  if (!res.ok) await parseError(res);
  return res.json();
}

export async function putJson(path, body) {
  const url = path.startsWith("http") ? path : `${GATEWAY_BASE.replace(/\/$/, "")}${path.startsWith("/") ? path : `/${path}`}`;
  const res = await fetch(url, {
    method: "PUT",
    headers: { "Content-Type": "application/json", Accept: "application/json" },
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });
  if (!res.ok) await parseError(res);
  const text = await res.text();
  if (!text) return null;
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}
