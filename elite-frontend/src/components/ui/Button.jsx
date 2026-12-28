import { Link } from "react-router-dom";
import styles from "./Button.module.css";

/**
 * Renders a <Link> when `to` is given, an <a> when `href` is given,
 * otherwise a <button>. `variant`: "primary" | "secondary" | "ghost".
 */
export default function Button({
  variant = "primary",
  size = "md",
  to,
  href,
  icon,
  className = "",
  children,
  ...rest
}) {
  const classes = [styles.btn, styles[variant], styles[size], className]
    .filter(Boolean)
    .join(" ");

  const content = (
    <>
      <span>{children}</span>
      {icon}
    </>
  );

  if (to) {
    return (
      <Link to={to} className={classes} {...rest}>
        {content}
      </Link>
    );
  }

  if (href) {
    return (
      <a href={href} className={classes} {...rest}>
        {content}
      </a>
    );
  }

  return (
    <button className={classes} {...rest}>
      {content}
    </button>
  );
}
