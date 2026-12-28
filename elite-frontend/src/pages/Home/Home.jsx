import { Link } from "react-router-dom";
import { useState } from "react";
import { ChevronRight, CircleCheck } from "lucide-react";
import { Benefits, Shelf } from "../../components/Catalogue";
import {
  photo,
  collections,
  collectionLink,
  useCatalogue,
} from "../../catalogue";
import { enquiryUrl } from "../../catalogue";

function Promotions() {
  const [index, setIndex] = useState(0);
  const slides = [0, 2, 4];
  const category = slides[index];
  const { image, name: title } = collections[category];
  return (
    <section className="frame promotions">
      <div className="tile">
        <img src={photo(image)} alt="" />
        <Link to={collectionLink(category)}>{title}</Link>
        <button
          className="round"
          aria-label="Next collection"
          onClick={() => setIndex((index + 1) % slides.length)}
        >
          <ChevronRight />
        </button>
      </div>
      <aside className="quick">
        <h3>How can we help?</h3>
        <p>
          Contact our Kigali team about equipment, servicing or a visit to our
          showroom.
        </p>
        {[
          "Equipment sourcing",
          "Biomedical equipment support",
          "Kigali showroom visit",
        ].map((subject) => (
          <Link className="quickLink" key={subject} to={enquiryUrl(subject)}>
            {subject}
            <ChevronRight size={18} />
          </Link>
        ))}
        <Link className="pill white" to={enquiryUrl()}>
          Make an enquiry
        </Link>
      </aside>
    </section>
  );
}

function Collections() {
  return (
    <section className="frame block">
      <h2 className="center">Equipment & Supplies</h2>
      <div className="mosaic">
        {[4, 0, 1, 3, 2].map((i) => (
          <Link className="tile" to={collectionLink(i)} key={i}>
            <img loading="lazy" src={photo(collections[i].image)} alt="" />
            <span>{collections[i].name}</span>
          </Link>
        ))}
        <div className="tile solution">
          <img loading="lazy" src={photo("tray")} alt="" />
          <div>
            <h3>Equipping an operating theatre?</h3>
            <p>
              Send us your equipment list for a quotation covering sourcing,
              delivery and installation.
            </p>
            <Link
              className="pill white"
              to={enquiryUrl("Operating theatre equipment")}
            >
              Make an enquiry
            </Link>
          </div>
        </div>
      </div>
    </section>
  );
}
export function Partnerships() {
  return (
    <section className="partnerships" id="services">
      <div>
        <h2>MIS &amp; Endoscopy</h2>
        <p>
          We supply laparoscopic towers, endoscopy cameras and surgical
          instruments for minimally invasive procedures.
        </p>
        <Link className="pill white" to={collectionLink(0)}>
          View equipment
        </Link>
      </div>
      <div>
        <h2>Biomedical Support</h2>
        <p>
          Our engineers install, test and repair equipment supplied by Elite
          Medical. Ask us about preventive maintenance or staff training.
        </p>
        <Link
          className="pill white"
          to={enquiryUrl("Biomedical equipment support")}
        >
          Request support
        </Link>
      </div>
      <div>
        <h2>Procurement</h2>
        {[
          "Custom quotations",
          "Import documentation",
          "Delivery scheduling",
        ].map((line) => (
          <span key={line}>
            <CircleCheck size={16} />
            {line}
          </span>
        ))}
        <Link className="textLink" to="/request-quote">
          Request a quote →
        </Link>
      </div>
    </section>
  );
}
export function Business() {
  return (
    <section className="frame split block" id="business">
      <div>
        <h2>Equipment procurement</h2>
        <p>
          Planning a new theatre or replacing a laboratory analyser? Share your
          specifications, quantities and delivery location. Our Kigali team will
          prepare a quotation for your facility.
        </p>
        <strong>We can help your team</strong>
        <ul>
          <li>Compare equipment against your specifications</li>
          <li>Source devices and consumables from manufacturers</li>
          <li>Arrange import documents and delivery</li>
          <li>Schedule installation and staff training</li>
        </ul>
        <Link to="/request-quote" className="pill">
          Request a quote
        </Link>
      </div>
      <img
        src={photo("selection")}
        alt="Comparing surgical instruments"
        loading="lazy"
      />
    </section>
  );
}
export default function Home() {
  const { items, status, reload } = useCatalogue();
  return (
    <>
      <section className="hero">
        <div className="frame">
          <h1>
            Medical &amp; Surgical
            <br />
            Equipment
            <br />
            in Rwanda
          </h1>
          <p>
            Based in Kigali, we supply hospitals and clinics across Rwanda with
            equipment for minimally invasive surgery and endoscopy.
          </p>
          <Link className="pill white" to="/request-quote">
            Request a quote
          </Link>
        </div>
      </section>
      <Benefits />
      <Promotions />
      {status === "error" && (
        <p className="frame notice">
          {items.length
            ? "Showing sample products while the catalogue is unavailable."
            : "The catalogue is temporarily unavailable."}{" "}
          <button onClick={reload}>Retry</button>
        </p>
      )}
      <Shelf title="Medical equipment" items={items} />
      <Link className="pill middle" to="/products">
        View all products
      </Link>
      <Collections />
      <Partnerships />

      <section className="frame block">
        <h2 className="center">Who We Serve</h2>
        <div className="audiences">
          {[
            ["practice", "Surgical centres"],
            ["dentist", "Clinics"],
            ["team", "Hospitals"],
          ].map(([img, title]) => (
            <Link key={img} className="tile" to="/about#serve">
              <img loading="lazy" src={photo(img)} alt="" />
              <span>{title}</span>
            </Link>
          ))}
        </div>
        <Link className="pill middle" to="/about#serve">
          View all
        </Link>
      </section>
      {items.length > 4 && (
        <Shelf title="More from our catalogue" items={items} offset={4} />
      )}
      <Business />
      <section className="frame block center">
        <h2>Visit our Kigali showroom</h2>
        <p>
          Meet a product specialist on KK 106 Street to discuss equipment for
          your facility.
        </p>
        <Link className="pill middle" to={enquiryUrl("Kigali showroom visit")}>
          Arrange a visit
        </Link>
      </section>
    </>
  );
}
