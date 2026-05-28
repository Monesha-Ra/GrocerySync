
import { useEffect, useState } from "react";
import { ProductDTO } from "../../types/ProductTypes";
import { ShoppingListDTO } from "../../types/ShoppingListTypes";
import { ShoppingListAPI } from "../../api/userShoppingListApi";
import { Link, useNavigate } from "react-router-dom";
import AddItemAlert from "./GlobalAlert";
import { AlertContextType, useAlertContext } from "../../context/AlertContext";
import { PermissionType, ShoppingListSharedUsers } from "../../types/SharingListType";
import { ListSharingAPI } from "../../api/listSharingAPI";
import "../../Components/Global/Global.css"
import { Messages } from "../../utils/messages";

type Props = {
  product: ProductDTO;
  isFavourite: boolean;
  handleFavourite: (id: number) => void;
}



export default function UserProductCard({ product, isFavourite, handleFavourite }: Props) {

  const navigate = useNavigate();
  const [lists, setLists] = useState<ShoppingListDTO[]>([]);
  const [selectedListId, setSelectedListId] = useState<number>();
  //const [isSelected, setIsSelected] = useState<boolean>();
  const [showSuccess, setShowSuccess] = useState(false);
   const [sharedlists,setSharedLists]=useState<ShoppingListSharedUsers[]>([])
  const { showAlert } = useAlertContext() as AlertContextType;

  useEffect(() => {
    loadlists();
    loadshared();
  }, [])


  const loadlists = async () => {
    const res = await ShoppingListAPI.getUserLists();
    if (res.success) { setLists(res.data ?? []) ;};
  }
  const loadshared = async () => {
    const res = await ListSharingAPI.getUserShares();
    if (res.success) { 
      setSharedLists(res.data.filter((share:ShoppingListSharedUsers)=>share.permission===PermissionType.UPDATE)) 
    
    };
  }

  const handleAdd = async () => {
    if (!selectedListId) return;
    const res = await ShoppingListAPI.addToLists(selectedListId, product.id);
    if (res.success) {
      showAlert({ type: "success", duration: 3000, message: Messages.Product_List_Add })
    }
  }
  const handleView = () => {
    navigate(`/products/${product.id}`)
  }

  return (
    <div className="col h-100 w-100" >

      {/* {showSuccess && <AddItemAlert message="Product Added Successfully"></AddItemAlert>} */}
      <div className="card h-100 shadow-sm" >

        <img
          src={require(`../../assets/${product.id}.png`)}
          className="object-fit-cover card-img-top"
         
        />

        <div className="card-body">
          <h5 className="card-title">{product.name}</h5>
          <p className="card-text small text-muted">
            {product.description}
          </p>
          <button className="btn-light border-0" onClick={() => { handleFavourite(product.id) }} style={{ marginLeft: '94.5%' }}>
            <i className={`bi ${isFavourite ? "bi-heart-fill text-danger" : "bi-heart"}`}></i>
          </button>
          <div>
            <select className="form-select mb-2"
              onChange={(e) => { setSelectedListId(Number(e.target.value)) }}>
              <option value="" key={0}>Select List</option>
              {lists.map((l) => (
                <option key={l.id} value={l.id}>{l.name}</option>
              ))}
              {sharedlists.map((share)=>(
                 <option key={share.shoppingList.id} value={share.shoppingList.id}>{share.shoppingList.name}---Shared</option>
              ))}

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
    </div>
  );
}