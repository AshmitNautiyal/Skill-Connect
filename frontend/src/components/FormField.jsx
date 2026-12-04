/** Label + input (or textarea/select) + validation message. */
export default function FormField({ label, name, error, as = 'input', children, ...inputProps }) {
  const Tag = as;
  const id = `field-${name}`;
  return (
    <div className={`form-field ${error ? 'has-error' : ''}`}>
      <label htmlFor={id}>{label}</label>
      <Tag id={id} name={name} aria-invalid={Boolean(error)} aria-describedby={error ? `${id}-error` : undefined} {...inputProps}>
        {children}
      </Tag>
      {error && (
        <small id={`${id}-error`} className="field-error">
          {error}
        </small>
      )}
    </div>
  );
}
