// Thin wrapper around fetch for the bookstore API.
// - sends the session cookie (credentials: "include")
// - adds the CSRF header to every state-changing request
// - turns every failure into an ApiError with a readable message

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "";

const NETWORK_MESSAGE = "Cannot reach the server. Check your connection and try again.";
const FALLBACK_MESSAGES = {
  400: "The request was not valid.",
  401: "Please sign in to continue.",
  403: "You are not allowed to do that.",
  404: "We could not find what you were looking for.",
  409: "That conflicts with existing data.",
};

export class ApiError extends Error {
  constructor(status, message, fieldErrors = {}) {
    super(message);
    this.name = "ApiError";
    this.status = status; // 0 means the server could not be reached
    this.fieldErrors = fieldErrors; // { fieldName: message } from bean validation
  }
}

// Called when a request (other than a login check) comes back 401,
// so the app can drop its signed-in state.
let onUnauthorized = null;
export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler;
}

// The backend keeps the CSRF token in the session, so we fetch it once and reuse it.
let csrf = null;
export function resetCsrf() {
  csrf = null;
}

async function send(url, init) {
  try {
    return await fetch(url, { credentials: "include", ...init });
  } catch (error) {
    if (error.name === "AbortError") throw error; // callers ignore aborted requests
    throw new ApiError(0, NETWORK_MESSAGE);
  }
}

async function getCsrf() {
  if (csrf) return csrf;
  const response = await send(`${API_BASE}/api/auth/csrf`, {
    headers: { Accept: "application/json" },
  });
  if (!response.ok) {
    throw new ApiError(response.status, "Could not start a secure session. Please try again.");
  }
  const { headerName, token } = await response.json();
  csrf = { headerName, token };
  return csrf;
}

async function readBody(response) {
  const text = await response.text();
  if (!text) return null; // 201 / 204 responses have no body
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}

// The backend answers errors in two shapes:
//   { "message": "..." }                      business / not-found / auth errors
//   { "fieldName": "message", ... }           bean validation errors (400)
function toApiError(status, body) {
  if (body && typeof body === "object") {
    if (typeof body.message === "string" && body.message) {
      return new ApiError(status, body.message);
    }
    const isValidation =
      status === 400 && !("path" in body) && Object.values(body).every((v) => typeof v === "string");
    if (isValidation) {
      return new ApiError(400, "Please correct the highlighted fields.", body);
    }
  }
  const message =
    status >= 500
      ? "Something went wrong on the server. Please try again."
      : FALLBACK_MESSAGES[status] ?? `Request failed (${status}).`;
  return new ApiError(status, message);
}

export async function request( 
  path,
  { method = "GET",
    body,
    params,
    signal,
    ignoreUnauthorized = false
  } = {},
) {
  const query = params ? `?${new URLSearchParams(params)}` : "";
  const url = `${API_BASE}${path}${query}`;
  const isUnsafe = method !== "GET";

  // Two attempts at most: a 403 on the first try usually means a stale CSRF token.
  for (let attempt = 0; attempt < 2; attempt += 1) {
    const headers = { Accept: "application/json" };
    if (body !== undefined) headers["Content-Type"] = "application/json";
    if (isUnsafe) {
      const { headerName, token } = await getCsrf();
      headers[headerName] = token;
    }

    const response = await send(url, {
      method,
      headers,
      signal,
      body: body === undefined ? undefined : JSON.stringify(body),
    });

    if (response.status === 403 && isUnsafe && attempt === 0) {
      resetCsrf();
      continue;
    }
    if (response.ok) return readBody(response);

    const error = toApiError(response.status, await readBody(response));
    if (response.status === 401 && !ignoreUnauthorized && onUnauthorized) onUnauthorized();
    throw error;
  }
}
