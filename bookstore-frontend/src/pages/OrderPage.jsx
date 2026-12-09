import { useCallback } from "react";
import { Link, useParams } from "react-router-dom";
import { orderApi } from "../api/endpoints";
import Message from "../components/Message";
import { useFetch } from "../hooks/useFetch";
import { money } from "../utils";

const STATUS = {
  PENDING_PAYMENT: ["Order received", "Payment has not been completed yet."],
  PLACED: ["Order confirmed"],
  PAYMENT_FAILED: [
    "Payment failed",
    "We could not take payment for this order.",
  ],
  CANCELLED: ["Order cancelled"],
};

export default function OrderPage() {
  const { orderNumber } = useParams();
  const fetchOrder = useCallback(
    (signal) => orderApi.get(orderNumber, signal),
    [orderNumber],
  );
  const { data: order, error, loading } = useFetch(fetchOrder);

  if (loading) return <p>Loading order…</p>;
  if (error) {
    return (
      <section>
        <Message>{error.message}</Message>
        <Link to="/">Back to all books</Link>
      </section>
    );
  }

  const [heading, note] = STATUS[order.status] ?? ["Your order"];

  return (
    <section>
      <h1>{heading}</h1>
      {note && <p>{note}</p>}

      <dl className="details">
        <dt>Order number</dt>
        <dd>{order.orderNumber}</dd>
        <dt>Placed</dt>
        <dd>{new Date(order.createdAt).toLocaleString()}</dd>
        <dt>Shipping address</dt>
        <dd className="pre-line">{order.shippingAddress}</dd>
      </dl>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Book</th>
              <th>Price</th>
              <th>Quantity</th>
              <th>Total</th>
            </tr>
          </thead>
          <tbody>
            {order.items.map((item, index) => (
              <tr key={index}>
                <td>{item.bookTitle}</td>
                <td>{money(item.unitPrice)}</td>
                <td>{item.quantity}</td>
                <td>{money(item.lineTotal)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <p className="price">Total: {money(order.totalAmount)}</p>

      <Link to="/">Continue shopping</Link>
    </section>
  );
}
