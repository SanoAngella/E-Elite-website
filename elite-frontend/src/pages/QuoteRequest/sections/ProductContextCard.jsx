import { Link } from "react-router-dom";
import { useState } from "react";
import { IconBox, IconClose } from "../../../components/icons/Icons";
import { resolveImageUrl } from "../../../utils/resolveImageUrl";
import styles from "./ProductContextCard.module.css";

export default function ProductContextCard({ product, onClear }) {
  const [imageFailed, setImageFailed] = useState(false);
  const resolvedImageUrl = resolveImageUrl(product.imageUrl);

  return (
    <div className={styles.card}>
      <div className={styles.imageWrap}>
        {resolvedImageUrl && !imageFailed ? (
          <img
            src={resolvedImageUrl}
            alt={product.name}
            onError={() => setImageFailed(true)}
          />
        ) : (
          <IconBox />
        )}
      </div>
      <div className={styles.body}>
        <span className={styles.label}>Requesting a quote for</span>
        <Link to={`/products/${product.id}`} className={styles.name}>
          {product.name}
        </Link>
        {product.categoryName && <span className={styles.category}>{product.categoryName}</span>}
      </div>
      <button
        type="button"
        className={styles.clear}
        onClick={onClear}
        aria-label="Remove product from this request"
      >
        <IconClose />
      </button>
    </div>
  );
}
