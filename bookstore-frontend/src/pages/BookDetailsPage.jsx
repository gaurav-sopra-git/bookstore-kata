import { useCallback, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { bookApi } from "../api/endpoints";
import Message from "../components/Message";
import { useAddToCart } from "../hooks/useAddToCart";
import { useFetch } from "../hooks/useFetch";
import { eurPrice, money } from "../utils";

export default function BookDetailsPage() {
  const { id } = useParams();
  const fetchBook = useCallback((signal) => bookApi.get(id, signal), [id]);
  const { data: book, error, loading } = useFetch(fetchBook);
  const { add, busyId, feedback } = useAddToCart();
  const [quantity, setQuantity] = useState("1");

  if (loading) return <p>Loading book…</p>;
  if (error) {
    return (
      <section>
        <Message>{error.message}</Message>
        <Link to="/">Back to all books</Link>
      </section>
    );
  }

  const unavailable = busyId === book.id || book.stock < 1;

  return (
    <section>
      <Link to="/">← All books</Link>
      <div className="book-details">
        {book.imageUrl && <img src={book.imageUrl} alt="" />}
        <div>
          <h1>{book.title}</h1>
          <p className="muted">by {book.author}</p>
          <p className="price">{money(eurPrice(book))}</p>
          <p className="muted">
            {book.stock > 0 ? `${book.stock} in stock` : "Out of stock"}
          </p>
          <p>{book.description}</p>

          <form
            onSubmit={(event) => {
              event.preventDefault();
              add(book, Number(quantity));
            }}
          >
            <label>
              Quantity{" "}
              <input
                type="number"
                min="1"
                max={book.stock}
                value={quantity}
                disabled={book.stock < 1}
                onChange={(event) => setQuantity(event.target.value)}
              />
            </label>{" "}
            <button type="submit" disabled={unavailable}>
              {busyId === book.id ? "Adding…" : "Add to cart"}
            </button>
          </form>
          <Message type={feedback?.type}>{feedback?.text}</Message>
        </div>
      </div>
    </section>
  );
}
