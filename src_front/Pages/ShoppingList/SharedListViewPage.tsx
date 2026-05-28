


import { useEffect, useState } from "react";
import { useLocation, useNavigate, useParams } from "react-router-dom";
import { ShoppingListAPI } from "../../api/userShoppingListApi";
import { NotesAPI } from "../../api/notesAPI";
import { AddNotesRequestDTO } from "../../types/SharingListType";
import { ShoppingListDTO, ShoppingListItemDTO } from "../../types/ShoppingListTypes";
import { useAlertContext } from "../../context/AlertContext";
import { Note } from "../../types/SharingListType";
import { Messages } from "../../utils/messages";

export default function SharedListViewPage() {
    const { listId } = useParams();
    const navigate = useNavigate();
    const location = useLocation();
    const readOnly = location.state?.readOnly ?? true;
    const [list, setList] = useState<ShoppingListDTO | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");
    const [selectedItemId, setSelectedItemId] = useState<number>();
    const [notes, setNotes] = useState<Note[]>([]);
    const [noteInputs, setNoteInputs] = useState<{ [key: number]: string }>({});
    const alertContext = useAlertContext();
    const [editingNoteId, setEditingNoteId] = useState<number | null>(null);
    const [editText, setEditText] = useState("");
const user = localStorage.getItem("id");
    useEffect(() => {
        fetchList();
        console.log(user)
    }, []);

    const fetchList = async () => {
        try {
            setLoading(true);
            setError("");
            const response = await ShoppingListAPI.getShoppingListById(Number(listId));
            if (!response.success) {
                alertContext?.showAlert({ message:response.error, type: 'danger' });

                //setError(response.error || "Error loading list");
                return;
            }
            setList(response.data ?? null);
        } catch {
            alertContext?.showAlert({ message: Messages.List_loading_error, type: 'danger' });

            //setError(Messages.List_loading_error);
        } finally {
            setLoading(false);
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
                alertContext?.showAlert({ message:response.error, type: 'danger' });

                //setError(response.error);
                return;
            }
            setNotes(prev => prev.map(note => note.id === noteId ? { ...note, note: editText } : note));
            setEditingNoteId(null);
            setEditText("");
            alertContext?.showAlert({ message: Messages.Note_update_success, type: 'success' });
        } catch (err) {
            alertContext?.showAlert({ message: Messages.Note_update_error, type: 'danger' });

         //   setError(Messages.Note_update_error);
        }
    };

    const addNote = async (shoppingListItem: ShoppingListItemDTO) => {
        if (!noteInputs[shoppingListItem.id]?.trim()) {
            setError(Messages.Note_Empty);
            return;
        }
        try {
            setError("");
            setSuccess("");
            const body: AddNotesRequestDTO = { shoppingListItem, note: noteInputs[shoppingListItem.id] };
            const response = await NotesAPI.addNote(body);
            if (!response.success) {
                alertContext?.showAlert({ message: response.error, type: "danger" });

                //setError(response.error);
                return;
            }
            alertContext?.showAlert({ message: Messages.Note_add_success, type: "success" });
            setNoteInputs(prev => ({ ...prev, [shoppingListItem.id]: "" }));
            const res = await NotesAPI.getAllNotes(shoppingListItem.id);
            if (res.success) {
                setNotes(res.data)
            }
            fetchList();
        } catch {
            alertContext?.showAlert({ message: Messages.Note_add_error, type: "danger" });

           // setError("Unable to add note");
        }
    };

   

    if (loading) {
        return (
            <div className="shared-list-page">
                <div style={{ textAlign: 'center', padding: '100px 20px' }}>
                    <p>Loading list...</p>
                </div>
            </div>
        );
    }

    return (
        <div className="shared-list-page">
            <div className="shared-list-container">
                <div className="list-header">
                    <button className="back-link" onClick={() => navigate(-1)}>
                        Back to Lists
                    </button>
                    <h1 className="list-title">{list?.name}</h1>
                    <span className={`access-badge ${readOnly ? 'read' : 'edit'}`}>
                        {readOnly ? 'Read Only' : 'Edit Access'}
                    </span>
                </div>

                {error && (
                    <div className="message error" onClick={() => setError("")}>
                        {error}
                    </div>
                )}
               

                {!list?.shoppingListItems.length ? (
                    <div className="empty-box">No items in this list</div>
                ) : (
                    <div className="items-grid">
                        {list?.shoppingListItems.map((item: any) => (
                            <div key={item.id} className="item-card">
                                <div className="item-top">
                                     <img src={require(`../../assets/${item.product.id}.png`)} style={{ height: "50px", objectFit: "cover", width: "70px", marginRight: '0px' }}></img>

                                    <div className="item-info">
                                        <h3 className="item-name">{item.product?.name}</h3>
                                        <span className="item-qty">Qty: {item.quantity}</span>
                                    </div>
                                     
                                    <button
                                        className={`notes-btn ${selectedItemId === item.id ? 'active' : ''}`}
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
                                                        <div className="note-top">
                                                            <span className="note-user">{note.user.name}</span>
                                                            <span className="note-date">{new Date(note.createdAt).toLocaleString()}</span>
                                                        </div>
                                                       
                                                        {editingNoteId === note.id? (
                                                            <div className="edit-form">
                                                                <input
                                                                    value={editText}
                                                                    onChange={(e) => setEditText(e.target.value)}
                                                                    className="note-input"
                                                                />
                                                                <div className="edit-actions">
                                                                    <button
                                                                        className="btn-sm btn-cancel"
                                                                        onClick={() => {
                                                                            setEditingNoteId(null);
                                                                            setEditText("");
                                                                        }}
                                                                    >
                                                                        Cancel
                                                                    </button>
                                                                    <button
                                                                        className="btn-sm btn-save"
                                                                        disabled={!editText.trim()}
                                                                        onClick={() => editNote(note.id)}
                                                                    >
                                                                        Save
                                                                    </button>
                                                                </div>
                                                            </div>
                                                        ) : (
                                                            <div className="note-content">
                                                                <p>{note.note}</p>
                                                                {String(note.user.id)===user ?(
                                                                <button
                                                                    className="edit-trigger"
                                                                    onClick={() => {
                                                                        setEditingNoteId(note.id);
                                                                        setEditText(note.note);
                                                                    }}
                                                                >
                                                                    Edit
                                                                </button>
                                                                ):<></>}
                                                            </div>
                                                        )}
                                                    </div>
                                                ))}
                                            </div>
                                        ) : (
                                            <p className="no-notes">No notes yet</p>
                                        )}


                                    </div>
                                )}
                                {!readOnly && (
                                    <div className="add-note">
                                        <div className="add-note-row">
                                            <input
                                                type="text"
                                                placeholder="Add a note..."
                                                value={noteInputs[item.id] || ""}
                                                onChange={e =>
                                                    setNoteInputs(prev => ({ ...prev, [item.id]: e.target.value }))
                                                }
                                                className="note-input"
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
                                                Add
                                            </button>
                                        </div>
                                    </div>
                                )}
                            </div>
                        ))}
                    </div>
                )}
            </div>
            <style>{`
                .shared-list-page { min-height: 100vh; background: #f8fafc; padding: 40px 20px; }
                .shared-list-container { max-width: 900px; margin: 0 auto; }
                .list-header { margin-bottom: 24px; }
                .back-link { background: none; border: none; color: #667eea; cursor: pointer; font-size: 14px; padding: 0; margin-bottom: 8px; display: block; }
                .back-link:hover { text-decoration: underline; }
                .list-title { font-size: 24px; font-weight: 700; margin: 0 0 8px; }
                .access-badge { display: inline-block; padding: 4px 12px; border-radius: 12px; font-size: 12px; font-weight: 600; }
                .access-badge.read { background: #fff3cd; color: #856404; }
                .access-badge.edit { background: #d4edda; color: #155724; }
                .message { padding: 12px 16px; border-radius: 10px; margin-bottom: 16px; cursor: pointer; font-size: 14px; }
                .message.error { background: #fee2e2; color: #dc2626; }
                .message.success { background: #dcfce7; color: #16a34a; }
                .empty-box { background: white; border: 1px solid #e0e0e0; border-radius: 12px; padding: 40px; text-align: center; color: #666; }
                .items-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(380px, 1fr)); gap: 16px; }
                .item-card { background: white; border: 1px solid #e0e0e0; border-radius: 12px; padding: 20px; }
                .item-top { display: flex; justify-content: space-between; align-items: center; }
                .item-name { font-size: 16px; font-weight: 600; margin: 0 0 4px; }
                .item-qty { color: #666; font-size: 14px; }
                .notes-btn { background: #f5f5f5; border: 1px solid #e0e0e0; padding: 6px 14px; border-radius: 8px; cursor: pointer; font-size: 13px; font-weight: 500; }
                .notes-btn.active { background: #1a1a2e; color: white; border-color: #1a1a2e; }
                .notes-section { margin-top: 16px; padding-top: 16px; border-top: 1px solid #eee; }
                .notes-list { margin-bottom: 12px; }
                .note-card { background: #f9fafb; border: 1px solid #eee; border-radius: 8px; padding: 12px; margin-bottom: 8px; }
                .note-top { display: flex; justify-content: space-between; margin-bottom: 6px; }
                .note-user { font-weight: 600; font-size: 13px; }
                .note-date { color: #999; font-size: 12px; }
                .note-content { display: flex; justify-content: space-between; align-items: center; }
                .note-content p { margin: 0; font-size: 14px; color: #444; }
                .edit-trigger { background: none; border: none; color: #667eea; cursor: pointer; font-size: 12px; }
                .edit-form { margin-top: 8px; }
                .edit-actions { display: flex; gap: 8px; margin-top: 8px; justify-content: flex-end; }
                .no-notes { color: #999; font-size: 14px; margin: 0 0 12px; }
                .add-note { margin-top: 12px; }
                .add-note-row { display: flex; gap: 8px; }
                .note-input { flex: 1; padding: 8px 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; outline: none; }
                .note-input:focus { border-color: #667eea; }
                .btn-add { background: #16a34a; color: white; border: none; padding: 8px 16px; border-radius: 8px; cursor: pointer; font-size: 13px; font-weight: 600; }
                .btn-add:disabled { opacity: 0.5; cursor: not-allowed; }
                .btn-sm { padding: 6px 14px; border-radius: 6px; font-size: 12px; cursor: pointer; font-weight: 500; }
                .btn-cancel { background: white; border: 1px solid #ddd; }
                .btn-save { background: #1a1a2e; color: white; border: none; }
                .btn-save:disabled { opacity: 0.5; cursor: not-allowed; }
                @media (max-width: 768px) { .items-grid { grid-template-columns: 1fr; } }
            `}</style>
        </div>
    );
}

