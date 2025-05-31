import React, { useState, useEffect, useRef } from 'react';
import './registerPartner.css';
import { useNavigate } from 'react-router-dom';

function Register() {
    const navigate = useNavigate();
    const [formData, setFormData] = useState({
        restaurant_name: '',
        email: '',
        phone: '',
        password: '',
        cuisine_type: '',
        openingtime: '',
        closingtime: '',
        street_address: '',
        city: '',
        pincode: '',
        lat: '',
        long: '',
        image_url: ''
    });
    const [loading, setLoading] = useState(false);
    const [imgUploading, setImgUploading] = useState(false);
    const fileInputRef = useRef(null);
    const [geoStatus, setGeoStatus] = useState('detecting'); // 'detecting' | 'ok' | 'error'

    useEffect(() => {
        if (!navigator.geolocation) {
            setGeoStatus('error');
            return;
        }
        navigator.geolocation.getCurrentPosition(
            (pos) => {
                setFormData(prev => ({
                    ...prev,
                    lat: pos.coords.latitude.toString(),
                    long: pos.coords.longitude.toString()
                }));
                setGeoStatus('ok');
            },
            () => setGeoStatus('error')
        );
    }, []);

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };
    const handleImageUpload = async (e) => {
        const file = e.target.files[0];
        if (!file) return;
        setImgUploading(true);
        try {
            const fd = new FormData();
            fd.append('file', file);
            const res = await fetch('http://localhost:8080/api/upload/restaurant-image', {
                method: 'POST',
                body: fd
            });
            const data = await res.json();
            if (res.ok) {
                setFormData(prev => ({ ...prev, image_url: data.url }));
            } else {
                alert(data.msg || 'Image upload failed');
            }
        } catch (err) {
            alert('Could not upload image');
        } finally {
            setImgUploading(false);
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!formData.restaurant_name || !formData.email || !formData.password) {
            return alert('Please fill in all required fields.');
        }
        setLoading(true);
        try {
            const payload = {
                ...formData,
                lat: formData.lat ? parseFloat(formData.lat) : null,
                long: formData.long ? parseFloat(formData.long) : null,
            };

            const response = await fetch('http://localhost:8080/restaurantsauth/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            const data = await response.json();
            if (response.ok) {
                alert('Registration Successful! Please login.');
                navigate('/partner/login');
            } else {
                alert(data.msg || 'Registration failed');
            }
        } catch (err) {
            console.error('Register error:', err);
            alert('Could not connect to server');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="partner-register">
            <h2>Grow your Business with SRK</h2>

            <form className="inputs" onSubmit={handleSubmit}>
                {/* ── Restaurant Info ── */}
                <input
                    type="text"
                    name="restaurant_name"
                    className="rest-name"
                    placeholder="Restaurant Name *"
                    value={formData.restaurant_name}
                    onChange={handleChange}
                    required
                />
                <input
                    className="hinputs"
                    type="email"
                    name="email"
                    placeholder="Official Email *"
                    value={formData.email}
                    onChange={handleChange}
                    required
                />
                <input
                    className="hinputs"
                    type="text"
                    name="phone"
                    placeholder="Phone Number"
                    value={formData.phone}
                    onChange={handleChange}
                />
                <input
                    className="hinputs"
                    type="password"
                    name="password"
                    placeholder="Create Password *"
                    value={formData.password}
                    onChange={handleChange}
                    required
                />
                <input
                    className="hinputs"
                    type="text"
                    name="cuisine_type"
                    placeholder="Cuisine Type (e.g. Indian, Chinese)"
                    value={formData.cuisine_type}
                    onChange={handleChange}
                />

                <div className="time-row">
                    <div className="time-group">
                        <label>Opening Time</label>
                        <input
                            className="time"
                            type="time"
                            name="openingtime"
                            value={formData.openingtime}
                            onChange={handleChange}
                        />
                    </div>
                    <div className="time-group">
                        <label>Closing Time</label>
                        <input
                            className="time"
                            type="time"
                            name="closingtime"
                            value={formData.closingtime}
                            onChange={handleChange}
                        />
                    </div>
                </div>

                {/* ── Location ── */}
                <div className="section-divider">
                    <span> Restaurant Location</span>
                </div>

                <input
                    className="hinputs"
                    type="text"
                    name="street_address"
                    placeholder="Street Address"
                    value={formData.street_address}
                    onChange={handleChange}
                />

                <div className="address-row">
                    <input
                        type="text"
                        name="city"
                        className="location-input-city"
                        placeholder="City"
                        value={formData.city}
                        onChange={handleChange}
                    />
                    <input
                        type="text"
                        name="pincode"
                        className="location-input-code"
                        placeholder="Pincode"
                        value={formData.pincode}
                        onChange={handleChange}
                    />
                </div>

                <div className={`geo-status geo-status--${geoStatus}`}>
                    {geoStatus === 'detecting' && ' Detecting your location...'}
                    {geoStatus === 'ok' && ` Location captured (${parseFloat(formData.lat).toFixed(6)}, ${parseFloat(formData.long).toFixed(6)})`}
                    {geoStatus === 'error' && ' Location access denied — coordinates will be empty'}
                </div>

                {/* ── Restaurant Image ── */}
                <div className="section-divider">
                    <span> Restaurant Image</span>
                </div>

                <div className="img-upload-area">
                    {/* Always render hidden input, but only show button when no image yet */}
                    <input
                        ref={fileInputRef}
                        type="file"
                        accept="image/*"
                        onChange={handleImageUpload}
                        style={{ display: 'none' }}
                    />

                    {imgUploading && (
                        <div className="geo-status geo-status--detecting">Uploading image </div>
                    )}

                    {!imgUploading && !formData.image_url && (
                        <button
                            type="button"
                            className="img-upload-label"
                            onClick={() => fileInputRef.current.click()}
                        >
                            Click to upload restaurant photo
                        </button>
                    )}

                    {!imgUploading && formData.image_url && (
                        <div className="img-preview-wrap">
                            <img
                                src={formData.image_url}
                                alt="Restaurant preview"
                                className="img-preview"
                            />
                            <button
                                type="button"
                                className="img-change-btn"
                                onClick={() => {
                                    fileInputRef.current.value = '';
                                    setFormData(prev => ({ ...prev, image_url: '' }));
                                }}
                            >
                                Remove &amp; change
                            </button>
                        </div>
                    )}
                </div>

                <button className="register-btn" type="submit" disabled={loading}>
                    {loading ? 'Registering...' : 'Register as Partner'}
                </button>

                <p className="footer-text">
                    Already have an account?{' '}
                    <span className="link" onClick={() => navigate('/partner/login')}>
                        Login here
                    </span>
                </p>
            </form>
        </div>
    );
}

export default Register;