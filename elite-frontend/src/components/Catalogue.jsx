import { money, canOrder } from "../cart";
import { AddToCart } from "./CartProvider";
import { Link } from "react-router-dom";
import { useState } from "react";
import {
  ChevronLeft,
  ChevronRight,
  Package,
  Truck,
  BookOpen,
} from "lucide-react";
import { resolveImageUrl } from "../utils/resolveImageUrl";
import { photo, productEnquiry } from "../catalogue";
export function Banner({ title, picture = "collection8" }) {
  return (
    <div
      className="banner"
      style={{
        backgroundImage:
          "linear-gradient(#1e395ce8,#1e395ce8),url(" + photo(picture) + ")",
      }}
    >
      <h1>{title}</h1>
    </div>
  );
}
export function Benefits() {
  return (
    <div className="benefits">
      <div className="frame row">
        <Link to="/faq#delivery">
          <Truck /> Delivery across Rwanda
        </Link>
        <Link to="/request-quote">
          <Package /> Request an equipment quote
        </Link>
        <Link to="/products">
          <BookOpen /> Browse the catalogue
        </Link>
      </div>
    </div>
  );
}
export function ProductImage({ product }) {
  const [failed, setFailed] = useState(null);
  const url = product.photo || resolveImageUrl(product.imageUrl);
  return url && failed !== url ? (
    <img
      src={url}
      alt={product.name}
      loading="lazy"
      decoding="async"
      onError={() => setFailed(url)}
    />
  ) : (
    <Package size={66} strokeWidth={1} aria-label="Image unavailable" />
  );
}
export function Card({ product }) {
  return (
    <article className="catalogCard">
      <Link to={"/products/" + product.id}>
        <small>
          {product.sample
            ? "Preview"
            : product.availability === "IN_STOCK" && product.stock !== 0
              ? "In Stock"
              : "On request"}
        </small>
        <div className="productPic">
          <ProductImage product={product} />
        </div>
        <h3>{product.name}</h3>
        <p>{product.categoryName}</p>
      </Link>
      <div className="cost">
        Unit price{" "}
        <strong>
          {product.priceRwf ? money(product.priceRwf) : "On request"}
        </strong>
      </div>
      {canOrder(product) ? (
        <AddToCart product={product} />
      ) : (
        <Link className="pill outline" to={productEnquiry(product)}>
          Enquire about this
        </Link>
      )}
    </article>
  );
}
export function Shelf({ title, items, offset = 0, id }) {
  const [start, setStart] = useState(offset);
  const count = items.length;
  const shift = (step) => setStart((v) => (v + count + step) % count);
  return (
    <section className="frame block" id={id}>
      <div className="row shelfHeading">
        <h2>{title}</h2>
        {count > 1 && (
          <div className="push row">
            <button
              className="round"
              onClick={() => shift(-1)}
              aria-label={"Previous " + title}
            >
              <ChevronLeft />
            </button>
            <button
              className="round"
              onClick={() => shift(1)}
              aria-label={"Next " + title}
            >
              <ChevronRight />
            </button>
          </div>
        )}
      </div>
      <div className="shelf">
        {items.slice(0, 4).map((_, i) => {
          const product = items[(start + i) % count];
          return <Card key={product.id} product={product} />;
        })}
      </div>
      {!count && <p>No products to show yet.</p>}
    </section>
  );
}
