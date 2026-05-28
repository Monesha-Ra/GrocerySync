import { useEffect, useState, KeyboardEvent } from "react";
import { motion, AnimatePresence } from "framer-motion";
import { userAPI } from "../../api/userAPI";
import { UserDTO } from "../../types/ShoppingListTypes";
import { TagDTO } from "../../types/ProductTypes";
import { useNavigate } from "react-router-dom";
import { useAlertContext } from "../../context/AlertContext";
import BudgetPage from "../Budget/BudgetPage";
import { Messages } from "../../utils/messages";
export default function Profile() {
  const [user, setUser] = useState<UserDTO | null>(null);
  const [tags, setTags] = useState<TagDTO[]>([]);
  const [selectTag, setSelectTag] = useState<string>("");
  const [customTag, setCustomTag] = useState<string>("");
  const [showBudgetModal,setShowBudgetModal]=useState(false);
  const [isLoading, setIsLoading] = useState<boolean>(false);
  const alert=useAlertContext();
  const navigate = useNavigate();
  useEffect(() => {
    fetchData();
  }, []);
  const fetchData = async (): Promise<void> => {
    const response = await userAPI.getProfile();
    const response_tags = await userAPI.getAllTags();
    setUser(response.data);
    setTags(response_tags.data);
  };
  const handleAddSelected = async (): Promise<void> => {
    if (!selectTag) return;
    setIsLoading(true);
    const response = await userAPI.addTag(selectTag);
    if (response.success) {
     
       alert?.showAlert({ message: Messages.Dietary_preference_add, type: "success" });
      
      setSelectTag("");
    }
    await fetchData();
    setIsLoading(false);
  };
  const handleAddCustom = async (): Promise<void> => {
    if (!customTag.trim()) return;


    const validTag=/^[A-Za-z]+$/
    if (!validTag.test(customTag)){
      alert?.showAlert({ message: Messages.Custom_preference_add_invalid, type: "danger" });
      return;
    }
    setIsLoading(true);
    const response = await userAPI.addTag(customTag.trim());
    if (response.success) {
      
       alert?.showAlert({ message: Messages.Custom_preference_add, type: "success" });
     
      setCustomTag("");
    }
    await fetchData();
    setIsLoading(false);
  };
  const handleKeyPress = (e: KeyboardEvent<HTMLInputElement>): void => {
    if (e.key === 'Enter') {
      handleAddCustom();
    }
  };
  if (!user) {
    return (
      <div className="d-flex justify-content-center align-items-center min-vh-100">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
      </div>
    );
  }
  const availableTags = tags.filter(
    (tag: TagDTO) => !user.tags.find((t: TagDTO) => t.name === tag.name)
  );
  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-lg-6">
         
          {/* <AnimatePresence>
            {msg && (
              <motion.div
                initial={{ opacity: 0, y: -20 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -20 }}
                transition={{ duration: 0.3 }}
                className="alert alert-success d-flex align-items-center shadow-sm"
                role="alert"
              >
                <span className="me-2">✅</span>
                {msg}
              </motion.div>
            )}
          </AnimatePresence> */}
         
          <motion.div 
            className="card border-0 shadow-sm mb-4"
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.3 }}
          >
            <div className="card-body">
              <div className="d-flex align-items-center mb-4">
                <div 
                  className="rounded-circle bg-primary d-flex align-items-center justify-content-center me-3" 
                  style={{ width: "60px", height: "60px" }}
                >
                  <span className="text-white h4 mb-0">
                    {user.name.charAt(0).toUpperCase()}
                  </span>
                </div>
                <div> 
                 
                  <h4 className="mb-1">{user.name}</h4>
                  
                  <p className="text-muted mb-0">
                    <svg className="me-1" width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
                      <path d="M0 4a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H2a2 2 0 0 1-2-2V4Zm2-1a1 1 0 0 0-1 1v.217l7 4.2 7-4.2V4a1 1 0 0 0-1-1H2Zm13 2.383-4.708 2.825L15 11.105V5.383Zm-.034 6.876-5.64-3.471L8 9.583l-1.326-.795-5.64 3.47A1 1 0 0 0 2 13h12a1 1 0 0 0 .966-.741ZM1 11.105l4.708-2.897L1 5.383v5.722Z"/>
                    </svg>
                    {user.email}
                  </p>
               <div style={{marginLeft:'320px',marginTop:'0px'}}>
                  <button className="btn btn-dark h-25"  onClick={()=>setShowBudgetModal(prev=>!prev)}>
                    {showBudgetModal?"Close":"Set Budget"}
                  </button>
                  </div>
               
              
                  
                </div>
              </div>
            </div>
          </motion.div>
        
          {showBudgetModal  && 
            <BudgetPage show={showBudgetModal} onclose={()=>setShowBudgetModal(false)}/>
          }
        
          <motion.div 
            className="card border-0 shadow-sm mb-4"
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.3, delay: 0.1 }}
          >
            <div className="card-body">
              <h5 className="card-title mb-3">
                <span className="me-2">🥗</span>
                Your Dietary Preferences
              </h5>
             
              <div className="mb-4">
                {user.tags.length > 0 ? (
                  <div className="d-flex flex-wrap gap-2">
                    <AnimatePresence>
                      {user.tags.map((tag: TagDTO) => (
                        <motion.span
                          key={tag.id}
                          className="badge bg-light text-dark border d-flex align-items-center gap-2 py-2 px-3"
                          initial={{ scale: 0 }}
                          animate={{ scale: 1 }}
                          exit={{ scale: 0 }}
                          transition={{ type: "spring", stiffness: 500, damping: 30 }}
                          whileHover={{ scale: 1.05 }}
                        >
                          {tag.name}
                        </motion.span>
                      ))}
                    </AnimatePresence>
                  </div>
                ) : (
                  <div className="text-center py-4 text-muted">
                    <p className="mb-0">No dietary preferences set yet</p>
                    <small>Add some to personalize your experience</small>
                  </div>
                )}
              </div>
              <hr />
             
              <div className="mb-4">
                <label className="form-label fw-semibold">Choose from existing</label>
                <div className="d-flex gap-2">
                  <select 
                    className="form-select"
                    value={selectTag}
                    onChange={(e: React.ChangeEvent<HTMLSelectElement>) => setSelectTag(e.target.value)}
                  >
                    <option value="">Select a dietary preference...</option>
                    {availableTags.map((tag: TagDTO) => (
                      <option key={tag.id} value={tag.name}>
                        {tag.name}
                      </option>
                    ))}
                  </select>
                  <button 
                    className="btn btn-success d-flex align-items-center gap-2"
                    disabled={!selectTag || isLoading}
                    onClick={handleAddSelected}
                  >
                    {isLoading ? (
                      <span className="spinner-border spinner-border-sm" role="status" />
                    ) : (
                      <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
                        <path d="M8 4a.5.5 0 0 1 .5.5v3h3a.5.5 0 0 1 0 1h-3v3a.5.5 0 0 1-1 0v-3h-3a.5.5 0 0 1 0-1h3v-3A.5.5 0 0 1 8 4z"/>
                      </svg>
                    )}
                    Add
                  </button>
                </div>
              </div>
             
              <div>
                <label className="form-label fw-semibold">Or create your own</label>
                <div className="d-flex gap-2">
                  <input
                    type="text"
                    className="form-control"
                    placeholder="e.g., Keto, Paleo, Low-carb..."
                    value={customTag}
                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => setCustomTag(e.target.value)}
                    onKeyPress={handleKeyPress}
                  />
                  <button
                    className="btn btn-primary d-flex align-items-center gap-2"
                    disabled={!customTag.trim() || isLoading}
                    onClick={handleAddCustom}
                  >
                    {isLoading ? (
                      <span className="spinner-border spinner-border-sm" role="status" />
                    ) : (
                      <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
                        <path d="M8 4a.5.5 0 0 1 .5.5v3h3a.5.5 0 0 1 0 1h-3v3a.5.5 0 0 1-1 0v-3h-3a.5.5 0 0 1 0-1h3v-3A.5.5 0 0 1 8 4z"/>
                      </svg>
                    )}
                    Create
                  </button>
                </div>
              </div>
            </div>
          </motion.div>
          {/* Spending History Button */}
          <div className="mt-3 text-center">
            <button
              className="btn btn-outline-primary"
              onClick={() => navigate("/spendinghistory")}
            >
              📊 View Spending Analytics
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}