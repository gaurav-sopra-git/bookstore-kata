import { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";


export function useAddToCart() {
  const { user } = useAuth();
  const { addItem } = useCart();
  const navigate = useNavigate();
  const location = useLocation();
  const [busyId, setBusyId] = useState(null);
  const [feedback, setFeedback] = useState(null); // { type: "success" | "error", text }

  
  async function add(book, quantity = 1) {
    if (!user) {
      navigate("/login", { state: { from: location.pathname + location.search } });
      return;
    }
    setBusyId(book.id);
    setFeedback(null);
    try {
      await addItem(book.id, quantity);
      setFeedback({ type: "success", text: `Added “${book.title}” to your cart.` });
    } catch (error) {
      setFeedback({ type: "error", text: error.message });
    } finally {
      setBusyId(null);
    }
  }

  return { add, busyId, feedback };
}
