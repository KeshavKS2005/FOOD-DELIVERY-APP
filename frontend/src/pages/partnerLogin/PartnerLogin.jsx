import React, { useState } from "react";
import './PartnerLogin.css';
import { useNavigate } from "react-router-dom";

function PartnerLogin() {
    const navigate = useNavigate();
    const [formData, setFormData] = useState({
        email: '',
        password: ''
    });

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const handleLogin = async (e) => {
        e.preventDefault();
        try {
           
            const response = await fetch('http://localhost:8080/restaurantsauth/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    email: formData.email,
                    password: formData.password
                })
            });

            
            const data = await response.json();

            if (response.ok) {
                localStorage.setItem('token', data.token);
                alert("Login Successful!");
                console.log(data);
                navigate('/partner/dashboard');
            } 
            else {
               
                console.log("Server Error Response:", data);
                alert(data.msg || "Login Failed");
            }

        } catch (err) {
          
            console.error("Login Network Error:", err);
            alert("Server connection failed");
        }
    }

    return (
        <div className="login-page">
            <div className="partner-login-card">
                <h3 className="headers">Partner Login</h3>
                <p className="sub-text">Enter your credentials</p>

                <form className="login-form">
                    <div className="input-group">
                        <label>Email Address</label>
                        <input
                            type="email"
                            name="email"
                            placeholder="partner@example.com"
                            value={formData.email}
                            onChange={handleChange}
                        />
                    </div>

                    <div className="input-group">
                        <label>Password</label>
                        <input
                            type="password"
                            name="password"
                            placeholder="Enter your password"
                            value={formData.password}
                            onChange={handleChange}
                        />
                    </div>

                    <button className="login-btn" onClick={handleLogin}>Login</button>
                </form>

                <p className="footer-text">
                    Don't have an account? <span className="link" onClick={() => {
                        navigate('../register');
                    }}>Register here</span>
                </p>
            </div>
        </div>
    );
}

export default PartnerLogin;