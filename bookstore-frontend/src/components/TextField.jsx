export default function TextField({
  label,
  error,
  as: Control = "input",
  ...props
}) {
  return (
    <div className="field">
      <label>
        {label}
        <Control aria-invalid={error ? "true" : undefined} {...props} />
      </label>
      {error && <p className="field-error">{error}</p>}
    </div>
  );
}
