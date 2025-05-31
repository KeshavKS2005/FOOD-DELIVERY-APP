import React, { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import "./DeliveryLogin.css";

function DeliveryLogin() {
  const [form, setForm] = useState({ email: "", password: "" });
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);

    const sendLoginRequest = async (lat = null, long = null) => {
      try {
        const payload = { ...form, lat, long };
        const res = await fetch("http://localhost:8080/deliveryauth/login", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload)
        });

      const data = await res.json();

      if (res.ok) {
        localStorage.setItem("deliveryToken", data.token);
        navigate("/delivery/dashboard");
      } else {
        alert(data.msg || "Login failed");
      }
      } catch (err) {
        alert("Server error");
      } finally {
        setLoading(false);
      }
    };

    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (position) => {
          sendLoginRequest(position.coords.latitude, position.coords.longitude);
        },
        (error) => {
          console.error("Error getting location", error);
          sendLoginRequest(); // Proceed without location
        }
      );
    } else {
      sendLoginRequest();
    }
  };

  return (
    <div className="delivery-auth-wrapper">
      <div className="delivery-auth-card">
        <div className="auth-header">
          <h2>Welcome Back</h2>
          <p>Login to your partner account</p>
        </div>

        <form onSubmit={submit} className="auth-form">
          <div className="input-group">
            <label>Email Address</label>
            <input type="email" name="email" placeholder="enter your email" value={form.email} required onChange={handleChange} />
          </div>

          <div className="input-group">
            <label>Password</label>
            <input type="password" name="password" placeholder="enter your password" value={form.password} required onChange={handleChange} />
          </div>

          <button type="submit" className="btn-modern btn-primary auth-submit" disabled={loading}>
            {loading ? "Logging in..." : "Login"}
          </button>
        </form>

        <div className="auth-footer">
          <p>Don't have an account? <Link to="/delivery/register">Apply Now</Link></p>
          <Link to="/delivery" className="back-link">Back to Home</Link>
        </div>
      </div>
    </div>
  );
}

export default DeliveryLogin;
