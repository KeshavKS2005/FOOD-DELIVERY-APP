import React, { useState } from "react";
import "./DeliveryRegister.css";
import { useNavigate, Link } from "react-router-dom";

function DeliveryRegister() {
  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
    phone: ""
  });
  const [loading, setLoading] = useState(false);
  const navigate  = useNavigate();
  
  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      const res = await fetch("http://localhost:8080/deliveryauth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(form)
      });

      const data = await res.json();

      if (res.ok) {
        alert("Registered!");
        navigate('../login');
      } else {
        alert(data.msg);
      }
    } catch (err) {
      alert("Server error");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="delivery-auth-wrapper">
      <div className="delivery-auth-card">
        <div className="auth-header">
          <h2>Apply to Deliver</h2>
          <p>Join our team of heroes</p>
        </div>

        <form onSubmit={submit} className="auth-form">
          <div className="input-group">
            <label>Full Name</label>
            <input type="text" name="name" placeholder="John Doe" onChange={change} required />
          </div>

          <div className="input-group">
            <label>Email Address</label>
            <input type="email" name="email" placeholder="john@example.com" onChange={change} required />
          </div>

          <div className="input-group">
            <label>Password</label>
            <input type="password" name="password" placeholder="Create a strong password" onChange={change} required />
          </div>

          <div className="input-group">
            <label>Phone Number</label>
            <input type="tel" name="phone" placeholder="10-digit mobile number" onChange={change} required />
          </div>



          <button type="submit" className="btn-modern btn-primary auth-submit" disabled={loading}>
            {loading ? "Registering..." : "Submit Application"}
          </button>
        </form>

        <div className="auth-footer">
          <p>Already a partner? <Link to="/delivery/login">Login</Link></p>
          <Link to="/delivery" className="back-link">Back to Home</Link>
        </div>
      </div>
    </div>
  );
}

export default DeliveryRegister;
