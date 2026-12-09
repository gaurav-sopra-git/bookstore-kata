import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { orderApi } from "../api/endpoints";
import Message from "../components/Message";
import TextField from "../components/TextField";
import { useCart } from "../context/CartContext";
import { money } from "../utils";

const PROVIDERS = { STRIPE: "Stripe", PAYPAL: "PayPal" };

export default function CheckoutPage() {
  const { cart, error: loadError, refresh } = useCart();
  const navigate = useNavigate();
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const order = await orderApi.place(
        Object.fromEntries(new FormData(event.target)),
      );
      refresh(); // the cart may have changed on the server
      navigate(`/orders/${order.orderNumber}`, { replace: true });
    } catch (err) {
      setError(err);
      setBusy(false);
    }
  }

  if (!cart)
    return loadError ? (
      <Message>{loadError}</Message>
    ) : (
      <p>Loading your cart…</p>
    );

  if (cart.items.length === 0) {
    return (
      <section>
        <h1>Checkout</h1>
        <p>Your cart is empty, so there is nothing to check out.</p>
        <Link to="/">Browse books</Link>
      </section>
    );
  }

  return (
    <section>
      <h1>Checkout</h1>

      <h2>Order summary</h2>
      <ul className="summary-list">
        {cart.items.map((item) => (
          <li key={item.bookId}>
            <span>
              {item.title} × {item.quantity}
            </span>
            <span>{money(item.lineTotal)}</span>
          </li>
        ))}
      </ul>
      <p className="price">Total: {money(cart.subtotal)}</p>
      <Link to="/cart">Change your cart</Link>

      <h2>Delivery and payment</h2>
      <form onSubmit={handleSubmit}>
        <TextField
          as="textarea"
          name="shippingAddress"
          label="Shipping address"
          rows={4}
          error={error?.fieldErrors.shippingAddress}
        />
        <fieldset>
          <legend>Payment method</legend>
          {Object.entries(PROVIDERS).map(([value, label]) => (
            <label key={value} className="radio">
              <input
                type="radio"
                name="paymentProvider"
                value={value}
                defaultChecked={value === "STRIPE"}
              />
              {label}
            </label>
          ))}
        </fieldset>
        <p className="muted">
          Online payment is not connected yet, so your order is saved as
          “Pending payment”.
        </p>
        <Message>{error?.message}</Message>
        <button type="submit" disabled={busy}>
          {busy ? "Placing order…" : "Place order"}
        </button>
      </form>
    </section>
  );
}
