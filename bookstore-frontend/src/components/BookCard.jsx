import { Link } from "react-router-dom";
import { eurPrice, money } from "../utils";

export default function BookCard({ book, busy, onAdd }) {
  return (
    <li className="book-card">
      {book.imageUrl && <img src={book.imageUrl} alt="" loading="lazy" />}
      <h2>
        <Link to={`/books/${book.id}`}>{book.title}</Link>
      </h2>
      <p className="muted">{book.author}</p>
      <p>{money(eurPrice(book))}</p>
      <p className="muted">
        {book.stock > 0 ? `${book.stock} in stock` : "Out of stock"}
      </p>
      <button
        type="button"
        onClick={() => onAdd(book)}
        disabled={busy || book.stock < 1}
      >
        {busy ? "Adding…" : "Add to cart"}
      </button>
    </li>
  );
}
