import { useCallback } from "react";
import { useSearchParams } from "react-router-dom";
import { bookApi } from "../api/endpoints";
import BookCard from "../components/BookCard";
import Message from "../components/Message";
import { useAddToCart } from "../hooks/useAddToCart";
import { useFetch } from "../hooks/useFetch";

const PAGE_SIZE = 15;

export default function HomePage() {
  // The search term and page live in the URL, so Back and shared links work.
  const [params, setParams] = useSearchParams();
  const query = params.get("q") ?? "";
  const page = Number(params.get("page")) || 0;
  const { add, busyId, feedback } = useAddToCart();

  const fetchBooks = useCallback(
    async (signal) => {
      if (query) return { books: await bookApi.search(query, signal) };
      const result = await bookApi.list({ page, size: PAGE_SIZE }, signal);
      return { books: result.content, totalPages: result.totalPages };
    },
    [query, page],
  );
  const { data, error, loading } = useFetch(fetchBooks);

  function handleSearch(event) {
    event.preventDefault();
    const term = new FormData(event.target).get("q").trim();
    setParams(term ? { q: term } : {});
  }

  const goToPage = (number) => setParams(number > 0 ? { page: number } : {});

  return (
    <section>
      <h1>Books</h1>

      <form className="search" role="search" onSubmit={handleSearch}>
        <input
          key={query}
          name="q"
          type="search"
          defaultValue={query}
          maxLength={100}
          placeholder="Search by title or author"
          aria-label="Search by title or author"
        />
        <button type="submit">Search</button>
        {query && (
          <button type="button" onClick={() => setParams({})}>
            Clear
          </button>
        )}
      </form>

      <Message type={feedback?.type}>{feedback?.text}</Message>
      {loading && <p>Loading books…</p>}
      <Message>{error?.message}</Message>
      {data?.books.length === 0 && <p>No books found.</p>}

      <ul className="book-grid">
        {data?.books.map((book) => (
          <BookCard
            key={book.id}
            book={book}
            busy={busyId === book.id}
            onAdd={add}
          />
        ))}
      </ul>

      {data?.totalPages > 1 && (
        <nav className="pagination">
          <button
            type="button"
            onClick={() => goToPage(page - 1)}
            disabled={page === 0}
          >
            Previous
          </button>
          <span>
            Page {page + 1} of {data.totalPages}
          </span>
          <button
            type="button"
            onClick={() => goToPage(page + 1)}
            disabled={page + 1 >= data.totalPages}
          >
            Next
          </button>
        </nav>
      )}
    </section>
  );
}
