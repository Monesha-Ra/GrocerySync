import { FC, ReactNode } from "react"
import { Navigate, Outlet } from "react-router-dom"
import { UserRole } from "../../types/AuthTypes"
import Navbar from "../Global/AdminNavbar"
import { LocalStorage } from "../../utils/localStorage"

type Props = {
    role?: UserRole,
}

const ProtectedRoute: FC<Props> = ({ role }) => {
    const auth_token = LocalStorage.getAuthToken()
    const user_role = LocalStorage.getUserRole()

    if (!auth_token) return <Navigate to={"/auth/login"} />

    if (role && user_role !== role) return <Navigate to={"/"} />

    return <Outlet />
}

export default ProtectedRoute