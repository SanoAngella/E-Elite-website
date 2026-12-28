import { getProducts } from "./api/products";
import { useFetch } from "./hooks/useFetch";

export const photo = (name) => "/media/" + name + ".jpg";
export const collections = [
  { name: "MIS & Endoscopy", slug: "mis-solutions", image: "tools" },
  {
    name: "Imaging & Diagnostics",
    slug: "imaging-and-diagnostics",
    image: "post1",
  },
  {
    name: "Hospital & Theatre Equipment",
    slug: "hospital-and-theater-equipment",
    image: "practice",
  },
  {
    name: "Laboratory Equipment",
    slug: "laboratory-equipment",
    image: "post3",
  },
  {
    name: "Surgical Consumables",
    slug: "surgical-consumables",
    image: "collection0",
  },
  {
    name: "Furniture & Hospital Supplies",
    slug: "furniture-and-hospital-supplies",
    image: "team",
  },
  {
    name: "Spare Parts & Accessories",
    slug: "spare-parts-and-accessories",
    image: "post8",
  },
];
export const collectionLink = (i) =>
  "/products?category=" + collections[i].slug;
export function enquiryUrl(subject = "", productId, quantity = 1) {
  const params = new URLSearchParams();
  if (subject) params.set("subject", subject);
  if (productId) {
    params.set("productId", productId);
    params.set("quantity", quantity);
  }
  return "/contact" + (params.size ? "?" + params : "") + "#enquiry";
}
export const productEnquiry = (product, quantity = 1) =>
  enquiryUrl(
    product.name + " × " + quantity,
    product.sample ? null : product.id,
    quantity,
  );
export const samples = [
  ["Laparoscopic Tower System", 0],
  ["Portable Ultrasound Scanner", 1],
  ["LED Surgical Light", 2],
  ["Laboratory Centrifuge", 3],
  ["Surgical Gloves", 4],
  ["Adjustable Hospital Bed", 5],
  ["Patient Monitor Battery Pack", 6],
  ["Endoscopy Camera Unit", 0],
].map(([name, i], index) => ({
  name,
  id: "sample-" + index,
  photo: photo(collections[i].image),
  categoryName: collections[i].name,
  slug: collections[i].slug,
  sample: true,
}));
export function useCatalogue() {
  const { data, status, reload } = useFetch(getProducts);
  return {
    items: status === "error" && import.meta.env.DEV ? samples : data || [],
    status,
    reload,
  };
}
export function quoteUrl(product, quantity = 1) {
  return product.sample
    ? productEnquiry(product, quantity)
    : "/request-quote?productId=" + product.id + "&quantity=" + quantity;
}
