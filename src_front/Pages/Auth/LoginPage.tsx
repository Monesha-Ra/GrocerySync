import { ChangeEvent, FC, SubmitEventHandler, useState } from "react"
import { LoginRequest } from "../../types/AuthTypes";
import { AuthAPI } from "../../api/authApi";
import { replace, useNavigate } from "react-router-dom";
import '../../styles/LoginPage.css'
import AddItemAlert from "../../Components/Global/GlobalAlert";
import { AlertContextType, useAlertContext } from "../../context/AlertContext";
type Props = {}

const LoginPage: FC<Props> = () => {
  const [formData, setFormData] = useState<LoginRequest>({ email: "", password: "" });
  const [error, setError] = useState<string>("");
  const [isLoading, setIsLoading] = useState<boolean>(false);

  const { showAlert } = useAlertContext() as AlertContextType

  const nav = useNavigate()

  const handleChange = (e: ChangeEvent<HTMLInputElement>) => {
    const name: string = e.target.name;
    const value: string = e.target.value;
    setFormData((prev) => ({ ...prev, [name]: value }))
  }

  const handleSubmit: SubmitEventHandler<HTMLFormElement> = async (e) => {
    setIsLoading(true);
    e.preventDefault();
    setError("")

    const result = await AuthAPI.login(formData);
    setIsLoading(false)

    if (result.success) {
      nav("/inventory", { replace: true })
    } else {
      showAlert({ message: result.error, type: "danger" });
    }

  }



  return (
    <>
      <AddItemAlert />
      <div className="login-container">

        <div className="row justify-content-center">
          <div className="col-md-5 col-lg-4">


            <div className="card border-0 shadow-lg rounded-4 overflow-hidden">
              <div className="card-body p-5 login-box">

                <div className="text-center mb-4">
                  <h2 className="fw-bold text-dark">Grocery<span className="text-success">Sync</span></h2>
                  <p className="text-muted small"><b>Your Everyday needs met here</b></p>
                </div>

                <form onSubmit={handleSubmit}>

                  <div className="mb-3">
                    <label className="form-label small fw-semibold text-secondary">Email Address</label>
                    <input
                      type="email"
                      name="email"
                      className="form-control form-control-lg border-2 bg-light shadow-none"
                      style={{ fontSize: '0.9rem' }}
                      placeholder="name@example.com"
                      value={formData.email}
                      onChange={handleChange}
                    />
                  </div>


                  <div className="mb-4">
                    <label className="form-label small fw-semibold text-secondary d-flex justify-content-between">
                      Password
                      {/* <a href="#" className="text-decoration-none text-success x-small" style={{ fontSize: '0.75rem' }}>Forgot?</a> */}
                    </label>
                    <input
                      type="password"
                      name="password"
                      className="form-control form-control-lg border-2 bg-light shadow-none"
                      style={{ fontSize: '0.9rem' }}
                      placeholder="••••••••"
                      value={formData.password}
                      onChange={handleChange}
                    />
                  </div>


                  <button
                    type="submit"
                    className="btn btn-success btn-lg w-100 fw-bold shadow-sm mb-3 py-2"
                    disabled={!formData.email || formData.password.length < 6 || isLoading}
                  >
                    {isLoading ? "Logging in" : "Login"}
                  </button>


                  {/* {error && (
                    <div className="alert alert-danger py-2 small text-center border-0 shadow-sm" role="alert">
                      {error}
                    </div>
                  )} */}


                  {/* <div className="text-center mt-4">
              <p className="text-muted small">Don't have an account? <a href="#" className="text-success fw-bold text-decoration-none">Sign up</a></p>
              </div> */}
                </form>

              </div>
            </div>

           
          </div> <p className="ultra-bold">© 2026 GrocerySync. All rights reserved.</p>
        </div>
        
      </div>
       
        
    </>
  )
}

export default LoginPage