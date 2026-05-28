import { useEffect, useState, useRef } from "react";
import { useNavigate } from "react-router-dom";
import { axios } from "../../api/axiosInstance";
import { GroceryList, ShoppingListItemDTO } from "../../types/ShoppingListTypes";
import { ListSharingAPI } from "../../api/listSharingAPI";
import { PermissionType } from "../../types/SharingListType";
import { ShoppingListSharedUsers } from "../../types/SharingListType";
import { useAlertContext } from "../../context/AlertContext";
import { TemplateShoppingListAPI } from "../../api/templateShoppingListApi";

import  "../../styles/ListPage.css";
import { TemplateShoppingListDTO } from "../../types/TemplateShoppingListTypes";

import { Messages } from "../../utils/messages";

export default function ListPage() {
  const navigate = useNavigate();
  const [shareModelOpen, setShareModelOpen] = useState(false);
  const [selectedList, setSelectedList] = useState<GroceryList | null>(null);
  const [shareEmail, setShareEmail] = useState("");
  const [permission, setPermission] = useState<PermissionType>(PermissionType.READ);
  const [shareError, setShareError] = useState("");
  const [sharedUsers, setSharedUsers] = useState<ShoppingListSharedUsers[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [searchQuery, setSearchQuery] = useState<string>("");
  const [listItemsMap, setListItemsMap] = useState<{ [key: number]: any[] }>({});
  const [sharedlistItemsMap, setSharedListItemsMap] = useState<{ [key: number]: ShoppingListItemDTO[] }>({});
  const [listToDelete, setListToDelete] = useState<GroceryList | null>(null);
  const [deleteLoading, setDeleteLoading] = useState(false);
  const [ownedLists, setOwnedLists] = useState<GroceryList[]>([]);
  const [showCreateModel, setShowCreateModel] = useState(false);
  const [newListName, setNewListName] = useState("");
  const [sharedlists, setSharedLists] = useState<ShoppingListSharedUsers[]>([]);
  const [shareLoading, setShareLoading] = useState(false);
  const [shareSuccess, setShareSuccess] = useState("");
  const [templates, setTemplates] = useState<TemplateShoppingListDTO[]>([]);

  const alertContext = useAlertContext();
  useEffect(() => {
    fetchOwnedLists();
    fetchSharedLists();
    fetchTemplates();
  }, []);
  const fetchOwnedLists = async () => {
    try {
      setLoading(true);
      const response = await axios.get("/shoppinglists");
      const mappedLists: GroceryList[] = response.data.map((dto: any) => ({
        id: dto.id,
        name: dto.name,
        emoji: dto.tag || "📋",
        count: dto.shoppingListItems ? dto.shoppingListItems.length : 0
      }));
      setOwnedLists(mappedLists);
      const newItemsMap: { [key: number]: any[] } = {};
      response.data.forEach((dto: any) => {
        newItemsMap[dto.id] = dto.shoppingListItems || [];
      });
      setListItemsMap(newItemsMap);
    } catch (error) {
      console.error("Error fetching shopping lists:", error);
    } finally {
      setLoading(false);
    }
  };
  const fetchSharedLists = async () => {
    try {
      const response = await ListSharingAPI.getUserShares();
      if (!response.success) {
        setSharedLists([]);
        return;
      }
      setSharedLists(response.data);
      const sharedData: ShoppingListSharedUsers[] = response.data || [];
      setSharedListItemsMap((prev) => {
        const updatedMap = { ...prev };
        sharedData.forEach((share) => {
          updatedMap[share.shoppingList.id] = share.shoppingList.shoppingListItems || [];
        });
        return updatedMap;
      });
    } catch (error) {
      console.error("Error fetching shopping lists:", error);
    }
  };
  const fetchTemplates = async () => {
    try {
      const response = await TemplateShoppingListAPI.getAllTemplates();
      setTemplates(response);
    }
    catch (err) {
      console.error(err);
    }
  };
  const createList = async () => {
    if (!newListName.trim()) return;
    try {
      const response = await axios.post("/shoppinglists", { name: newListName.trim() });
      const newList: GroceryList = {
        id: response.data.id,
        name: response.data.name,
        emoji: "📋",
        count: 0,
        tag: response.data.tag
      };
      setOwnedLists(prev => [...prev, newList]);
      setNewListName("");
      setShowCreateModel(false);
      alertContext?.showAlert({ message: Messages.List_creation, type: "success" });
    } catch (error) {
      alertContext?.showAlert({ message: String(error), type: "danger" });

      console.error("Error creating list:", error);
    }
  };
  const handleOwnedListClick = (list: GroceryList) => {
    navigate(`/lists/${list.id}/compare`);
  };
  const handleSharedListClick = (shared: ShoppingListSharedUsers) => {
    navigate(`/lists/${shared.shoppingList.id}/shared-users`, {
      state: {
        list: shared.shoppingList,
        readOnly: shared.permission === PermissionType.READ,
        permission: shared.permission
      }
    });
  };
  const openShareModal = async (list: GroceryList) => {
    setSelectedList(list);
    setShareModelOpen(true);
    setShareError("");
    setShareSuccess("");
    
  };
  const shareList = async () => {
    if (!selectedList) return;
    setShareError("");
    setShareSuccess("");
    if (!shareEmail.trim()) {
      setShareError(Messages.Email_requied);
      return;
    }
    if (!validateEmail(shareEmail)) {
      setShareError(Messages.Email_format_error)
      return;
    }
    try {
      setShareLoading(true);
      const response = await ListSharingAPI.shareList(selectedList.id, shareEmail, permission);
      if (!response.success) {
        setShareError(response.error);
         alertContext?.showAlert({ message:response.error, type: "danger" })
        //setShareError(response.error);
        return;
      }
      setShareSuccess(Messages.List_sharing);
      alertContext?.showAlert({ message:Messages.List_sharing, type: "success" });
      const updatedShares = await ListSharingAPI.getShares(selectedList.id);
      if (updatedShares.success) {
        setSharedUsers(updatedShares.data);
      }
      setShareEmail("");
      setPermission(PermissionType.READ);
    } catch (err) {
      console.error(err);
       alertContext?.showAlert({ message:Messages.List_sharing_error, type: "danger" })
      //setShareError(Messages.List_sharing_error);
    } finally {
      setShareLoading(false);
    }
  };
  const handleDeleteRequest = (e: React.MouseEvent, list: GroceryList) => {
    e.stopPropagation();
    setListToDelete(list);
  };
  const handleDelete = async () => {
    if (!listToDelete) return;
    try {
      setDeleteLoading(true);
      await axios.delete(`/shoppinglists/${listToDelete.id}`);
      setOwnedLists((prev) => prev.filter((l) => l.id !== listToDelete.id));
      setListToDelete(null);
      alertContext?.showAlert({ message: Messages.List_delete_success, type: "success" });
    } catch (error) {
      //console.error("Error deleting shopping list", error);
      alertContext?.showAlert({ message: Messages.List_delete_error, type: "danger" });

    } finally {
      setDeleteLoading(false);
    }
  };
  const ThreeDotsMenu = ({ list }: { list: GroceryList }) => {
    const [open, setOpen] = useState(false);
    const menuRef = useRef<HTMLDivElement>(null);
    useEffect(() => {
      const handleClickOutside = (e: MouseEvent) => {
        if (menuRef.current && !menuRef.current.contains(e.target as Node)) {
          setOpen(false);
        }
      };
      if (open) {
        document.addEventListener("mousedown", handleClickOutside);
      }
      return () => document.removeEventListener("mousedown", handleClickOutside);
    }, [open]);
    return (
      <div ref={menuRef} className="menu-container">
        <button
          className="menu-trigger"
          onClick={(e) => {
            e.stopPropagation();
            setOpen(!open);
          }}
        >
          ⋮
        </button>
        {open && (
          <div className="menu-dropdown">
            <button
              className="menu-item"
              onClick={(e) => {
                e.stopPropagation();
                setOpen(false);
                openShareModal(list);
              }}
            >
              Share List
            </button>
            <button
              className="menu-item"
              onClick={(e) => {
                e.stopPropagation();
                setOpen(false);
                navigate(`/lists/${list.id}/view`, { state: { listId: list.id, listName: list.name } });
              }}
            >
              View Shared Users
            </button>
            <button
              className="menu-item"
              onClick={(e) => {
                e.stopPropagation();
                setOpen(false);
                navigate(`/lists/${list.id}/logs`,{state:{listName:list.name}});
              }}
            >
              View Logs
            </button>
            <button
              className="menu-item menu-item-danger"
              onClick={(e) => {
                e.stopPropagation();
                setOpen(false);
                handleDeleteRequest(e, list);
              }}
            >
              Delete List
            </button>
          </div>
        )}
      </div>
    );
  };
  const SharedListMenu = ({ shared }: { shared: ShoppingListSharedUsers }) => {
    const [open, setOpen] = useState(false);
    const menuRef = useRef<HTMLDivElement>(null);
    useEffect(() => {
      const handleClickOutside = (e: MouseEvent) => {
        if (menuRef.current && !menuRef.current.contains(e.target as Node)) {
          setOpen(false);
        }
      };
      if (open) {
        document.addEventListener("mousedown", handleClickOutside);
      }
      return () => document.removeEventListener("mousedown", handleClickOutside);
    }, [open]);
    // if (shared.permission !== PermissionType.UPDATE) {
    //   return null;
    // }
    return (
      <div ref={menuRef} className="menu-container">
        <button
          className="menu-trigger"
          onClick={(e) => {
            e.stopPropagation();
            setOpen(!open);
          }}
        >
          ⋮
        </button>
        {open && (
          <div className="menu-dropdown">
            <button
              className="menu-item"
              onClick={(e) => {
                e.stopPropagation();
                setOpen(false);
                navigate(`/lists/${shared.shoppingList.id}/compare`, {
                  state: {
                    list: {
                      id: shared.shoppingList.id,
                      name: shared.shoppingList.name,
                      emoji: shared.shoppingList.tag || "📋",
                      count: shared.shoppingList.shoppingListItems?.length || 0
                    },
                    selectedItem: null,
                    currentItems: (shared.shoppingList.shoppingListItems || []).map((item) => ({
                      id: item.id,
                      quantity: item.quantity,
                      note: item.notes,
                      product: item.product
                    }))
                  }
                });
              }}
            >
              Checkout
            </button>
          </div>
        )}
      </div>
    );
  };
  const validateEmail = (email: string) => {
    const regex = /^[a-zA-Z0-9._%+-]@gs\.com$/;
    return regex.test(email);
  }
  const filteredOwnedLists = ownedLists.filter(list =>
    list.name.toLowerCase().includes(searchQuery.toLowerCase())
  );
  const filteredSharedLists = sharedlists.filter(shared =>
    shared.shoppingList.name.toLowerCase().includes(searchQuery.toLowerCase())
  );
  const filteredTemplateLists = templates.filter(template => 
    template.name.toLowerCase().includes(searchQuery.toLowerCase())
  )
  
  return (
    <div className="list-page">
      <div className="list-container">
        <div className="page-header">
          <div className="header-left">
            <h1 className="page-title" style={{ color: "#2e7d32" }}>Shopping Lists</h1>
            <p className="page-subtitle">Manage your shopping efficiently</p>
          </div>
          <div className="header-right">
            <input
              placeholder="Search lists..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="search-input"
            />
            <button className="btn-primary" onClick={() => setShowCreateModel(true)}>
              + Create List
            </button>
          </div>
        </div>
        <div className="section">
          <h2 className="section-title">My Lists ({filteredOwnedLists.length})</h2>
          {filteredOwnedLists.length === 0 ? (
            <div className="empty-state">
              <p>No lists found. Create your first list!</p>
            </div>
          ) : (
            <div className="lists-grid">
              {filteredOwnedLists.map(list => (
                <div
                  key={list.id}
                  className="list-card"
                  onClick={() => handleOwnedListClick(list)}
                >
                  <div className="card-header">
                    <span className="card-emoji">{list.emoji}</span>
                    <ThreeDotsMenu list={list} />
                  </div>
                  <h3 className="card-title">{list.name}</h3>
                  <p className="card-count">{list.count} {list.count === 1 ? 'item' : 'items'}</p>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="section">
          <h2 className="section-title">
            Templates ({templates.length})
          </h2>
          {filteredTemplateLists.length === 0 ? (
            <div className="empty-state">
              <p>No templates available</p>
            </div>
          ) : (
            <div className="lists-grid">
              {filteredTemplateLists.map((template) => (
                <div
                  key={template.id}
                  className="list-card"
                  onClick={() => {
                    navigate(
                      `/template-shopping-lists/${template.id}`
                    )
                  }}
                >
                  <div className="card-header">
                    <span className="card-emoji">
                      📦
                    </span>
                  </div>
                  <h3 className="card-title">
                    {template.name}
                  </h3>
                  <p className="card-count">
                    {template.templateShoppingListItems?.length || 0} items
                  </p>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="section">
          <h2 className="section-title">Shared With Me ({filteredSharedLists.length})</h2>
          {filteredSharedLists.length === 0 ? (
            <div className="empty-state">
              <p>No shared lists available</p>
            </div>
          ) : (
            <div className="lists-grid">
              {filteredSharedLists.map(shared => (
                <div
                  key={shared.id}
                  className="list-card shared-card"
                  onClick={() => handleSharedListClick(shared)}
                >
                  <div className="card-header">
                    <span className="card-emoji">{shared.shoppingList.tag || "🤝"}</span>
                    <SharedListMenu shared={shared} />
                  </div>
                  <h3 className="card-title">{shared.shoppingList.name}</h3>
                  <span className={`permission-tag ${shared.permission === PermissionType.READ ? 'read' : 'edit'}`}>
                    {shared.permission === PermissionType.READ ? 'Read Access Only' : 'Update access given'}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
      {showCreateModel && (
        <div className="modal-overlay" onClick={() => setShowCreateModel(false)}>
          <div className="box" onClick={(e) => e.stopPropagation()}>
            <h3>Create Shopping List</h3>
            <input
              value={newListName}
              onChange={(e) => setNewListName(e.target.value)}
              className="modal-input"
              placeholder="Enter list name"
              autoFocus
            />
            <div className="modal-actions">
              <button className="btn-cancel" onClick={() => setShowCreateModel(false)}>Cancel</button>
              <button className="btn-primary" onClick={createList} disabled={newListName.trim().length === 0}>Create</button>
            </div>
          </div>
        </div>
      )}
      {listToDelete && (
        <div className="modal-overlay" onClick={() => setListToDelete(null)}>
          <div className="box" onClick={(e) => e.stopPropagation()}>
            <h3>Delete List</h3>
            <p>Are you sure you want to delete <strong>{listToDelete.name}</strong>?</p>
            <div className="modal-actions">
              <button className="btn-cancel" onClick={() => setListToDelete(null)}>Cancel</button>
              <button className="btn-danger" onClick={handleDelete} disabled={deleteLoading}>
                {deleteLoading ? 'Deleting...' : 'Delete'}
              </button>
            </div>
          </div>
        </div>
      )}
      {shareModelOpen && (
        <div className="modal-overlay" onClick={() => setShareModelOpen(false)}>
          <div className="box" onClick={(e) => e.stopPropagation()}>
            <h3>Share List</h3>
            <label className="modal-label">Email Address</label>
            <input
              placeholder="Enter email"
              value={shareEmail}
              onChange={(e) => {
                setShareEmail(e.target.value)
              }}
              className="modal-input"
              type="email"
            />
            <label className="modal-label">Permission</label>
            <select
              value={permission}
              onChange={(e) => setPermission(e.target.value as PermissionType)}
              className="modal-input"
            >
              <option value={PermissionType.READ}>Read Only</option>
              <option value={PermissionType.UPDATE}>Update</option>
            </select>
            {shareError && <p className="error-text">{shareError}</p>}
            {shareSuccess && <p className="success-text">{shareSuccess}</p>}
            <div className="modal-actions">
              <button className="btn-cancel" onClick={() => setShareModelOpen(false)}>Cancel</button>
              <button className="btn-primary" onClick={shareList} disabled={!shareEmail.trim() || shareLoading}>
                {shareLoading ? 'Sharing...' : 'Share'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
