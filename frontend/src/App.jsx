import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import './App.css';

import { CartProvider } from "./context/CartContext";

import { CustomerLayout, PartnerLayout, DeliveryLayout } from "./components/Layouts/Layouts";

import HomePage from "./pages/HomePage/HomePage";
import Register from "./pages/register/register";
import Login from "./pages/login/login";
import Cart from "./pages/cart/cart";
import Checkout from "./pages/checkout/checkout";
import MyOrders from "./pages/MyOrders/MyOrders";
import RestaurantPage from "./pages/RestaurantPageTemp/restaurantpage";
import OrderConfirmation from "./pages/orderConfirmation/orderConfirmation"; 
import Profile from "./pages/profile/Profile";

import RegisterPartner from "./pages/partnerRegister/registerPartner";
import RegisterLogin from "./pages/partnerLogin/PartnerLogin";
import Partner from "./pages/partner/partner";
import MenuManager from "./pages/MenuManager/MenuManager";
import KitchenOrder from "./pages/kitchenorders/kitchenorder";
import PartnerDashboard from "./pages/dashboard/dashboard";

import DeliveryLogin from "./pages/DeliveryLogin/DeliveryLogin";
import DeliveryRegister from "./pages/DeliveryRegister/DeliveryRegister";
import DeliveryDashboard from "./pages/DeliveryDashboard/DeliveryDashboard";
import DeliveryHome from "./pages/DeliveryHome/DeliveryHome";


import PaymentSuccess from "./pages/PaymentSuccess";
import PaymentCancel from "./pages/PaymentCancel";

const NotFound = () => (
    <div style={{ textAlign: 'center', padding: '100px', fontSize: '50px' }}>
        <h2>404 - Page Not Found</h2>
        <p>Sorry, the page you are looking for does not exist.</p>
    </div>
);

function App() {
    return (
        <CartProvider>
            <Router>
                <Routes>

                    <Route element={<CustomerLayout />}>
                        <Route path="/" element={<HomePage />} />
                        <Route path="/register" element={<Register />} />
                        <Route path="/login" element={<Login />} />
                        <Route path="/cart" element={<Cart />} />
                        <Route path="/checkout" element={<Checkout />} />
                        <Route path="/my-orders" element={<MyOrders />} />
                        <Route path="/restaurant/:id" element={<RestaurantPage />} />
                        <Route path="/order-confirmation/:orderId" element={<OrderConfirmation />} /> 
                        <Route path="/profile" element={<Profile />} />
                    </Route>

                    <Route path="/partner" element={<PartnerLayout />}>
                        <Route index element={<Partner />} />
                        <Route path="register" element={<RegisterPartner />} />
                        <Route path="login" element={<RegisterLogin />} />
                        <Route path="menu" element={<MenuManager />} />
                        <Route path="orders" element={<KitchenOrder />} />
                        <Route path="dashboard" element={<PartnerDashboard />} />
                    </Route>

                    <Route path="/delivery" element={<DeliveryLayout />}>
                        <Route index element={<DeliveryHome />} />
                        <Route path="login" element={<DeliveryLogin />} />
                        <Route path="register" element={<DeliveryRegister />} />
                        <Route path="dashboard" element={<DeliveryDashboard />} />
                    </Route>

                    
                    <Route path="/payment-success" element={<PaymentSuccess />} />
                    <Route path="/payment-cancel" element={<PaymentCancel />} />
                    
                    {/* General 404 Handler */}
                    <Route path="*" element={<NotFound />} />


                </Routes>
            </Router>
        </CartProvider>
    );
}

export default App;