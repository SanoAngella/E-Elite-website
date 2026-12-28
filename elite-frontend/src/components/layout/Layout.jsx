import { useCart } from "../../cart";
import { ShoppingCart } from "lucide-react";
import { Link, Outlet, useLocation, useNavigate } from "react-router-dom";
import { useEffect } from "react";
import { IconPhone, IconMenu, IconInbox } from "../icons/Icons";
import { COMPANY } from "../../constants/site";
import "../../store.css";
import "../../responsive.css";

const groups = {
  Company: [
    ["About Us", "/about"],
    ["Our Services", "/#services"],
    ["Who We Serve", "/about#serve"],
    ["Equipment Procurement", "/about#business"],
  ],
  "Quick links": [
    ["Product catalogue", "/products"],
    ["Collections", "/collections"],
    ["Make an enquiry", "/contact#enquiry"],
    ["Equipment guides", "/blog"],
  ],
  Help: [
    ["Contact Us", "/contact"],
    ["Delivery Information", "/faq#delivery"],
    ["Returns Policy", "/faq#returns"],
    ["How to Pay", "/faq#payments"],
    ["FAQ", "/faq"],
  ],
  "Business Information": [
    [COMPANY.name, "/"],
    [COMPANY.address, "/contact"],
    [COMPANY.email, COMPANY.emailHref],
    [COMPANY.phone, COMPANY.phoneHref],
  ],
};

export default function Layout() {
  const { pathname, search, hash, key } = useLocation();
  const { count } = useCart();
  const navigate = useNavigate();
  const home = pathname === "/";
  const anchorKey = hash ? key : null;
  useEffect(() => {
    if (hash) {
      const target = document.getElementById(hash.slice(1));
      target?.scrollIntoView();
      if (hash === "#enquiry") target?.focus({ preventScroll: true });
    } else window.scrollTo({ top: 0, behavior: "instant" });
  }, [pathname, hash, anchorKey]);
  function searchProducts(e) {
    e.preventDefault();
    navigate(
      "/products?q=" +
        encodeURIComponent(e.currentTarget.elements.q.value.trim()),
    );
  }
  return (
    <>
      <header className={home ? "store home" : "store"}>
        <div className="utility">
          <div className="frame row">
            <Link to="/faq#delivery">Delivery</Link>
            <Link to="/faq#returns">Returns</Link>
            <Link to="/faq">FAQ</Link>
            <a className="push row" href={COMPANY.phoneHref}>
              <IconPhone />
              {COMPANY.phone}
            </a>
          </div>
        </div>
        <div className="mast">
          <div className="row">
            <Link to="/">
              <img
                className="wordmark"
                src={home ? "/media/brand.jpg" : "/media/inverse.jpg"}
                alt="Elite Medical home"
              />
            </Link>
            <form role="search" key={search} onSubmit={searchProducts}>
              <input
                type="search"
                name="q"
                aria-label="Search products"
                defaultValue={new URLSearchParams(search).get("q") || ""}
                placeholder="Search equipment and supplies…"
              />
              <button aria-label="Search">
                <span />
              </button>
            </form>
            <div className="row actions">
              <Link to="/request-quote">
                <IconInbox />
                Quote
              </Link>
              <Link to="/cart" aria-live="polite">
                <ShoppingCart /> Cart ({count})
              </Link>
            </div>
          </div>
        </div>
        <nav aria-label="Main navigation">
          <div className="frame row">
            <Link to="/">Home</Link>
            <Link to="/collections">
              <IconMenu />
              Collections
            </Link>
            <Link to="/products">Equipment</Link>
            <Link to="/#services">Services</Link>
            <Link to="/contact#enquiry" className="navEnquiry">
              Make an enquiry
            </Link>
            <Link to="/about">About Us</Link>
            <Link to="/blog">Guides</Link>
            <Link className="push" to="/contact">
              Contact Us
            </Link>
          </div>
        </nav>
      </header>
      <main>
        <Outlet />
      </main>
      <footer className="storeFoot">
        <div className="utility">
          <Link to="/contact">
            Elite Medical Ltd　 •　 Kigali, Rwanda　 •　 {COMPANY.phone}
          </Link>
        </div>
        <div className="frame">
          <div className="footLinks">
            {Object.entries(groups).map(([title, items]) => (
              <div key={title}>
                <h3>{title}</h3>
                {items.map(([label, url]) =>
                  url.startsWith("/") ? (
                    <Link key={label} to={url}>
                      {label}
                    </Link>
                  ) : (
                    <a key={label} href={url}>
                      {label}
                    </a>
                  ),
                )}
              </div>
            ))}
          </div>
          <div className="row footBase">
            <Link to="/">
              <img src="/media/inverse.jpg" width="310" alt="Elite Medical" />
            </Link>
            <small>
              © {new Date().getFullYear()} Elite Medical. All rights reserved.
            </small>
          </div>
        </div>
      </footer>
    </>
  );
}
