import React, { useState } from "react";
import './register.css';
import { useNavigate, Link } from "react-router-dom";
import bgBurger from "../../assets/bg_burger.png";

const Register = () => {
    const navigate = useNavigate();
    const [inputs, setInputs] = useState({
        customer_name: "",
        email: "",
        password: "",
        phone: "",
        address: "",
        pincode: ""
    });
    const [errorMsg, setErrorMsg] = useState("");

    const handleChange = (e) => {
        setInputs({ ...inputs, [e.target.name]: e.target.value });
    };

    const SubmitForm = async (e) => {
        e.preventDefault();
        try {
            const response = await fetch("http://localhost:8080/auth/register", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(inputs),
            });

            const parsedRes = await response.json();
            console.log(parsedRes);

            if (response.ok) {
                setErrorMsg("");
                alert("Registration Successful");
                navigate('/login');
            } else {
                setErrorMsg(parsedRes.error);
            }
        } catch (err) {
            console.log(err);
            setErrorMsg("Network Error");
        }
    };

    return (
        <div className="register-container" style={{ backgroundImage: `url(${bgBurger})` }}>
            <div className="register-overlay">
                <div className="register-card">
                    <form onSubmit={SubmitForm} className="register-form">
                        <h2>Create an Account</h2>
                        <p className="subtitle">Sign up to start ordering</p>
                        
                        {errorMsg && <span className="error-text">{errorMsg}</span>}

                        <div className="input-group">
                            <input type="text" name="customer_name" placeholder="Full Name"
                                value={inputs.customer_name} onChange={handleChange} required />
                        </div>

                        <div className="input-group">
                            <input type="email" name="email" placeholder="Email Address"
                                value={inputs.email} onChange={handleChange} required />
                        </div>

                        <div className="input-group">
                            <input type="password" name="password" placeholder="Password"
                                value={inputs.password} onChange={handleChange} required />
                        </div>

                        <div className="input-row">
                            <div className="input-group">
                                <input type="text" name="phone" placeholder="Phone Number"
                                    value={inputs.phone} onChange={handleChange} required />
                            </div>
                            <div className="input-group">
                                <input type="text" name="pincode" placeholder="Pincode"
                                    value={inputs.pincode} onChange={handleChange} required />
                            </div>
                        </div>

                        <div className="input-group">
                            <input type="text" name="address" placeholder="Full Address"
                                value={inputs.address} onChange={handleChange} required />
                        </div>

                        <button type="submit" className="register-btn">Register</button>
                        
                        <div className="register-footer">
                            <p>Already have an account? <Link to="/login">Sign In</Link></p>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default Register;
