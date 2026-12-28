import { IconMail, IconPhone, TrustIcon } from "../../../components/icons/Icons";
import { COMPANY, TRUST_POINTS } from "../../../constants/site";
import styles from "./QuoteInfoPanel.module.css";

const STEPS = [
  {
    title: "We review your request",
    description: "A member of our team checks stock and manufacturer lead times.",
  },
  {
    title: "You receive a tailored quote",
    description: "Pricing, availability, and delivery details.",
  },
  {
    title: "We coordinate delivery & installation",
    description: "Our biomedical engineers handle setup, training, and after-sales support.",
  },
];

export default function QuoteInfoPanel() {
  return (
    <aside className={styles.panel}>
      <div className={styles.card}>
        <h2>What happens next</h2>
        <ol className={styles.steps}>
          {STEPS.map((step, i) => (
            <li key={step.title}>
              <span className={styles.stepNumber}>{i + 1}</span>
              <div>
                <strong>{step.title}</strong>
                <p>{step.description}</p>
              </div>
            </li>
          ))}
        </ol>
      </div>

      <div className={styles.card}>
        <h2>Prefer to talk directly?</h2>
        <a className={styles.contactLine} href={COMPANY.phoneHref}>
          <IconPhone /> {COMPANY.phone}
        </a>
        <a className={styles.contactLine} href={COMPANY.emailHref}>
          <IconMail /> {COMPANY.email}
        </a>
      </div>

      <ul className={styles.trustList}>
        {TRUST_POINTS.map((point) => (
          <li key={point.title}>
            <TrustIcon name={point.icon} />
            {point.title}
          </li>
        ))}
      </ul>
    </aside>
  );
}
