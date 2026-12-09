import { useState } from "react";
import { Link } from "react-router-dom";
import Message from "../components/Message";
import { useCart } from "../context/CartContext";
import { money } from "../utils";

export default function CartPage() {
  const { cart, error: loadError, updateQuantity, removeItem } = useCart();
  const [busyId, setBusyId] = useState(null); // the book whose request is running
  const [error, setError] = useState("");

  async function run(bookId, action) {
    setBusyId(bookId);
    setError("");
    try {
      await action();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusyId(null);
    }
  }

  if (!cart) return loadError ? <Message>{loadError}</Message> : <p>Loading your cart…</p>;

  if (cart.items.length === 0) {
    return (
      <section>
        <h1>Your cart</h1>
        <p>Your cart is empty.</p>
        <Link to="/">Browse books</Link>
      </section>
    );
  }

  return (
    <section>
      <h1>Your cart</h1>
      <Message>{error}</Message>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Book</th>
              <th>Price</th>
              <th>Quantity</th>
              <th>Total</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {cart.items.map((item) => {
              const busy = busyId === item.bookId;
              return (
                <tr key={item.bookId}>
                  <td>
                    <Link to={`/books/${item.bookId}`}>{item.title}</Link>
                    <br />
                    <span className="muted">{item.author}</span>
                  </td>
                  <td>{money(item.unitPrice)}</td>
                  <td>
                    <span className="stepper">
                      <button
                        type="button"
                        aria-label={`Decrease quantity of ${item.title}`}
                        disabled={busy || item.quantity <= 1}
                        onClick={() => run(item.bookId, () => updateQuantity(item.bookId, item.quantity - 1))}
                      >
                        −
                      </button>
                      {item.quantity}
                      <button
                        type="button"
                        aria-label={`Increase quantity of ${item.title}`}
                        disabled={busy || item.quantity >= item.stock}
                        onClick={() => run(item.bookId, () => updateQuantity(item.bookId, item.quantity + 1))}
                      >
                        +
                      </button>
                    </span>
                  </td>
                  <td>{money(item.lineTotal)}</td>
                  <td>
                    <button type="button" disabled={busy} onClick={() => run(item.bookId, () => removeItem(item.bookId))}>
                      Remove
                    </button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      <p className="price">
        Subtotal: {money(cart.subtotal)} ({cart.totalItems} items)
      </p>
      <Link to="/checkout" className="button">
        Go to checkout
      </Link>
    </section>
  );
}
