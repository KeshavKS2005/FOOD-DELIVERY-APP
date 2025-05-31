import React from "react";
import { Link, useNavigate } from "react-router-dom";
import "./deliveryNavbar.css";

function DeliveryNavbar() {
  const navigate = useNavigate();
  const token = localStorage.getItem("deliveryToken");
  const isLoggedIn = !!token;

  const logout = () => {
    localStorage.removeItem("deliveryToken");
    navigate("/delivery/login");
  };

  return (
    <nav className="delivery-nav">
      <div className="logo">SRK Delivery</div>

      <ul>
        {!isLoggedIn && (
          <>
            <li><Link to="/delivery/login">Login</Link></li>
            <li><Link to="/delivery/register">Register</Link></li>
          </>
        )}

        {isLoggedIn && (
          <>
            <li><Link to="/delivery/dashboard">Dashboard</Link></li>

            <li>
              <button className="logout-btn" onClick={logout}>
                Logout
              </button>
            </li>

            <li>
              <Link to="/" className="switch-btn">
                Switch to Customer
              </Link>
            </li>
          </>
        )}
      </ul>
    </nav>
  );
}

export default DeliveryNavbar;
