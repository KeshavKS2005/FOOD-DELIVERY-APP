import React, { useEffect } from "react";
import { useNavigate, Link } from "react-router-dom";
import deliveryRiderImg from "../../assets/delivery-rider.png";
import "./DeliveryHome.css";

function DeliveryHome() {
  const navigate = useNavigate();
  const token = localStorage.getItem("deliveryToken");

  useEffect(() => {
    if (token) navigate("/delivery/dashboard");
  }, [token, navigate]);

  return (
    <div className="delivery-home-wrapper">
      <div className="delivery-home-glass">
        <div className="delivery-home-content">
          <div className="delivery-badge">For Partners</div>
          <h1 className="delivery-title">Drive with Us,<br/>Deliver Smiles.</h1>
          <p className="delivery-subtitle">
            Join our elite fleet of delivery partners. Enjoy flexible timings, reliable earnings, and be the hero of hungry customers.
          </p>
          <div className="delivery-actions">
            <Link to="/delivery/login" className="btn-modern btn-primary">
              Partner Login
            </Link>
            <Link to="/delivery/register" className="btn-modern btn-secondary">
              Apply Now
            </Link>
          </div>
        </div>
        <div className="delivery-home-illustration">
          <img src={deliveryRiderImg} alt="Delivery Rider" className="floating-img" />
        </div>
      </div>
    </div>
  );
}

export default DeliveryHome;
