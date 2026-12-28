import styles from "./FormField.module.css";

/**
 * Labeled form control (input/textarea/select via `as`) with an error
 * message slot. Shared by the quote request and contact forms.
 */
export default function FormField({
  as = "input",
  label,
  name,
  required,
  error,
  hint,
  className = "",
  children,
  ...rest
}) {
  const Tag = as;
  const fieldId = `field-${name}`;

  return (
    <div className={`${styles.field} ${className}`}>
      <label htmlFor={fieldId} className={styles.label}>
        {label}
        {required && <span className={styles.required}> *</span>}
      </label>
      {as === "select" ? (
        <Tag
          id={fieldId}
          name={name}
          className={`${styles.control} ${error ? styles.invalid : ""}`}
          aria-invalid={!!error}
          {...rest}
        >
          {children}
        </Tag>
      ) : (
        <Tag
          id={fieldId}
          name={name}
          className={`${styles.control} ${error ? styles.invalid : ""}`}
          aria-invalid={!!error}
          {...rest}
        />
      )}
      {hint && !error && <p className={styles.hint}>{hint}</p>}
      {error && <p className={styles.error}>{error}</p>}
    </div>
  );
}
