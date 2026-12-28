import { Link, useLocation } from "react-router-dom";
import { enquiryUrl } from "../../catalogue";
import { COMPANY } from "../../constants/site";
import { Banner } from "../../components/Catalogue";
import Enquiry from "../../components/Enquiry";
export default function Contact() {
  const { key } = useLocation();
  return (
    <>
      <Banner title="Contact Us" picture="team" />
      <section className="frame contact">
        <h2 className="center">Get in Touch with Elite Medical</h2>
        <p className="center">
          Ask about a product, arrange a visit to our Kigali showroom or request
          technical support.
        </p>
        <div className="split">
          <Enquiry key={key} />
          <aside>
            <h3>Contact Information</h3>
            <p>
              Customer Support
              <br />
              <a href={COMPANY.phoneHref}>{COMPANY.phone}</a>
            </p>
            <p>
              <Link className="textLink" to={enquiryUrl()}>
                General enquiries
              </Link>
              <br />
              <a href={COMPANY.emailHref}>{COMPANY.email}</a>
            </p>
            <p>
              <Link
                className="textLink"
                to={enquiryUrl("Biomedical equipment support")}
              >
                Request technical support
              </Link>
            </p>
            <p>
              <Link
                className="textLink"
                to={enquiryUrl("Kigali showroom visit")}
              >
                Arrange a showroom visit
              </Link>
              <br />
              {COMPANY.name}
              <br />
              {COMPANY.address}
            </p>
          </aside>
        </div>
      </section>
    </>
  );
}
