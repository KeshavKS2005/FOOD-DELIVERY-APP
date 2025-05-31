import React, { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { useCart } from "../context/CartContext";
import "./payment.css";

function PaymentSuccess() {
  const navigate = useNavigate();
  const { clearCart } = useCart();

  useEffect(() => {
    clearCart();
  }, []);

  return (
    <div className="payment-page">
      <div className="payment-card success">
        <span className="payment-icon">🎉</span>
        <h2>Payment Successful!</h2>
        <p>Your order has been placed and the restaurant is preparing your food. Sit tight!</p>
        <button className="payment-btn success-btn" onClick={() => navigate("/my-orders")}>
          Track My Order
        </button>
      </div>
    </div>
  );
}

export default PaymentSuccess;
