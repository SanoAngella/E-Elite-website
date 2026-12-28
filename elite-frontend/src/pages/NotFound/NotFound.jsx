import Button from "../../components/ui/Button";
import styles from "./NotFound.module.css";

export default function NotFound() {
  return (
    <section className={styles.section}>
      <div className={`container ${styles.inner}`}>
        <span className={styles.code}>404</span>
        <h1>Page not found</h1>
        <p>The page you&rsquo;re looking for doesn&rsquo;t exist or may have moved.</p>
        <Button to="/">Back to homepage</Button>
      </div>
    </section>
  );
}
