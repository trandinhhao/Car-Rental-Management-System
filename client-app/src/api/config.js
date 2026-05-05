/** Base URL Spring Cloud Gateway (dev). Có thể ghi đè bằng VITE_API_BASE_URL trong .env */
export const GATEWAY_BASE =
  (typeof import.meta !== "undefined" && import.meta.env?.VITE_API_BASE_URL) || "http://localhost:8080";
