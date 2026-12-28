import { Link, useParams } from "react-router-dom";
import { ArrowRight } from "lucide-react";
import { Banner } from "../components/Catalogue";
import { collections, collectionLink, photo, enquiryUrl } from "../catalogue";
import NotFound from "./NotFound/NotFound";

export function Collections() {
  return (
    <>
      <Banner title="Equipment & Supplies" picture="collection12" />
      <section className="frame tiles">
        {collections.map(({ name, image }, i) => (
          <Link key={name} to={collectionLink(i)}>
            <img loading="lazy" src={photo(image)} alt="" />
            <h3 className="row">
              {name}
              <span className="round push">
                <ArrowRight />
              </span>
            </h3>
          </Link>
        ))}
      </section>
    </>
  );
}
const topics = [
  [
    "orders",
    "Orders & Purchasing",
    [
      [
        "How do I place an order on Elite Medical?",
        "Add priced items to your cart, enter delivery details and submit the order for staff confirmation. For other items, request a quote.",
      ],
      [
        "Do I need an account to place an order?",
        "You can place an order or request a quote without creating an account.",
      ],
      [
        "Can I modify or cancel my order after placing it?",
        "Contact our team with your order details so we can check the order status and available options.",
      ],
    ],
  ],
  [
    "delivery",
    "Shipping & Delivery",
    [
      [
        "How long does delivery take?",
        "Delivery depends on the item and destination. Ask for the estimated date with your quote.",
      ],
      [
        "Do you offer free delivery?",
        "Our team will confirm any applicable delivery fees before confirming your order.",
      ],
      [
        "Do you ship outside Rwanda?",
        "Include your destination in your enquiry so we can check delivery options.",
      ],
    ],
  ],
  [
    "products",
    "Products & Availability",
    [
      [
        "Are your products suitable for professional medical use?",
        "Check the manufacturer’s intended use and specification sheet for each product.",
      ],
      [
        "What should I do if a product is out of stock?",
        "Ask our team about restocking dates or available alternatives.",
      ],
      [
        "Do you supply products in bulk for clinics or organizations?",
        "Yes. Add quantities and your organization’s name to your quote request.",
      ],
    ],
  ],
  [
    "payments",
    "Payments",
    [
      [
        "What payment methods do you accept?",
        "Our staff will contact you to agree on payment and delivery before confirming your order.",
      ],
      [
        "Is my payment information required?",
        "Our checkout and quote forms do not collect payment details.",
      ],
    ],
  ],
  [
    "returns",
    "Returns & Refunds",
    [
      [
        "Can I return a product?",
        "Contact us with your order number and product condition to check eligibility.",
      ],
      [
        "How do I request a refund?",
        "Send the order details and reason to our customer support team for review.",
      ],
    ],
  ],
  [
    "support",
    "Support & Contact",
    [
      [
        "Can you service equipment supplied by Elite Medical?",
        "Yes. Our biomedical engineers provide calibration, preventive maintenance and repairs. Include the model and your facility’s location in your enquiry.",
      ],
      [
        "Do you offer support for product selection?",
        "Yes. Tell us your requirements and our team can help you compare options.",
      ],
    ],
  ],
];
export function Faq() {
  return (
    <>
      <Banner title="FAQ" />
      <div className="frame faq">
        {topics.map(([id, title, questions]) => (
          <section key={id} id={id}>
            <h2>{title}</h2>
            {questions.map(([q, a]) => (
              <details key={q}>
                <summary>{q}</summary>
                <p>{a}</p>
                <Link className="textLink" to={enquiryUrl(q)}>
                  Enquire about this →
                </Link>
              </details>
            ))}
          </section>
        ))}
      </div>
    </>
  );
}
const articles = [
  [
    "Planning a surgical instrument order",
    "A practical inventory starts with the procedures your clinic offers. Group instruments by function so teams can see which sets are complete.",
    "Surgical mirrors, probes and tweezers",
    "List each instrument by model, quantity and tray. Distinguish disposable supplies from reusable instruments and include the manufacturer’s instructions with each set.",
  ],
  [
    "How to Maintain Surgical Equipment for Long-Term Use",
    "A service record can help your team anticipate downtime and replacement costs.",
    "Keep an equipment register",
    "Record model numbers, purchase dates and service contacts. Use the manufacturer’s maintenance schedule to plan work with your biomedical engineering team.",
  ],
  [
    "Choosing the Right Surgical Supplies for Your Practice",
    "A useful shortlist starts with the specifications your team needs.",
    "Compare like for like",
    "Check compatible models, pack sizes, documentation and delivery estimates. Ask suppliers to quote for the same quantity and accessories.",
  ],
  [
    "The Importance of Infection Control in Surgical Clinics",
    "Procurement teams can support infection control by keeping approved supplies available.",
    "Plan recurring purchases",
    "Work with your facility’s infection control lead to identify approved products. Record expiry dates and lead times so the team can plan replacements.",
  ],
  [
    "Ordering instruments for minimally invasive surgery",
    "When requesting laparoscopic instruments, identify the systems your surgical team already uses.",
    "Record the details",
    "Include instrument dimensions, preferred handles and compatible accessories on the purchasing list. Confirm substitutions with the clinician who requested the item.",
  ],
  [
    "Disposable vs Reusable Surgical Instruments",
    "Pack prices alone can make two options difficult to compare.",
    "Compare total costs",
    "Include storage, approved reprocessing, maintenance and disposal costs when reviewing products with your clinical team.",
  ],
  [
    "How Quality Surgical Supplies Improve Patient Care",
    "Traceable supplies help a practice respond to product questions.",
    "Document each delivery",
    "Keep supplier details, product identifiers and supporting paperwork together. Assign someone to follow up on discrepancies with the supplier.",
  ],
  [
    "Surgical Practice Efficiency Tools That Save Time",
    "A shared order list can reduce duplicate purchases and last-minute requests.",
    "Make stock visible",
    "Record remaining packs, pending deliveries and who placed each order. Review the list before requesting a new quotation.",
  ],
  [
    "The Future of Surgical Technology and Equipment",
    "New equipment brings questions about training, servicing and compatibility.",
    "Plan beyond delivery",
    "Ask how the device fits existing systems, what training is included and which spare parts can be sourced locally.",
  ],
];
export function Blog() {
  return (
    <>
      <Banner title="Equipment guides" picture="tools" />
      <section className="frame tiles">
        {articles.map(([title, intro], i) => (
          <article key={title}>
            <img src={photo("post" + i)} alt="" loading="lazy" />
            <h3>{title}</h3>
            <p>{intro}</p>
            <Link className="pill" to={"/blog/" + (i + 1)}>
              Read more
            </Link>
          </article>
        ))}
      </section>
    </>
  );
}
export function Article() {
  const { id } = useParams();
  const post = articles[Number(id) - 1];
  if (!post) return <NotFound />;
  const [title, intro, subtitle, body] = post;
  const cover = photo(id === "1" ? "tools" : "post" + (id - 1));
  return (
    <>
      <img className="articleCover" src={cover} alt="" />
      <div className="frame">
        <article className="article">
          <Link to="/blog">← Equipment guides</Link>
          <h1>{title}</h1>
          <p>{intro}</p>
          <img src={cover} alt="" />
          <h2>{subtitle}</h2>
          <p>{body}</p>
          <img src={photo("tray")} alt="Organized surgical instruments" />
          <h2>Planning your next order</h2>
          <p>
            Check existing stock against the coming month’s requirements. Note
            the catalogue code and pack size of each item so your supplier can
            identify the exact product.
          </p>
          <img src={photo("selection")} alt="Comparing instruments" />
          <h2>Choosing a supplier</h2>
          <p>
            Request product documentation and a written estimate covering
            availability, delivery and support. Share the details with the team
            that will use the supplies before confirming your order.
          </p>
          <Link className="pill" to={enquiryUrl(title)}>
            Ask about this topic
          </Link>
        </article>
      </div>
    </>
  );
}
