import { FC } from "react"
import { Link, useNavigate } from "react-router-dom"
import { AuthAPI } from "../../api/authApi"
import { LocalStorage } from "../../utils/localStorage"

type Props = {}

const AdminNavbar: FC<Props> = () => {
    const nav = useNavigate()
    const handleLogout = () => {
        AuthAPI.logout();
        nav("/auth/login", { replace: true })
    }
    return (
        <>
            <nav className="navbar navbar-expand-lg bg-body-tertiary">
                <div className="container-fluid">
                    <Link className="navbar-brand" to="/">GrocerySync : {LocalStorage.getUserName()}</Link>
                    <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
                        <span className="navbar-toggler-icon"></span>
                    </button>
                    <div className="collapse navbar-collapse" id="navbarSupportedContent">
                        <ul className="navbar-nav me-auto mb-2 mb-lg-0">
                            <li className="nav-item">
                                <Link className="nav-link active" aria-current="page" to="/inventory">Inventory</Link>
                            </li>
                            <li className="nav-item">
                                <Link className="nav-link active" aria-current="page" to="/delivery">Delivery</Link>
                            </li>
                            <li className="nav-item">
                                <Link className="nav-link active" aria-current="page" to="/promotions">Promotions</Link>
                            </li>
                            <li className="nav-item">
                                <Link className="nav-link active" aria-current="page" to="/analytics">Analytics</Link>
                            </li>

                        </ul>
                        <div className="d-flex">
                            <button onClick={handleLogout} className="btn btn-outline-danger" type="submit">Logout</button>
                        </div>
                    </div>
                </div>
            </nav>
        </>
    )
}

export default AdminNavbar