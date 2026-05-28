
import { useEffect, useState } from "react";
import { useLocation, useNavigate, useParams } from "react-router-dom";
import { ShoppingListAPI } from "../../api/userShoppingListApi";
import { NotesAPI } from "../../api/notesAPI";
import { ListSharingAPI } from "../../api/listSharingAPI";
import {
    ShoppingListSharedUsers,
    PermissionType,
    AddNotesRequestDTO,
    Note
} from "../../types/SharingListType";
import { ShoppingListDTO, ShoppingListItemDTO } from "../../types/ShoppingListTypes";
import { useAlertContext } from "../../context/AlertContext";

export default function OwnerViewListPage() {
    const { listId } = useParams();
    const navigate = useNavigate();
    const { state } = useLocation();
    const [list, setList] = useState<ShoppingListDTO | null>(null);
    const [sharedUsers, setSharedUsers] = useState<ShoppingListSharedUsers[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");
    const alertContext = useAlertContext();
    const [noteInputs, setNoteInputs] = useState<{ [key: number]: string }>({});
    const [selectedItemId, setSelectedItemId] = useState<number>();
    const [notes, setNotes] = useState<Note[]>([]);
    const [editingNoteId, setEditingNoteId] = useState<number | null>(null);
    const [editText, setEditText] = useState("");

    useEffect(() => {
        if (listId) {
            fetchList();
            fetchSharedUsers();
        }
    }, [listId]);

    const fetchList = async () => {
        try {
            setLoading(true);
            setError("");
            const response = await ShoppingListAPI.getShoppingListById(Number(listId));
            if (!response.success) {
                setError(response.error || "Unable to fetch list");
                return;
            }
            setList(response.data ?? null);
        } catch (err) {
            console.error(err);
            setError("Failed to fetch shopping list");
        } finally {
            setLoading(false);
        }
    };

    const fetchSharedUsers = async () => {
        try {
            const response = await ListSharingAPI.getShares(Number(listId));
            if (!response.success) {
                setSharedUsers([]);
                return;
            }
            setSharedUsers(response.data || []);
        } catch (err) {
            console.error(err);
        }
    };

    const addNote = async (item: ShoppingListItemDTO) => {
        try {
            setError("");
            setSuccess("");
            const note = noteInputs[item.id];
            if (!note?.trim()) {
                setError("Note cannot be empty");
                return;
            }
            const response = await NotesAPI.addNote({ note, shoppingListItem: item });
            if (!response.success) {
                setError(response.error || "Unable to add note");
                return;
            }
            alertContext?.showAlert({ message: "Note added successfully", type: "success" });
            setNoteInputs(prev => ({
                ...prev,
                [item.id]: ""
            }));
            const res=await NotesAPI.getAllNotes(item.id);
            if(res.success){
                setNotes(res.data)
            }
            fetchList();
        } catch (err) {
            console.error(err);
            setError("Failed to add note");
        }
    };

    const updatePermission = async (shareId: number, permission: PermissionType) => {
        try {
            setError("");
            setSuccess("");
            const response = await ListSharingAPI.updateSharePermission(Number(shareId), permission);
            if (!response.success) {
                setError(response.error || "Unable to update permission");
                return;
            }
            setSharedUsers(prev =>
                prev.map(user =>
                    user.id === shareId
                        ? { ...user, permission }
                        : user
                )
            );
            alertContext?.showAlert({ message: "Permission updated successfully", type: "success" });
        } catch (err) {
            console.error(err);
            setError("Failed to update permission");
        }
    };

    const openNotes = async (itemId: number) => {
        if (selectedItemId === itemId) {
            setSelectedItemId(0);
            setNotes([]);
            return;
        }
        try {
            const res = await NotesAPI.getAllNotes(itemId);
            if (res.success) {
                setSelectedItemId(itemId);
                setNotes(res.data);
            }
        } catch (err) {
            console.log(err);
        }
    };

    const editNote = async (noteId: number) => {
        if (!editText.trim()) return;
        try {
            const response = await NotesAPI.editNote(noteId, editText);
            if (!response.success) {
                setError(response.error);
                return;
            }
            setNotes(prev => prev.map(note => note.id === noteId ? { ...note, note: editText } : note));
            setEditingNoteId(null);
            setEditText("");
            alertContext?.showAlert({ message: "Note updated successfully", type: 'success' });
        } catch (err) {
            setError("Failed to edit note");
        }
    };

    const deleteNote=async (noteid:number)=>{
 try {
            const response = await NotesAPI.deleteNote(noteid);
            if (!response.success) {
                setError(response.error);
                return;
            }
            setNotes(prev => prev.filter(note => note.id !== noteid));
           
            alertContext?.showAlert({ message: "Note deleted successfully", type: 'success' });
        } catch (err) {
            setError("Failed to edit note");
        }
    }
    const formatDate = (dateString: string) => {
        const date = new Date(dateString);
        return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
    };

    if (loading) {
        return (
            <div className="owner-page">
                <div className="loading-state">Loading...</div>
            </div>
        );
    }

    return (
        <div className="owner-page">
            <div className="owner-container">
                <div className="page-header">
                    <div className="header-info">
                        <button className="back-btn" onClick={() => navigate(-1)}>
                            Back
                        </button>
                        <h1 className="page-title" style={{ color: "#2e7d32" }}>{list?.name || "Shopping List"}</h1>
                        <span className="owner-badge">Your List</span>
                    </div>
                    <div className="header-stats">
                        <span className="stat-item">Total items: {list?.shoppingListItems?.length || 0}</span>
                        <span className="stat-item">Shared users: {sharedUsers.length} </span>
                    </div>
                </div>

                {error && (
                    <div className="message error" onClick={() => setError("")}>
                        {error}
                    </div>
                )}

                <div className="section">
                    <h2 className="section-title">Items in your list</h2>
                    {!list?.shoppingListItems || list?.shoppingListItems?.length === 0 ? (
                        <div className="empty-box">No items found</div>
                    ) : (
                        <div className="items-list">
                            {list?.shoppingListItems?.map(item => (
                                <div key={item.id} className="item-card">
                                    <div className="item-main">
                                         <img src={require(`../../assets/${item.product.id}.png`)}  style={{ height: "50px", objectFit: "cover" ,width:"50px",marginRight:'0px'}}></img>

                                        <div className="item-info">
                                            <h3 className="item-name">{item.product?.name}</h3>
                                            <div className="item-meta">
                                                <span className="meta-tag">Qty: {item.quantity}</span>
                                                {/* <span className="meta-tag">Threshold: {item.notificationThreshold}</span> */}
                                            </div>
                                        </div>
                                   
                                        <button
                                            className={`notes-toggle ${selectedItemId === item.id ? 'active' : ''}`}
                                            onClick={() => openNotes(item.id)}
                                        >
                                            {selectedItemId === item.id ? 'Hide Notes' : 'View Notes'}
                                        </button>
                                    </div>

                                    {selectedItemId === item.id && (
                                        <div className="notes-section">
                                            {notes.length > 0 ? (
                                                <div className="notes-list">
                                                    {notes.map((note: Note) => (
                                                        <div key={note.id} className="note-card">
                                                            <div className="note-header">
                                                                <div className="note-user-info">
                                                                    <span className="note-avatar">
                                                                        {note.user.name.charAt(0).toUpperCase()}
                                                                    </span>
                                                                    <div>
                                                                        <span className="note-username">{note.user.name}</span>
                                                                        <span className="note-date">{new Date(note.createdAt).toLocaleString()}</span>
                                                                    </div>
                                                                </div>
                                                                <button
                                                                    className="edit-btn" style={{marginLeft:'650px'}}
                                                                    onClick={() => {
                                                                        setEditingNoteId(note.id);
                                                                        setEditText(note.note);
                                                                    }}
                                                                >
                                                                    Edit
                                                                </button>
                                                                 <button
                                                                    className="edit-btn"
                                                                    onClick={()=>{deleteNote(note.id)}}
                                                                >
                                                                   <i className="bi bi-trash text-danger"></i>
                                                                </button>
                                                            </div>
                                                            {editingNoteId === note.id ? (
                                                                <div className="edit-note-form">
                                                                    <input
                                                                        value={editText}
                                                                        onChange={(e) => setEditText(e.target.value)}
                                                                        className="text-input"
                                                                        placeholder="Edit note..."
                                                                    />
                                                                    <div className="edit-actions">
                                                                        <button
                                                                            className="btn-cancel-sm"
                                                                            onClick={() => {
                                                                                setEditingNoteId(null);
                                                                                setEditText("");
                                                                            }}
                                                                        >
                                                                            Cancel
                                                                        </button>
                                                                        <button
                                                                            className="btn-save-sm"
                                                                            disabled={!editText.trim()}
                                                                            onClick={() => editNote(note.id)}
                                                                        >
                                                                            Save
                                                                        </button>
                                                                    </div>
                                                                </div>
                                                            ) : (
                                                                <p className="note-content">{note.note}</p>
                                                            )}
                                                        </div>
                                                    ))}
                                                </div>
                                            ) : (
                                                <p className="no-notes">No notes yet</p>
                                            )}

                                          
                                        </div>
                                    )}  
                                    <br></br>
                                    <div className="add-note-row">
                                                <input
                                                    type="text"
                                                    placeholder="Add a note..."
                                                    value={noteInputs[item.id] || ""}
                                                    onChange={e =>
                                                        setNoteInputs(prev => ({
                                                            ...prev,
                                                            [item.id]: e.target.value
                                                        }))
                                                    }
                                                    className="text-input"
                                                    onKeyPress={(e) => {
                                                        if (e.key === 'Enter' && noteInputs[item.id]?.trim()) {
                                                            addNote(item);
                                                        }
                                                    }}
                                                />
                                                <button
                                                    className="btn-add"
                                                    disabled={!noteInputs[item.id]?.trim()}
                                                    onClick={() => addNote(item)}
                                                >
                                                    Add Note
                                                </button>
                                            </div>
                                </div>
                            ))}
                        </div>
                    )}
                </div>

                <div className="section">
                    <h2 className="section-title">Shared Users</h2>
                    {sharedUsers.length === 0 ? (
                        <div className="empty-box">No shared users</div>
                    ) : (
                        <div className="shared-list">
                            {sharedUsers.map(user => (
                                <div key={user.id} className="shared-card">
                                    <div className="shared-user-info">
                                        <div className="shared-avatar">
                                            {user.user?.name?.charAt(0).toUpperCase() || '?'}
                                        </div>
                                        <div>
                                            <h3 className="shared-name">{user.user?.name} </h3>
                                            {/* <p className="shared-email">{user.user?.email}</p> */}
                                            <span className={`badge ${user.permission===PermissionType.READ?'bg-warning text-dark':'bg-success'}`}>Permission granted:{user.permission}</span>
                                        </div>
                                    </div>
                                    <div className="shared-permission">
                                        <label className="form-label small mb-1">Change permission</label>
                                        <select
                                            value={user.permission}
                                            onChange={e =>
                                                updatePermission(
                                                    user.id,
                                                    e.target.value as PermissionType
                                                )
                                            }
                                            className="permission-select"
                                        >
                                            <option value={PermissionType.READ}>Read</option>
                                            <option value={PermissionType.UPDATE}>Update</option>
                                        </select>
                                    </div>
                                </div>
                            ))}
                        </div>
                    )}
                </div>
            </div>

            <style>{`
                .owner-page { min-height: 100vh; background: #f8fafc; padding: 40px 20px; }
                .owner-container { max-width: 1000px; margin: 0 auto; }
                .loading-state { text-align: center; padding: 100px 20px; color: #666; font-size: 16px; }
                .page-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 30px; flex-wrap: wrap; gap: 16px; }
                .header-info { flex: 1; }
                .back-btn { background: none; border: none; color: #667eea; cursor: pointer; font-size: 14px; padding: 0; margin-bottom: 8px; }
                .back-btn:hover { text-decoration: underline; }
                .page-title { font-size: 28px; font-weight: 700; margin: 0 0 8px; color: #1a1a2e; }
                .owner-badge { display: inline-block; background: #1a1a2e; color: white; padding: 4px 14px; border-radius: 20px; font-size: 12px; font-weight: 600; }
                .header-stats { display: flex; gap: 10px; }
                .stat-item { background: #e2ead9; border: 1px solid #e0e0e0; padding: 8px 16px; border-radius: 10px; font-size: 14px; color: #000000; font-weight: 500; }
                .message { padding: 12px 16px; border-radius: 10px; margin-bottom: 20px; cursor: pointer; font-size: 14px; }
                .message.error { background: #fee2e2; color: #b91c1c; border: 1px solid #fecaca; }
                .section { margin-bottom: 40px; }
                .section-title { font-size: 20px; font-weight: 600; margin: 0 0 20px; color: #1a1a2e; }
                .empty-box { background: white; border: 1px solid #e0e0e0; border-radius: 12px; padding: 40px; text-align: center; color: #666; }
                .items-list { display: flex; flex-direction: column; gap: 16px; }
                .item-card { background: rgb(245, 248, 245); border: 3px solid #2cab43; border-radius: 14px; padding: 20px; }
                .item-main { display: flex; justify-content: space-between; align-items: flex-start; gap: 16px; }
                .item-info { flex: 1; }
                .item-name { font-size: 18px; font-weight: 600; margin: 0 0 8px; color: #1a1a2e; }
                .item-meta { display: flex; gap: 8px; flex-wrap: wrap; }
                .meta-tag { background: #f1f5f9; padding: 4px 12px; border-radius: 20px; font-size: 13px; color: #475569; }
                .notes-toggle { background: #f5f5f5; border: 1px solid #e0e0e0; padding: 8px 16px; border-radius: 8px; cursor: pointer; font-size: 13px; font-weight: 500; color: #555; white-space: nowrap; }
                .notes-toggle:hover { background: #eee; }
                .notes-toggle.active { background: #1a1a2e; color: white; border-color: #1a1a2e; }
                .notes-section { margin-top: 20px; padding-top: 16px; border-top: 1px solid #eee; }
                .notes-list { margin-bottom: 16px; max-height: 300px; overflow-y: auto; }
                .note-card { background: #f9fafb; border: 1px solid #eee; border-radius: 10px; padding: 14px; margin-bottom: 10px; }
                .note-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
                .note-user-info { display: flex; align-items: center; gap: 10px; }
                .note-avatar { width: 32px; height: 32px; border-radius: 50%; background: #667eea; color: white; display: flex; align-items: center; justify-content: center; font-weight: 600; font-size: 14px; }
                .note-username { font-weight: 600; font-size: 14px; display: block; }
                .note-date { color: #999; font-size: 12px; }
                .edit-btn { background: none; border: none; color: #667eea; cursor: pointer; font-size: 13px; }
                .edit-btn:hover { text-decoration: underline; }
                .note-content { color: #444; font-size: 14px; line-height: 1.5; margin: 0; }
                .edit-note-form { margin-top: 8px; }
                .edit-actions { display: flex; gap: 8px; margin-top: 8px; justify-content: flex-end; }
                .no-notes { color: #999; font-size: 14px; margin: 0 0 16px; }
                .add-note-row { display: flex; gap: 8px; }
                .text-input { flex: 1; padding: 10px 14px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; outline: none; }
                .text-input:focus { border-color: #667eea; }
                .btn-add { background: #16a34a; color: white; border: none; padding: 10px 18px; border-radius: 8px; cursor: pointer; font-size: 13px; font-weight: 600; white-space: nowrap; }
                .btn-add:disabled { opacity: 0.5; cursor: not-allowed; }
                .btn-cancel-sm { background: white; border: 1px solid #ddd; padding: 6px 14px; border-radius: 6px; cursor: pointer; font-size: 12px; }
                .btn-save-sm { background: #1a1a2e; color: white; border: none; padding: 6px 14px; border-radius: 6px; cursor: pointer; font-size: 12px; font-weight: 500; }
                .btn-save-sm:disabled { opacity: 0.5; cursor: not-allowed; }
                .shared-list { display: flex; flex-direction: column; gap: 12px; }
                .shared-card { background: rgb(245, 248, 245); border:3px solid #2cab43; border-radius: 12px; padding: 16px 20px; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; }
                .shared-user-info { display: flex; align-items: center; gap: 12px; }
                .shared-avatar { 
                width: 40px; height: 40px; border-radius: 50%; background: #e0e7ff; color: #667eea;
                 display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 16px; }
                .shared-name { font-size: 16px; font-weight: 600; margin: 0 0 2px; }
                .shared-email { color: #666; font-size: 13px; margin: 0; }
                .permission-select { padding: 8px 14px; border: 1px solid #ddd; border-radius: 8px; font-size: 13px; cursor: pointer; background: white; }
                .permission-select:focus { outline: none; border-color: #667eea; }
                @media (max-width: 768px) {
                    .owner-page { padding: 20px 15px; }
                    .page-header { flex-direction: column; }
                    .header-stats { width: 100%; }
                    .stat-item { flex: 1; text-align: center; }
                    .item-main { flex-direction: column; }
                    .shared-card { flex-direction: column; align-items: flex-start; }
                }
                    .shared-permission
                    {
                    display:flex;
                    flex-direction:column
                    }
            `}</style>
        </div>
    );
}
