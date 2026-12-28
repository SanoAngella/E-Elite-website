import { useState } from "react";
import { Link } from "react-router-dom";
import FormField from "../../../components/ui/FormField";
import QuantityStepper from "../../../components/ui/QuantityStepper";
import Button from "../../../components/ui/Button";
import Spinner from "../../../components/ui/Spinner";
import { submitQuoteRequest } from "../../../api/quoteRequests";
import { ApiError } from "../../../api/client";
import { IconCheck, IconAlert } from "../../../components/icons/Icons";
import { COMPANY } from "../../../constants/site";
import ProductContextCard from "./ProductContextCard";
import styles from "./QuoteForm.module.css";

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function validate(values) {
  const errors = {};
  if (!values.customerName.trim()) errors.customerName = "Your name is required.";
  if (!values.email.trim()) {
    errors.email = "Email is required.";
  } else if (!EMAIL_PATTERN.test(values.email.trim())) {
    errors.email = "Enter a valid email address.";
  }
  if (!values.phone.trim()) errors.phone = "Phone number is required.";
  if (!values.quantity || Number(values.quantity) < 1) {
    errors.quantity = "Enter a quantity of at least 1.";
  }
  return errors;
}

export default function QuoteForm({ product, initialQuantity, onClearProduct }) {
  const [values, setValues] = useState({
    customerName: "",
    organizationName: "",
    email: "",
    phone: "",
    quantity: initialQuantity || 1,
    message: "",
  });
  const [errors, setErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState(null);
  const [submitted, setSubmitted] = useState(null);

  function update(field, value) {
    setValues((v) => ({ ...v, [field]: value }));
    if (errors[field]) setErrors((e) => ({ ...e, [field]: undefined }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    const fieldErrors = validate(values);
    setErrors(fieldErrors);
    if (Object.keys(fieldErrors).length > 0) return;

    setSubmitting(true);
    setSubmitError(null);

    try {
      const response = await submitQuoteRequest({
        productId: product?.id ?? null,
        quantity: Number(values.quantity),
        customerName: values.customerName.trim(),
        organizationName: values.organizationName.trim() || null,
        email: values.email.trim(),
        phone: values.phone.trim(),
        message: values.message.trim() || null,
      });
      setSubmitted(response);
    } catch (err) {
      if (err instanceof ApiError && err.status === 429) {
        setSubmitError(
          "You've submitted several requests recently. Please try again later, or call us directly at " +
            COMPANY.phone +
            "."
        );
      } else if (err instanceof ApiError && err.fieldErrors) {
        setErrors(err.fieldErrors);
        setSubmitError("Please check the highlighted fields and try again.");
      } else if (err instanceof ApiError) {
        setSubmitError(err.message);
      } else {
        setSubmitError("Something went wrong. Please try again.");
      }
    } finally {
      setSubmitting(false);
    }
  }

  if (submitted) {
    return (
      <div className={styles.success}>
        <span className={styles.successIcon}>
          <IconCheck />
        </span>
        <h2>Quote request received</h2>
        <p>
          Thank you, {submitted.customerName.split(" ")[0]}. Our team will
          review your request and follow up at{" "}
          <strong>{submitted.email}</strong>.
        </p>
        <p className={styles.reference}>Reference: #{submitted.id}</p>
        <div className={styles.successActions}>
          <Button to="/products" variant="secondary">
            Browse more products
          </Button>
          <Button to="/">Back to homepage</Button>
        </div>
      </div>
    );
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      {product && <ProductContextCard product={product} onClear={onClearProduct} />}

      {submitError && (
        <div className={styles.banner}>
          <IconAlert />
          <span>{submitError}</span>
        </div>
      )}

      <div className={styles.row}>
        <FormField
          label="Full name"
          name="customerName"
          required
          placeholder="Jean Mugisha"
          value={values.customerName}
          onChange={(e) => update("customerName", e.target.value)}
          error={errors.customerName}
        />
        <FormField
          label="Organization"
          name="organizationName"
          placeholder="King Faisal Hospital"
          hint="Optional"
          value={values.organizationName}
          onChange={(e) => update("organizationName", e.target.value)}
        />
      </div>

      <div className={styles.row}>
        <FormField
          as="input"
          type="email"
          label="Email address"
          name="email"
          required
          placeholder="you@example.com"
          value={values.email}
          onChange={(e) => update("email", e.target.value)}
          error={errors.email}
        />
        <FormField
          as="input"
          type="tel"
          label="Phone number"
          name="phone"
          required
          placeholder="+250 7xx xxx xxx"
          value={values.phone}
          onChange={(e) => update("phone", e.target.value)}
          error={errors.phone}
        />
      </div>

      <div className={styles.field}>
        <label className={styles.label} htmlFor="quantity-field">
          Quantity needed <span className={styles.required}>*</span>
        </label>
        <QuantityStepper
          id="quantity-field"
          value={Number(values.quantity)}
          onChange={(v) => update("quantity", v)}
        />
        {errors.quantity && <p className={styles.fieldError}>{errors.quantity}</p>}
      </div>

      <FormField
        as="textarea"
        label="Message"
        name="message"
        placeholder="Tell us more — delivery location, timeline, installation needs, or anything else that helps us prepare an accurate quote."
        hint="Optional"
        rows={5}
        value={values.message}
        onChange={(e) => update("message", e.target.value)}
      />

      <Button type="submit" size="md" disabled={submitting} className={styles.submitBtn}>
        {submitting ? <Spinner /> : null}
        {submitting ? "Sending…" : "Submit quote request"}
      </Button>

      <p className={styles.disclaimer}>
        By submitting, you agree to be contacted by Elite Medical about this
        request. We don&rsquo;t share your details with third parties. Have a
        general question instead?{" "}
        <Link to="/contact">Contact us</Link>.
      </p>
    </form>
  );
}
