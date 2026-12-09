import { useState } from "react";
import { Link, Navigate, useLocation } from "react-router-dom";
import Message from "../components/Message";
import TextField from "../components/TextField";
import { useAuth } from "../context/AuthContext";

export default function AuthPage({ mode }) {
  const isLogin = mode === "login";
  const { user, login, register } = useAuth();
  const location = useLocation();
  const from = location.state?.from ?? "/";
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to={from} replace />;

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    const values = Object.fromEntries(new FormData(event.target));
    try {
      await (isLogin ? login(values) : register(values));
    } catch (err) {
      setError(err);
      setBusy(false);
    }
  }

  const fieldError = (name) => error?.fieldErrors[name];

  return (
    <section className="form-page">
      <h1>{isLogin ? "Sign in" : "Create account"}</h1>
      {location.state?.from && <p className="muted">Sign in to continue.</p>}

      <form onSubmit={handleSubmit}>
        {!isLogin && (
          <TextField
            label="Name"
            name="name"
            autoComplete="name"
            error={fieldError("name")}
          />
        )}
        <TextField
          label="Email"
          name="email"
          type="email"
          autoComplete="email"
          error={fieldError("email")}
        />
        <TextField
          label="Password"
          name="password"
          type="password"
          autoComplete={isLogin ? "current-password" : "new-password"}
          error={fieldError("password")}
        />
        <Message>{error?.message}</Message>
        <button type="submit" disabled={busy}>
          {busy ? "Please wait…" : isLogin ? "Sign in" : "Create account"}
        </button>
      </form>

      <p>
        {isLogin ? (
          <>
            New here? <Link to="/register">Create an account</Link>
          </>
        ) : (
          <>
            Already registered? <Link to="/login">Sign in</Link>
          </>
        )}
      </p>
    </section>
  );
}
