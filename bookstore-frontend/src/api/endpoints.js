import { request } from "./client";

export const authApi = {
  register: (payload) => request("/api/auth/register", { method: "POST", body: payload }),
  
  login: (payload) =>
    request("/api/auth/login", { method: "POST", body: payload, ignoreUnauthorized: true }),
  logout: () => request("/api/auth/logout", { method: "POST" }),

  me: (signal) => request("/api/auth/me", { signal, ignoreUnauthorized: true }),
};

export const bookApi = {
  list: ({ page, size }, signal) => request("/api/books", { params: { page, size }, signal }),
  search: (searchTerm, signal) => request("/api/books/search", { params: { searchTerm }, signal }),
  get: (id, signal) => request(`/api/books/${encodeURIComponent(id)}`, { signal }),
};

export const cartApi = {
  get: (signal) => request("/api/cart", { signal }),
  add: (bookId, quantity) =>
    request("/api/cart/add", { method: "POST", params: { bookId, quantity } }),
  updateQuantity: (bookId, quantity) =>
    request(`/api/cart/items/${bookId}`, { method: "PATCH", params: { quantity } }),
 
  remove: (bookId) =>
    request(`/api/cart/items/${bookId}`, { method: "DELETE", params: { quantity: 1 } }),
};

export const orderApi = {
  place: (payload) => request("/api/orders", { method: "POST", body: payload }),
  get: (orderNumber, signal) => request(`/api/orders/${orderNumber}`, { signal }),
};
