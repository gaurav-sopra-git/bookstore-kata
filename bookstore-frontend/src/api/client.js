

export class ApiError extends Error {
  constructor(status, message, fieldErrors = {}) {
    super(message);
    this.status = status; // 0 = the server could not be reached
    this.fieldErrors = fieldErrors; 
  }
}

let onUnauthorized = null;
export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler;
}

let csrf = null;
export function resetCsrf() {
  csrf = null;
}

async function send(url, init) {
  try {
    return await fetch(url, { credentials: "include", ...init });
  } catch (error) {
    if (error.name === "AbortError") throw error; 
    throw new ApiError(0, "Cannot reach the server. Check your connection and try again.");
  }
}

async function getCsrf() {
  if (!csrf) {
    const response = await send("/api/auth/csrf");
    if (!response.ok) throw new ApiError(response.status, "Could not start a secure session.");
    csrf = await response.json(); // { headerName, token }
  }
  return csrf;
}

function toError(status, data) {
  if (data?.message) return new ApiError(status, data.message);
  const isValidation =
    status === 400 && data && !data.path && Object.values(data).every((v) => typeof v === "string");
  if (isValidation) return new ApiError(400, "Please correct the highlighted fields.", data);
  return new ApiError(status, "Something went wrong. Please try again.");
}

export async function request(path, { method = "GET", body, params, signal, ignoreUnauthorized } = {}) {
  const url = path + (params ? `?${new URLSearchParams(params)}` : "");
  const changesData = method !== "GET";

  for (let attempt = 0; attempt < 2; attempt++) {
    const headers = { Accept: "application/json" };
    if (body !== undefined) headers["Content-Type"] = "application/json";
    if (changesData) {
      const { headerName, token } = await getCsrf();
      headers[headerName] = token;
    }

    const response = await send(url, {
      method,
      headers,
      signal,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
    if (response.status === 403 && changesData && attempt === 0) {
      resetCsrf();
      continue;
    }

    const data = await response.json().catch(() => null); 
    if (response.ok) return data;
    if (response.status === 401 && !ignoreUnauthorized) onUnauthorized?.();
    throw toError(response.status, data);
  }
}
