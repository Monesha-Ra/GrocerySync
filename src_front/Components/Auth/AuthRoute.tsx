import { FC, ReactNode } from "react"
import { Navigate } from "react-router-dom"

type Props = {
    children: ReactNode
}

const AuthRoute: FC<Props> = ({ children }) => {
    const auth_token = localStorage.getItem("auth_token")
    return auth_token ? <Navigate to={"/"} /> : <> {children}</>
}

export default AuthRoute