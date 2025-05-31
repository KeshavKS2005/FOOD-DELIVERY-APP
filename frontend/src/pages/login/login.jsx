import React, { useState } from "react";
import './login.css';
import { useNavigate, Link } from "react-router-dom";
import bgBurger from "../../assets/bg_burger.png";

const Login = () => {
    const navigate = useNavigate();
    const [inputs, setInputs] = useState({
        email: "",
        password: ""
    });
    const [errorMsg, setErrorMsg] = useState("");

    const handleChange = (e) => {
        setInputs({ ...inputs, [e.target.name]: e.target.value });
    };

    const SubmitForm = async (e) => {
        e.preventDefault();
        try {
            const response = await fetch("http://localhost:8080/auth/login", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(inputs),
            });

            const parsedRes = await response.json();
            
            if (response.ok) {
                localStorage.setItem("token", parsedRes.token);
                setErrorMsg("");
                alert("Login Successful");
                navigate('/'); 
            } else {
                setErrorMsg(parsedRes.error);
            }
        } catch (err) {
            console.log(err);
            setErrorMsg("Network Error");
        }
    };

    return (
        <div className="login-container" style={{ backgroundImage: `url(${bgBurger})` }}>
            <div className="login-overlay">
                <div className="login-card">
                    <form onSubmit={SubmitForm} className="login-form">
                        <h2>Welcome Back</h2>
                        <p className="subtitle">Sign in to continue ordering</p>
                        
                        {errorMsg && <span className="error-text">{errorMsg}</span>}

                        <div className="input-group">
                            <input type="email" name="email" placeholder="Email Address"
                                value={inputs.email} onChange={handleChange} required />
                        </div>

                        <div className="input-group">
                            <input type="password" name="password" placeholder="Password"
                                value={inputs.password} onChange={handleChange} required />
                        </div>

                        <button type="submit" className="login-btn">Sign In</button>
                        
                        <div className="login-footer">
                            <p>Don't have an account? <Link to="/register">Sign Up</Link></p>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default Login;
