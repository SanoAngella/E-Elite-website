import { money, canOrder } from "../../cart";
import { AddToCart } from "../../components/CartProvider";
import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { getProduct } from "../../api/products";
import { useFetch } from "../../hooks/useFetch";
import { resolveImageUrl } from "../../utils/resolveImageUrl";
import QuantityStepper from "../../components/ui/QuantityStepper";
import { Benefits, Shelf, ProductImage } from "../../components/Catalogue";
import {
  quoteUrl,
  productEnquiry,
  samples,
  useCatalogue,
} from "../../catalogue";

export default function ProductDetail() {
  const { id } = useParams();
  return <Detail key={id} id={id} />;
}
function Detail({ id }) {
  const sample = samples.find((p) => p.id === id);
  const {
    data: p,
    status,
    reload,
  } = useFetch(
    () => (sample ? Promise.resolve(sample) : getProduct(Number(id))),
    [id],
  );
  const { items } = useCatalogue();
  const [quantity, setQuantity] = useState(1);
  if (status !== "success" || !p)
    return (
      <div className="frame block">
        {status === "loading" ? (
          "Loading product…"
        ) : (
          <>
            Product unavailable. <button onClick={reload}>Retry</button>{" "}
            <Link to="/products">Shop all</Link>
          </>
        )}
      </div>
    );
  const others = items.filter((item) => item.id !== p.id);
  const related = others.filter((item) => item.categoryName === p.categoryName);
  return (
    <>
      <section className="frame split detail">
        <div className="zoom">
          <ProductImage product={p} />
        </div>
        <div>
          <Link to="/products">Elite Medical / {p.categoryName}</Link>
          <h1>{p.name}</h1>
          <p>
            {p.sample
              ? "Catalogue preview. Contact our team for current product options."
              : p.description}
          </p>
          <strong>
            {p.priceRwf ? money(p.priceRwf) + " per unit" : "Price on request"}
          </strong>
          {canOrder(p) && <p>{p.stock} available</p>}
          <div className="row quantity">
            <label htmlFor="qty">Quantity</label>
            <QuantityStepper id="qty" value={quantity} onChange={setQuantity} />
          </div>
          <div className="row">
            <AddToCart product={p} quantity={quantity} />
            <Link className="pill outline" to={quoteUrl(p, quantity)}>
              Request a quote
            </Link>
            {!p.sample && (
              <Link className="pill" to={productEnquiry(p, quantity)}>
                Make an enquiry
              </Link>
            )}{" "}
            {p.specSheetUrl && (
              <a
                className="pill"
                href={resolveImageUrl(p.specSheetUrl)}
                target="_blank"
                rel="noreferrer"
              >
                Specification sheet
              </a>
            )}
          </div>
          <details open>
            <summary>Product Details</summary>
            {p.categoryName}
            {p.certification && " · " + p.certification}
          </details>
          <details>
            <summary>Availability</summary>
            {p.availability === "IN_STOCK" && p.stock !== 0
              ? "In stock"
              : "Contact our team for availability and lead times."}
          </details>
          <details>
            <summary>How to order</summary>
            {canOrder(p)
              ? "Add the quantity you need to your cart and submit your details. Our team will confirm availability, delivery and payment."
              : "Choose a quantity and request a quote. Our team will confirm pricing and delivery."}
          </details>
          <details>
            <summary>Share</summary>
            <a
              href={
                "mailto:?subject=" +
                encodeURIComponent(p.name) +
                "&body=" +
                encodeURIComponent(window.location.href)
              }
            >
              Share by email
            </a>
          </details>
        </div>
      </section>
      <Benefits />
      <section className="frame split block">
        <div>
          <h2>Why choose Elite Medical?</h2>
          <p>
            Our product specialists can check specifications against your
            requirements. Our biomedical engineers install and service equipment
            purchased from Elite Medical.
          </p>
          <Link className="pill" to={productEnquiry(p, quantity)}>
            Ask about this product
          </Link>
        </div>
        <img
          src="/media/dentist.jpg"
          alt="Dental team working with a patient"
        />
      </section>
      {others.length > 0 && (
        <Shelf
          title="You may also like"
          items={related.length ? related : others}
        />
      )}
      {others.length > 4 && (
        <Shelf title="Recommended" items={others} offset={4} />
      )}
    </>
  );
}
