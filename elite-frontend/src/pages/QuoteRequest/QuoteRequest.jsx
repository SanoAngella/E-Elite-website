import { useCallback } from "react";
import { useSearchParams } from "react-router-dom";
import { getProduct } from "../../api/products";
import { useFetch } from "../../hooks/useFetch";
import PageHeader from "../../components/layout/PageHeader";
import QuoteForm from "./sections/QuoteForm";
import QuoteInfoPanel from "./sections/QuoteInfoPanel";
import styles from "./QuoteRequest.module.css";

const BANNER_IMAGE =
  "/media/tools.jpg";

export default function QuoteRequest() {
  const [searchParams, setSearchParams] = useSearchParams();
  const productId = searchParams.get("productId");
  const quantity = searchParams.get("quantity");

  const fetcher = useCallback(() => {
    if (!productId) return Promise.resolve(null);
    return getProduct(productId).catch(() => null);
  }, [productId]);
  const { data: product } = useFetch(fetcher, [productId]);

  function handleClearProduct() {
    searchParams.delete("productId");
    searchParams.delete("quantity");
    setSearchParams(searchParams, { replace: true });
  }

  return (
    <>
      <PageHeader
        title="Request a quote"
        subtitle="Tell us what your facility needs. A member of our team will follow up with availability and pricing."
        image={BANNER_IMAGE}
        crumbs={[{ label: "Request a quote" }]}
      />

      <section className={styles.section}>
        <div className={`container ${styles.layout}`}>
          <div className={styles.formCol}>
            <QuoteForm
              product={product}
              initialQuantity={quantity ? Number(quantity) : 1}
              onClearProduct={handleClearProduct}
            />
          </div>
          <QuoteInfoPanel />
        </div>
      </section>
    </>
  );
}
