import { Outlet } from "react-router-dom";

import Navbar from "../Navbar/Navbar";
import PartnerNavbar from "../Navbar/PartnerNavbar";
import DeliveryNavbar from "../Navbar/DeliveryNavbar";
export const CustomerLayout = () =>{
    return (
        <>
            <Navbar/>
            <div className="customer-content">
                <Outlet/>
            </div>

        </>
    )
}
export const PartnerLayout = () =>{
    return (
        <>
            <PartnerNavbar/>
            <div className="partner-content">
                <Outlet/>
            </div>
        </>
    )
}
export const DeliveryLayout = () => {
    return (
        <>
            <DeliveryNavbar /> 
            <div className="delivery-content">
                <Outlet />
            </div>
        </>
    )
}