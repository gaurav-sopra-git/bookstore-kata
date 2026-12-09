import { Link, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";

export default function Layout() {
  const { user, logout } = useAuth();
  const { cart } = useCart();
  const navigate = useNavigate();

  async function handleSignOut() {
    await logout().catch(() => {}); // clear session
    navigate("/");
  }

  return (
    <>
      <header className="site-header">
        <Link to="/" className="brand">
          Bookworm
        </Link>
        <nav>
          <Link to="/">Books</Link>
          {user ? (
            <>
              <Link to="/cart">Cart ({cart?.totalItems ?? 0})</Link>
              <span className="muted">{user.name}</span>
              <button
                type="button"
                className="link-button"
                onClick={handleSignOut}
              >
                Sign out
              </button>
            </>
          ) : (
            <>
              <Link to="/login">Sign in</Link>
              <Link to="/register">Register</Link>
            </>
          )}
        </nav>
      </header>
      <main>
        <Outlet />
      </main>
    </>
  );
}
