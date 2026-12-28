import styles from "./Spinner.module.css";

export default function Spinner({ className = "" }) {
  return <span className={`${styles.spinner} ${className}`} aria-hidden="true" />;
}
