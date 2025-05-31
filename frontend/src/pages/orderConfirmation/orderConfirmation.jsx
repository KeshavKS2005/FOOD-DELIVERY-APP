
import React, { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import "./orderConfirmation.css";

const OrderConfirmation = () => {
  const { orderId } = useParams();
  const navigate = useNavigate();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchOrderDetails = async () => {
      const token = localStorage.getItem('token');
      if (!token) {
        navigate('/login');
        return;
      }
      
      if (!orderId) {
          setError("Invalid Order ID.");
          setLoading(false);
          return;
      }

      try {
        
        const response = await fetch(`http://localhost:8080/api/customer/orders/${orderId}`, {
          headers: { 'Authorization': `Bearer ${token}` }
        });

        if (!response.ok) {
          throw new Error("Order not found or access denied.");
        }

        const data = await response.json();
        setOrder(data);
      } catch (err) {
        setError(err.message);
        console.error("Fetch Order Error:", err);
      } finally {
        setLoading(false);
      }
    };

    fetchOrderDetails();
  }, [orderId, navigate]);

  if (loading) return <div className="confirmation-loading">Loading order details...</div>;
  if (error) return <div className="confirmation-error">Error: {error}</div>;
  if (!order) return <div className="confirmation-error">No order data found.</div>;

  return (
    <div className="confirmation-container">
      <div className="confirmation-header">
        <span className="success-icon">Success</span>
        <h2>Order Confirmed Successfully!</h2>
        <p className="order-id-display">Your Order ID: <strong>#{order.order_id}</strong></p>
      </div>

      <div className="order-details-card">
        <h3>Restaurant: {order.restaurant_name}</h3>
        <p className="status-label">Status: <span className={`status-${order.order_status.toLowerCase().replace(' ', '-')}`}>{order.order_status}</span></p>

        <div className="items-summary">
          <h4>Order Items:</h4>
          {order.items.map((item, index) => (
            <div key={index} className="item-row">
              <span>{item.item_name} (x{item.quantity})</span>
              <span>₹{item.price * item.quantity}</span>
            </div>
          ))}
        </div>

        <div className="total-summary">
          <p>Payment Status: <span className="payment-status">Paid (Mock)</span></p>
          <div className="total-amount">
            <strong>Grand Total:</strong>
            <strong>₹{order.amount}</strong>
          </div>
        </div>
      </div>

      <div className="delivery-info">
        <h4>Delivery Information</h4>
        <p>Deliver To: {order.delivery_address || "No address provided"}</p>
        <p>Estimated Time: Will be updated shortly.</p>
      </div>

      <button className="track-btn" onClick={() => navigate('/')}>
        Continue Browsing
      </button>
    </div>
  );
};

export default OrderConfirmation;