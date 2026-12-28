// Hand-drawn line icon set (24x24, stroke = currentColor) so the whole
// app shares one visual style without pulling in an icon library.

const base = {
  width: 24,
  height: 24,
  viewBox: "0 0 24 24",
  fill: "none",
  stroke: "currentColor",
  strokeWidth: 1.75,
  strokeLinecap: "round",
  strokeLinejoin: "round",
};

export function IconMapPin(props) {
  return (
    <svg {...base} {...props}>
      <path d="M20 10.5c0 6-8 12-8 12s-8-6-8-12a8 8 0 1 1 16 0Z" />
      <circle cx="12" cy="10.5" r="2.75" />
    </svg>
  );
}

export function IconPhone(props) {
  return (
    <svg {...base} {...props}>
      <path d="M4.5 4.5h3.6l1.6 4.4-2 1.6a11.6 11.6 0 0 0 5.8 5.8l1.6-2 4.4 1.6v3.6a1.5 1.5 0 0 1-1.6 1.5A16.5 16.5 0 0 1 3 5.6 1.5 1.5 0 0 1 4.5 4.5Z" />
    </svg>
  );
}

export function IconMail(props) {
  return (
    <svg {...base} {...props}>
      <rect x="3" y="5.5" width="18" height="13" rx="2" />
      <path d="m4 7 8 6 8-6" />
    </svg>
  );
}

export function IconArrowRight(props) {
  return (
    <svg {...base} {...props}>
      <path d="M4.5 12h15M13 5.5 19.5 12 13 18.5" />
    </svg>
  );
}

export function IconMenu(props) {
  return (
    <svg {...base} {...props}>
      <path d="M3.5 6.5h17M3.5 12h17M3.5 17.5h17" />
    </svg>
  );
}

export function IconClose(props) {
  return (
    <svg {...base} {...props}>
      <path d="M5 5l14 14M19 5 5 19" />
    </svg>
  );
}

export function IconCertificate(props) {
  return (
    <svg {...base} {...props}>
      <circle cx="12" cy="9" r="5.5" />
      <path d="m8.5 13.5-1.4 6.7 4.9-2.6 4.9 2.6-1.4-6.7" />
      <path d="m9.7 9 1.6 1.6 3-3.2" />
    </svg>
  );
}

export function IconGlobe(props) {
  return (
    <svg {...base} {...props}>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M3.5 12h17M12 3.5c2.4 2.3 3.7 5.2 3.7 8.5s-1.3 6.2-3.7 8.5c-2.4-2.3-3.7-5.2-3.7-8.5S9.6 5.8 12 3.5Z" />
    </svg>
  );
}

export function IconHeadset(props) {
  return (
    <svg {...base} {...props}>
      <path d="M4 13v-1a8 8 0 0 1 16 0v1" />
      <rect x="3" y="13" width="4.5" height="6" rx="1.5" />
      <rect x="16.5" y="13" width="4.5" height="6" rx="1.5" />
      <path d="M18.5 19.3v.4a3 3 0 0 1-3 3H13" />
    </svg>
  );
}

export function IconScope(props) {
  return (
    <svg {...base} {...props}>
      <path d="M8 21c-2-2-3-4-3-6.5S6.5 9 9 9M9 9l7.5-7.5 2 2L11 11" />
      <circle cx="16.5" cy="16.5" r="4" />
    </svg>
  );
}

export function IconScan(props) {
  return (
    <svg {...base} {...props}>
      <path d="M4 8V5.5A1.5 1.5 0 0 1 5.5 4H8M16 4h2.5A1.5 1.5 0 0 1 20 5.5V8M20 16v2.5a1.5 1.5 0 0 1-1.5 1.5H16M8 20H5.5A1.5 1.5 0 0 1 4 18.5V16" />
      <path d="M4 12h16" />
    </svg>
  );
}

export function IconHospital(props) {
  return (
    <svg {...base} {...props}>
      <path d="M4 21V9.5L12 4l8 5.5V21" />
      <path d="M4 21h16M9.5 21v-5h5v5" />
      <path d="M12 8.5v4M10 10.5h4" />
    </svg>
  );
}

export function IconFlask(props) {
  return (
    <svg {...base} {...props}>
      <path d="M9.5 3h5M10 3v6.2L4.8 18a1.8 1.8 0 0 0 1.6 2.7h11.2a1.8 1.8 0 0 0 1.6-2.7L14 9.2V3" />
      <path d="M7.5 15.5h9" />
    </svg>
  );
}

export function IconBandage(props) {
  return (
    <svg {...base} {...props}>
      <rect x="3" y="8.5" width="18" height="7" rx="3.5" transform="rotate(-15 12 12)" />
      <path d="m9.8 8-1.6 8.4M15.8 8l-1.6 8.4" />
    </svg>
  );
}

export function IconBed(props) {
  return (
    <svg {...base} {...props}>
      <path d="M3 19v-8.5A1.5 1.5 0 0 1 4.5 9H10v3" />
      <path d="M3 15h18v4" />
      <path d="M21 19v-4.5A1.5 1.5 0 0 0 19.5 13H10" />
      <circle cx="6.5" cy="11" r="1" />
    </svg>
  );
}

export function IconGear(props) {
  return (
    <svg {...base} {...props}>
      <circle cx="12" cy="12" r="3" />
      <path d="M12 3.5v2.3M12 18.2v2.3M4.6 7l2 1.15M17.4 15.85l2 1.15M4.6 17l2-1.15M17.4 8.15l2-1.15M3.5 12h2.3M18.2 12h2.3" />
    </svg>
  );
}

export function IconBox(props) {
  return (
    <svg {...base} {...props}>
      <path d="m3.5 8 8.5-4.5L20.5 8 12 12.5 3.5 8Z" />
      <path d="M3.5 8v8L12 20.5V12.5M20.5 8v8L12 20.5" />
    </svg>
  );
}

export function IconUsers(props) {
  return (
    <svg {...base} {...props}>
      <circle cx="9" cy="8.5" r="3" />
      <path d="M3.5 19.5c0-3 2.5-5.3 5.5-5.3s5.5 2.3 5.5 5.3" />
      <path d="M16 8.8a2.7 2.7 0 1 1 0-5.3" />
      <path d="M15.5 14.3c2.5.4 4.5 2.4 4.5 5.2" />
    </svg>
  );
}

export function IconCross(props) {
  return (
    <svg {...base} {...props}>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M12 8.5v7M8.5 12h7" />
    </svg>
  );
}

export function IconChevronDown(props) {
  return (
    <svg {...base} {...props}>
      <path d="m5.5 8.5 6.5 6.5 6.5-6.5" />
    </svg>
  );
}

export function IconCheck(props) {
  return (
    <svg {...base} {...props}>
      <path d="m5 12.5 4.5 4.5L19 7.5" />
    </svg>
  );
}

export function IconAlert(props) {
  return (
    <svg {...base} {...props}>
      <path d="M12 3.5 21.5 20h-19L12 3.5Z" />
      <path d="M12 10v4.2" />
      <circle cx="12" cy="17.3" r="0.15" fill="currentColor" stroke="none" />
    </svg>
  );
}

export function IconInbox(props) {
  return (
    <svg {...base} {...props}>
      <path d="M3.5 13.5 6 5.8A2 2 0 0 1 7.9 4.5h8.2a2 2 0 0 1 1.9 1.3l2.5 7.7" />
      <path d="M3.5 13.5h5.2l1 2.3h4.6l1-2.3h5.2" />
      <rect x="3.5" y="13.5" width="17" height="6" rx="1.5" />
    </svg>
  );
}

const CATEGORY_ICONS = {
  scope: IconScope,
  scan: IconScan,
  hospital: IconHospital,
  flask: IconFlask,
  bandage: IconBandage,
  bed: IconBed,
  gear: IconGear,
  box: IconBox,
};

export function CategoryIcon({ name, ...props }) {
  const Component = CATEGORY_ICONS[name] || IconBox;
  return <Component {...props} />;
}

const TRUST_ICONS = {
  certificate: IconCertificate,
  globe: IconGlobe,
  headset: IconHeadset,
};

export function TrustIcon({ name, ...props }) {
  const Component = TRUST_ICONS[name] || IconCertificate;
  return <Component {...props} />;
}
