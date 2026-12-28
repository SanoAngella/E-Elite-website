import { Link } from "react-router-dom";
import styles from "./PageHeader.module.css";

/**
 * Compact banner used at the top of every non-home page: title over a
 * tinted background image, with an optional breadcrumb trail.
 */
export default function PageHeader({ title, subtitle, image, crumbs = [] }) {
  return (
    <div
      className={styles.header}
      style={image ? { backgroundImage: `url(${image})` } : undefined}
    >
      <div className={styles.overlay} />
      <div className={`container ${styles.content}`}>
        {crumbs.length > 0 && (
          <nav className={styles.crumbs} aria-label="Breadcrumb">
            <Link to="/">Home</Link>
            {crumbs.map((crumb, i) => (
              <span key={i}>
                <span className={styles.sep}>/</span>
                {crumb.to ? <Link to={crumb.to}>{crumb.label}</Link> : <span>{crumb.label}</span>}
              </span>
            ))}
          </nav>
        )}
        <h1>{title}</h1>
        {subtitle && <p>{subtitle}</p>}
      </div>
    </div>
  );
}
