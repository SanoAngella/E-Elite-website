export const COMPANY = {
  name: "Elite Medical Ltd",
  shortName: "Elite Medical",
  address: "KK106ST, Kigali, Rwanda",
  phone: "+250 798 697 025",
  phoneHref: "tel:+250798697025",
  email: "info@elitemedicale.rw",
  emailHref: "mailto:info@elitemedicale.rw",
  tagline:
    "Rwanda's trusted supplier of high-quality medical devices, MIS solutions, and endoscopy equipment.",
};

export const NAV_LINKS = [
  { label: "Home", to: "/" },
  { label: "Products", to: "/products" },
  { label: "About", to: "/about" },
  { label: "Contact", to: "/contact" },
];

export const TRUST_POINTS = [
  {
    title: "Certified biomedical engineers",
    description:
      "Our biomedical engineers install, test and service the equipment we supply.",
    icon: "certificate",
  },
  {
    title: "Trusted global manufacturers",
    description:
      "We source directly from established manufacturers, so every device meets international quality standards.",
    icon: "globe",
  },
  {
    title: "Maintenance and staff training",
    description:
      "Our team provides preventive maintenance, repairs and training for hospital staff.",
    icon: "headset",
  },
];

// Maps a category slug/name to an icon key rendered by <CategoryIcon>.
// Falls back to "box" for anything not listed here.
export const CATEGORY_ICON_MAP = {
  "mis-solutions": "scope",
  "imaging-and-diagnostics": "scan",
  "hospital-and-theater-equipment": "hospital",
  "laboratory-equipment": "flask",
  "surgical-consumables": "bandage",
  "furniture-and-hospital-supplies": "bed",
  "spare-parts-and-accessories": "gear",
};
