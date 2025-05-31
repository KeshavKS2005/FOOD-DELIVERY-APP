import React, { useState } from "react";
import { useCart } from "../../context/CartContext";
import { useNavigate } from "react-router-dom";
import "./checkout.css";

function Checkout() {
  const { cartItems, cartRestaurant, total, clearCart } = useCart();
  const [address, setAddress] = useState("");
  const [pincode, setPincode] = useState("");
  const [confirmLoading, setConfirmLoading] = useState(false);
  const navigate = useNavigate();

  console.log("Cart Items:", cartItems);


  const handlePlaceOrder = async () => {
    if (!cartItems.length) return;

    const token = localStorage.getItem("token");
    if (!token) return alert("Please login first");

    if (!address.trim()) return alert("Please enter a delivery address.");
    if (!pincode.trim()) return alert("Please enter a pincode.");

    setConfirmLoading(true);

    try {
      const payload = {
        restaurant_id: cartRestaurant.id,
        items: cartItems.map((i) => ({
          item_id: i.item_id,
          quantity: i.quantity,
        })),
        address,
        pincode,
        payment_method: "CASH_ON_DELIVERY",
      };

      console.log("Order payload:", payload);

      const res = await fetch("http://localhost:8080/api/customer/orders", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify(payload),
      });

      const data = await res.json();
      console.log("Order response:", data);

      if (res.ok) {
        clearCart();
        alert(`Order placed! Order ID: ${data.order_id}`);
        navigate(`/order-confirmation/${data.order_id}`);
      } else {
        alert(data.msg || "Failed to place order");
      }
    } catch (err) {
      console.error("Order placement error:", err);
      alert("Server error");
    } finally {
      setConfirmLoading(false);
    }
  };

  if (!cartItems.length) {
    return <div className="checkout-empty">No items in cart.</div>;
  }

  return (
    <div className="checkout-page">
      <h2>Checkout</h2>
      <h3>{cartRestaurant?.name}</h3>
      <p>Total Amount: ₹{total}</p>

      <div className="checkout-section">
        <h4>Delivery Address</h4>
        <textarea
          rows="3"
          value={address}
          onChange={(e) => setAddress(e.target.value)}
          placeholder="Enter full address"
        />
        <input
          type="text"
          className="checkout-pincode-input"
          value={pincode}
          onChange={(e) => setPincode(e.target.value)}
          placeholder="Enter 6-digit Pincode"
          style={{ width: "100%", padding: "10px", marginTop: "10px", borderRadius: "5px", border: "1px solid #ccc" }}
        />
      </div>

      <div className="checkout-section">
        <h4>Payment Method</h4>
        <p>
          <strong>Method:</strong> Cash on Delivery (Pay Later)
        </p>
      </div>

      <button
        className="place-order-btn"
        onClick={handlePlaceOrder}
        disabled={confirmLoading}
      >
        {confirmLoading ? "Confirming Order..." : "Place Order"}
      </button>
    </div>
  );
}

export default Checkout;
