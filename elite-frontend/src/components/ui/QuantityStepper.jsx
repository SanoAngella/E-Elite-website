import styles from "./QuantityStepper.module.css";

export default function QuantityStepper({ value, onChange, min = 1, id }) {
  const set = (next) => onChange(Math.max(min, next));

  return (
    <div className={styles.stepper}>
      <button
        type="button"
        onClick={() => set(value - 1)}
        disabled={value <= min}
        aria-label="Decrease quantity"
      >
        −
      </button>
      <input
        id={id}
        type="number"
        inputMode="numeric"
        min={min}
        value={value}
        onChange={(e) => {
          const next = parseInt(e.target.value, 10);
          set(Number.isNaN(next) ? min : next);
        }}
      />
      <button type="button" onClick={() => set(value + 1)} aria-label="Increase quantity">
        +
      </button>
    </div>
  );
}
