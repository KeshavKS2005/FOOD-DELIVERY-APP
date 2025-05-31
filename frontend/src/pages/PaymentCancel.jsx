import React from "react";
import { useNavigate } from "react-router-dom";
import "./payment.css";

function PaymentCancel() {
  const navigate = useNavigate();

  return (
    <div className="payment-page">
      <div className="payment-card cancel">
        <span className="payment-icon">😔</span>
        <h2>Payment Cancelled</h2>
        <p>It looks like the payment didn't go through. No worries — your cart is still saved!</p>
        <button className="payment-btn cancel-btn" onClick={() => navigate("/checkout")}>
          Try Again
        </button>
      </div>
    </div>
  );
}

export default PaymentCancel;
