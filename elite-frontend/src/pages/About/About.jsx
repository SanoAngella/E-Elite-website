import { Link } from "react-router-dom";
import { enquiryUrl } from "../../catalogue";
import {
  Hospital,
  Stethoscope,
  HeartPulse,
  Microscope,
  BriefcaseMedical,
} from "lucide-react";
import { Business, Partnerships } from "../Home/Home";
export default function About() {
  return (
    <div className="about">
      <div className="banner">
        <h1>About Us</h1>
      </div>
      <section className="frame split block">
        <div>
          <h2>Medical equipment and support across Rwanda</h2>
          <img src="/media/tools.jpg" alt="Surgical instruments" />
          <p>
            Elite Medical Ltd is a Kigali-based supplier of medical devices,
            surgical instruments and clinical consumables.
          </p>
        </div>
        <div>
          <p>
            We specialise in minimally invasive surgery and endoscopy. We also
            supply diagnostic imaging systems, laboratory equipment, hospital
            furniture and consumables such as gloves, dressings and sutures.
          </p>
          <img src="/media/team.jpg" alt="Clinical team" />
        </div>
      </section>
      <section id="serve" className="frame block">
        <h2 className="center">Who We Serve</h2>
        <div className="services">
          {[
            ["Surgical centres", HeartPulse],
            ["Hospitals", Hospital],
            ["Clinics", Stethoscope],
            ["Laboratories", Microscope],
            ["Operating theatres", BriefcaseMedical],
          ].map(([title, Icon]) => (
            <div key={title}>
              <Icon size={56} strokeWidth={1} />
              {title}
            </div>
          ))}
        </div>
      </section>
      <section className="story">
        <div>
          <h2>Support after delivery</h2>
          <p>
            Our biomedical engineers install and calibrate the equipment we
            supply. They also train hospital staff and provide maintenance and
            repairs.
          </p>
          <Link
            className="pill white"
            to={enquiryUrl("Biomedical equipment support")}
          >
            Request support
          </Link>
          <p>
            For a service request, include the equipment model, your facility
            and a description of the problem.
          </p>
        </div>
      </section>
      <section className="frame split block">
        <div>
          <h2>Our mission</h2>
          <p>
            We help clinical teams choose, use and maintain medical equipment.
            Our goal is to support patient care by combining surgical technology
            with local technical assistance.
          </p>
        </div>
        <img src="/media/vision.jpg" alt="Dental professionals and patient" />
      </section>
      <Partnerships />
      <Business />
      <section className="frame block">
        <h2 className="center">
          Designed for Healthcare
          <br />
          Professionals
        </h2>
        <div className="services">
          {[
            ["Browse equipment", "/products"],
            ["Ask a product specialist", enquiryUrl("Product selection")],
            ["Request a quote", "/request-quote"],
            ["Arrange delivery", enquiryUrl("Delivery scheduling")],
          ].map(([item, to], i) => (
            <Link to={to} key={item}>
              <h3>0{i + 1}</h3>
              {item}
            </Link>
          ))}
        </div>
      </section>
    </div>
  );
}
