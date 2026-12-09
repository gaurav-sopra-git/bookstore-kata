import { createContext, useContext, useEffect, useState } from "react";
import { cartApi } from "../api/endpoints";
import { useAuth } from "./AuthContext";

const CartContext = createContext(null);

export function CartProvider({ children }) {
  const { user } = useAuth();
  const email = user?.email;
  const [cart, setCart] = useState(null); // null = not loaded (or signed out)
  const [error, setError] = useState("");

  useEffect(() => {
    setError("");
    if (!email) {
      setCart(null);
      return undefined;
    }
    const controller = new AbortController();
    cartApi.get(controller.signal).then(setCart, (err) => {
      if (err.name !== "AbortError") setError(err.message);
    });
    return () => controller.abort();
  }, [email]);

  const value = {
    cart,
    error,
    refresh: () =>
      cartApi
        .get()
        .then(setCart)
        .catch(() => {}),
    addItem: (bookId, quantity) => cartApi.add(bookId, quantity).then(setCart),
    updateQuantity: (bookId, quantity) =>
      cartApi.updateQuantity(bookId, quantity).then(setCart),
    removeItem: (bookId) => cartApi.remove(bookId).then(setCart),
  };

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export const useCart = () => useContext(CartContext);
