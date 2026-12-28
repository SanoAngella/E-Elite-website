import { useState } from "react";
import { useSearchParams } from "react-router-dom";
import { submitQuoteRequest } from "../api/quoteRequests";

export default function Enquiry() {
  const [params] = useSearchParams();
  const id = Number(params.get("productId"));
  const qty = Number(params.get("quantity"));
  const [state, setState] = useState("");
  async function send(e) {
    e.preventDefault();
    const { customerName, email, phone, subject, message } = Object.fromEntries(
      new FormData(e.currentTarget),
    );
    setState("sending");
    try {
      await submitQuoteRequest({
        customerName: customerName.trim(),
        email: email.trim(),
        phone: phone.trim(),
        productId: Number.isSafeInteger(id) && id > 0 ? id : null,
        quantity: Number.isSafeInteger(qty) && qty > 0 ? qty : 1,
        organizationName: null,
        message: [subject, message].filter(Boolean).join("\n"),
      });
      setState("sent");
    } catch (err) {
      setState(
        err.status === 429
          ? "Please wait before trying again."
          : "We couldn’t send your enquiry. Please retry or use the email or phone number on this page.",
      );
    }
  }
  function field(name, label, type = "text") {
    const full = name === "customerName" || name === "subject";
    return (
      <label className={full ? "full" : ""}>
        {label} *
        <input
          name={name}
          type={type}
          required
          defaultValue={
            name === "subject" ? params.get("subject") || "" : undefined
          }
          aria-label={label}

          pattern={type === "text" ? ".*\\S.*" : undefined}
        />
      </label>
    );
  }
  return (
    <div
      className="enquiry"
      tabIndex={-1}
      id="enquiry"
      aria-labelledby="enquiry-heading"
    >
      <h3 id="enquiry-heading">Make an enquiry</h3>
      <p>
        Tell us which equipment or service you need and where your facility is
        based.
      </p>
      {state === "sent" ? (
        <p role="status">Thank you. We received your message.</p>
      ) : (
        <form onSubmit={send}>
          {field("customerName", "Full name")}
          {field("email", "Email address", "email")}
          {field("phone", "Phone number", "tel")}
          {field("subject", "Subject")}
          <label className="full">
            Message *
            <textarea name="message" aria-label="Message" required />
          </label>
          <button className="pill" disabled={state === "sending"}>
            {state === "sending" ? "Sending…" : "Send enquiry"}
          </button>
          {state && state !== "sending" && (
            <small className="full" role="alert">
              {state}
            </small>
          )}
        </form>
      )}
    </div>
  );
}
