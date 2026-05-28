import { InventoryItem } from "../../types/ProductTypes";
import { useCountdown } from "../../../src/hooks/useCountdown";
import { ShoppingListDTO } from "../../types/ShoppingListTypes";
import { ShoppingListAPI } from "../../api/userShoppingListApi";
import { useState, useEffect } from "react";
import AddItemAlert from "./GlobalAlert";
import { AlertContextType, useAlertContext } from "../../context/AlertContext";
import { ShoppingListSharedUsers } from "../../types/SharingListType";
import { ListSharingAPI } from "../../api/listSharingAPI";
import { PermissionType } from "../../types/SharingListType";
import { useNavigate } from "react-router-dom";
import "../../styles/Home.css"
type Props = {
  promotion: InventoryItem;
  isSeasonal:boolean
};

export default function UserPromotionCard({ promotion,isSeasonal }: Props) {
  const [lists, setLists] = useState<ShoppingListDTO[]>([]);
  const [selectedListId, setSelectedListId] = useState<number>();
 
  const navigate=useNavigate();
  const { showAlert } = useAlertContext() as AlertContextType
const [sharedlists,setSharedLists]=useState<ShoppingListSharedUsers[]>([]);
  useEffect(() => {
    loadlists();
    loadshared();
  }, [])


  const loadlists = async () => {
    const res = await ShoppingListAPI.getUserLists();
    if (res.success) {
      setLists(res.data ?? []);
      
    }
   


  }

  const recurring_list= lists.filter(list=>list.recurring);
  
  const loadshared = async () => {
      const res = await ListSharingAPI.getUserShares();
      if (res.success) { 
        setSharedLists(res.data.filter((share:ShoppingListSharedUsers)=>share.permission===PermissionType.UPDATE)) 
      
      };
    }

  const handleAdd = async () => {
    if (!selectedListId) return;
    const res = await ShoppingListAPI.addToLists(selectedListId, promotion.product.id);
    if (res.success) {
      showAlert({ type: "success", duration: 3000, message: "Product added to list" })

    }
  }
  const handleView = () => {
    navigate(`/products/${promotion.product.id}`)
  }
  const countdown=useCountdown(promotion.promotion!.endDate);
  
  return (
    <div className="col" >
      {/* {showSuccess && <AddItemAlert message="Product Added Successfully"></AddItemAlert>} */}
      <div className="card border-warning h-100 shadow-sm">

        <div className="card-body" style={{ backgroundColor: 'honeydew' }}>
          
          <img src={require(`../../assets/${promotion.product.id}.png`)}
            className="card-img-top"
            style={{ height: "180px", objectFit: "cover" }}></img>
          <h5 className="card-title text-center">{promotion.product.name}     {promotion.promotion?.isSeasonal &&(
            <span className="seasonal-badge"><i className="bi bi-leaf-fill">{"  "}</i>Seasonal</span>
          )}</h5>
          {!isSeasonal && (<>
          <h5 className="card-title text-primary">Grab this deal!!</h5>
          <h5>Available on:    {promotion.store.name}</h5>

          <p className="text-muted text-decoration-line-through text-danger">
            ₹{promotion.price}
          </p>

          <h5 className="text-success">

            ₹{promotion.price - promotion.price * (promotion.promotion!.percentage / 100)}

          </h5>

          <p className="text-success fw-bold">
            {promotion.promotion!.percentage}% Off
          </p>
          <div className="promotion-banner">
            <span className="label text-danger">Promotion ends in:</span>
            <span className="time">{countdown}</span>
          </div>
 </>)}
          
       

          <select className="form-select mb-2"
            onChange={(e) => { setSelectedListId(Number(e.target.value)) }}>
            <option value="" key={0}>Select List</option>
            {!isSeasonal ? (
            <>
            {lists.map((l) => (
              <option key={l.id} value={l.id}>{l.name}</option>
            ))}
            {sharedlists.map((share)=>(
                 <option key={share.shoppingList.id} value={share.shoppingList.id}>{share.shoppingList.name} (Shared)</option>
              ))}
              </>
            ):(
              <>

               {recurring_list.map((l) => (
              <option key={l.id} value={l.id}>{l.name} --Recurring List</option>
            ))}
           
          </>
            )
            }
          </select>

          {/* <input
            type="number"
            defaultValue={1}
            className="form-control mb-2"
          /> */}

          <button className="btn btn-success w-100 mb-2" disabled={!selectedListId} onClick={handleAdd}>
            Add to List
          </button>
          <button className="btn btn-outline-primary w-100" onClick={handleView}>
              View Product
            </button>
        </div>

      </div>
    </div>
  );
}