import { FC } from "react"
import { UserRole } from "../../types/AuthTypes";
import AdminNavbar from "./AdminNavbar";
import UserNavbarHome from "./UserNavBarHome";
import { Outlet } from "react-router-dom";
import { LocalStorage } from "../../utils/localStorage";
import Home from "../../Pages/User/Home";
import { useState } from "react";
import GlobalAlert from "./GlobalAlert";

type Props = {}

const NavbarLayout: FC<Props> = () => {
    const [searchText,setSearchText]=useState("");
    const [groupByCategory,setGroupByCategory]=useState(false);
    
    const user_role = LocalStorage.getUserRole();
    return (
        <>
            {user_role === UserRole.ADMIN && <AdminNavbar />}
            {user_role === UserRole.USER && < UserNavbarHome setGroupByCategory={setGroupByCategory} setSearchText={setSearchText} groupByCategory={groupByCategory}/>}
            <GlobalAlert />
            <Outlet context={{searchText,groupByCategory,setGroupByCategory}} />
        </>
    )
}

export default NavbarLayout