import React, { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { axios } from "../../api/axiosInstance";
import { useAlertContext } from "../../context/AlertContext";

import type {
  StoreDTO,
  StorePriceDTO,
  ProductPriceComparisonDTO, ShoppingListItemDTO
} from "../../types/ShoppingListTypes";
import { TemplateShoppingListDTO } from "../../types/TemplateShoppingListTypes";
import { SustainabilityApi } from "../../api/sustainabilityApi";
import { Messages } from "../../utils/messages";

function Icon({ name, size = 18 }: { name: "plus" | "minus" | "trash" | "x" | "sort" | "chevron-down" | "trendingup" | "info"; size?: number }) {
  const iconMap = {
    plus: "bi-plus-lg",
    minus: "bi-dash-lg",
    trash: "bi-trash3",
    x: "bi-x-lg",
    sort: "bi-filter-left",
    "chevron-down": "bi-chevron-down",
    trendingup: "bi-graph-up-arrow",
    info: "bi-info-circle"
  };
  return <i className={`bi ${iconMap[name]}`} style={{ fontSize: size, lineHeight: 1 }}></i>;
}


export default function TemplateViewPage() {

  const { templateId } = useParams<{ templateId: string }>();
  const userAlert = useAlertContext();
  const navigate = useNavigate();
  const [itemToDelete, setItemToDelete] = useState<number | null>(null);
  const [deleteItemLoading, setDeleteItemLoading] = useState(false);
  const [loading, setLoading] = useState(true);

  const [template, setTemplate] = useState<TemplateShoppingListDTO | null>(null);

  const [items, setItems] = useState<ShoppingListItemDTO[]>([]);

  const [allStores, setAllStores] = useState<StoreDTO[]>([]);

  const [visibleStoreIds, setVisibleStoreIds] = useState<number[]>([]);

  const [comparisonResults, setComparisonResults] = useState<ProductPriceComparisonDTO[]>([]);

  const [showCreateModel, setShowCreateModel] = useState(false);

  const [newListName, setNewListName] = useState("");
  const [itemName, setItemName] = useState("")
  const [ecoModal, setEcoModal] = useState<{ isOpen: boolean, productId: number, productName: string }>({
    isOpen: false,
    productId: 0,
    productName: ""
  });

  const [ecoInfo, setEcoInfo] = useState<any[]>([]);



  useEffect(() => {

    const initData = async () => {

      try {

        setLoading(true);

        const [storesRes, templateRes] = await Promise.all([

          axios.get("/shoppinglists/stores"),

          axios.get(`/template-shopping-lists/${templateId}`)

        ]);

        console.log("Template Response:", templateRes.data);

        setTemplate(templateRes.data);

        setAllStores(storesRes.data);

        setItems(templateRes.data.templateShoppingListItems
          || []);

        if (storesRes.data.length > 0) {

          setVisibleStoreIds(
            storesRes.data.slice(0, 3).map((s: StoreDTO) => s.id)
          );

        }

      } catch (err) {

        console.error("Failed to load template", err);

      } finally {

        setLoading(false);

      }

    };

    initData();

  }, [templateId]);

  useEffect(() => {

    const fetchComparison = async () => {

      if (items.length === 0 || visibleStoreIds.length === 0) return;

      try {

        const productIds = items.map(
          (it: any) => it.product.id
        );

        const response = await axios.post(
          "/inventory/pricecomp",
          {
            productIds,
            storeIds: visibleStoreIds
          }
        );

        setComparisonResults(response.data);

      } catch (err) {

        console.error("Price comparison failed", err);

      }

    };

    fetchComparison();

  }, [items, visibleStoreIds]);




  const handleUpdateQty = async (itemId: number, newQty: number) => {
    if (newQty < 1) {
      userAlert?.showAlert({ message: Messages.Qty_non_zero, type: 'danger' })
      return;
    }
    try {
      await axios.put(`/template-shopping-lists/items/${itemId}`, null, { params: { quantity: newQty } });
      setItems(prev => prev.map(it => it.id === itemId ? { ...it, quantity: newQty } : it));
      userAlert?.showAlert({ message: Messages.Qty_update, type: 'success' })
    } catch (err) {
      console.error(err);
    }
  };

  const handleShowEco = async (productId: number, productName: string) => {
    const res = await SustainabilityApi.getEcoFriendlyProducts(0);
    if (res.success) {
      const matches = res.data.filter((item: any) => item.productId === productId);
      setEcoInfo(matches);
    }
    setEcoModal({ isOpen: true, productId, productName })
  }

  const handleDeleteItem = async (itemId: number) => {
    //if (!window.confirm("Delete this item?")) return;
    if (!itemToDelete) return;
    try {
      setDeleteItemLoading(true);
      await axios.delete(`/template-shopping-lists/items/${itemId}`);
      setItems(prev => prev.filter(it => it.id !== itemId));
      userAlert?.showAlert({ message: Messages.Item_delete, type: 'success' })
      setItemToDelete(null)
      setItemName("")
    } catch (err) {
      console.error(err);
      userAlert?.showAlert({ message: String(err), type: 'danger' })

    }
    finally {
      setDeleteItemLoading(false)
    }
  };



  const handleUseTemplate = async () => {

    setShowCreateModel(true);

  };


  const createListFromTemplate = async () => {

    if (!newListName.trim()) return;

    try {

      const response = await axios.post(
        `/template-shopping-lists/templates/${templateId}/use`,
        null,
        {
          params: {
            templateName: newListName.trim()
          }
        }
      );
      userAlert?.showAlert({ message: `${newListName}` + Messages.Template_to_list, type: 'success' })

      setNewListName("");

      setShowCreateModel(false);

      navigate(`/lists/${response.data.id}/compare`);

    } catch (err) {

      //console.error("Failed to create shopping list", err);
      userAlert?.showAlert({ message: Messages.Template_to_list_error, type: 'danger' })

    }
  };

  if (loading) {

    return (
      <div
        style={{
          padding: "100px",
          textAlign: "center",
          fontWeight: 700
        }}
      >
        Loading Template...
      </div>
    );

  }

  return (

    <div
      style={{
        minHeight: "100vh",
        background: "#f8fafc",
        padding: "40px"
      }}
    >

      <div
        style={{
          maxWidth: "1200px",
          margin: "0 auto"
        }}
      >

        <div
          style={{
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            marginBottom: "30px"
          }}
        >

          <div>

            <h1
              style={{
                margin: 0,
                fontSize: "2rem",
                fontWeight: 900
              }}
            >
              📦 {template?.name}
            </h1>

            <p
              style={{
                color: "#64748b",
                marginTop: "8px"
              }}
            >
              Template Preview
            </p>

          </div>

          <button
            onClick={handleUseTemplate}
            style={{
              background: "#064e3b",
              color: "#fff",
              border: "none",
              padding: "14px 24px",
              borderRadius: "12px",
              cursor: "pointer",
              fontWeight: 700
            }}
          >
            Use Template
          </button>

          {itemToDelete && (
            <div className="modal-overlay" onClick={() => setItemToDelete(null)}>
              <div className="box" onClick={(e) => e.stopPropagation()}>
                <h3>Delete Item</h3>
                <p>Are you sure you want to delete <strong>{itemName}</strong>?</p>
                <div className="modal-actions">
                  <button className="btn-cancel" onClick={() => setItemToDelete(null)}>Cancel</button>
                  <button className="btn-danger" onClick={() => handleDeleteItem} disabled={deleteItemLoading}>
                    {deleteItemLoading ? 'Deleting...' : 'Delete'}
                  </button>
                </div>
              </div>
            </div>
          )}

        </div>

        <div
          style={{
            background: "#fff",
            borderRadius: "20px",
            overflow: "hidden",
            border: "1px solid #e2e8f0",
            width: '40%',
            marginLeft: '30%'
          }}
        >

          <table
            style={{
              width: "100%",
              borderCollapse: "collapse"
            }}
          >

            <thead>

              <tr
                style={{
                  background: "#f1f5f9"
                }}
              >

                <th style={thStyle}>Product</th>

                <th style={{
                  paddingLeft: "100px", textAlign: "left",
                  fontWeight: 800,
                  fontSize: "0.8rem",
                  color: "#475569"
                }}>Eco</th>

                <th style={{
                  paddingRight: "500px", textAlign: "left",
                  fontWeight: 800,
                  fontSize: "0.8rem",
                  color: "#475569"
                }}>Quantity</th>

                {visibleStoreIds.map(id => (

                  <th key={id} style={thStyle}>



                  </th>

                ))}

              </tr>

            </thead>

            <tbody>


              {items.map((item: ShoppingListItemDTO) => (

                <tr
                  key={item.id}
                  style={{
                    borderBottom: "1px solid #f1f5f9"
                  }}
                >



                  <td style={tdStyle}>

                    <div
                      style={{
                        fontWeight: 700
                      }}
                    >
                      {item.product.name}
                    </div>




                    <div
                      style={{
                        fontSize: "0.8rem",
                        color: "#64748b"
                      }}
                    >
                      {item.product.subCategory}
                    </div>

                  </td>

                  {/* ECO Button */}
                  <td style={styles.tdCenter}>
                    <button onClick={() => handleShowEco(item.product.id, item.product.name)}
                      style={{ background: 'none', marginLeft: "75px", marginRight: "100px", border: 'none', cursor: 'pointer', color: '#28a745' }}
                    >🌿</button>
                  </td>

                  {ecoModal.isOpen && (
                    <div className="modal-overlay" style={styles.modalOverlay} onClick={() => setEcoModal({ ...ecoModal, isOpen: false })}>
                      <div className="modal-content" style={{
                        ...styles.modalContent,

                        maxHeight: '80vh',
                        overflowY: 'auto'
                      }}
                        onClick={e => e.stopPropagation()}>
                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
                          <h3 style={{ margin: 0, fontWeight: 900 }}>Eco Info: {ecoModal.productName}</h3>
                          <button onClick={() => setEcoModal({ ...ecoModal, isOpen: false })} style={{ background: 'none', border: 'none', cursor: 'pointer' }}><Icon name="x" size={24} /></button>
                        </div>
                        {ecoInfo.length > 0 ? (
                          ecoInfo.map((info: any, idx: number) => (
                            <div key={idx} style={{
                              border: '2px solid #2e7d32',
                              borderRadius: '10px',
                              padding: '16px',
                              marginBottom: '16px',
                              background: '#f9fbe7',
                            }}>
                              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '8px' }}>
                                <strong style={{ fontSize: '16px' }}>{info.storeName || `Store ${idx + 1}`}</strong>
                                <span style={{
                                  background: info.sustainabilityScore >= 75 ? '#2e7d32' : info.sustainabilityScore >= 50 ? '#f57c00' : '#c62828',
                                  color: '#fff',
                                  borderRadius: '20px',
                                  padding: '2px 10px',
                                  fontSize: '18px',
                                  fontWeight: 'bold'
                                }}>
                                  {info.sustainabilityScore}/100
                                </span>
                              </div>
                              <div style={{ fontSize: '18px' }}>
                                <div>🟠 Packaging: <strong>{info.packagingType || "N/A"}</strong></div>
                                <div>♻️ Recyclable: <strong style={{ color: info.isRecyclable ? '#2e7d32' : '#c62828' }}>
                                  {info.isRecyclable ? "Yes" : "No"}
                                </strong></div>
                                <div>🏷️ Eco Label: <strong>{info.ecoLabel || "None"}</strong></div>
                                <div>⭐ Rating: <strong style={{
                                  color: info.sustainabilityScore >= 75 ? '#2e7d32' : info.sustainabilityScore >= 50 ? '#f57c00' : '#c62828'
                                }}>
                                  {info.sustainabilityScore >= 75 ? '🌿 Excellent' : info.sustainabilityScore >= 50 ? '⚠️ Moderate' : '❌ Poor'}
                                </strong></div>
                              </div>
                            </div>
                          ))
                        ) : (
                          <p>No eco information available.</p>
                        )}



                      </div>
                    </div>
                  )}

                  <td style={styles.tdCenter}>
                    <div style={styles.qtyRow} >
                      <div style={styles.qtyPicker}>
                        <button onClick={() => handleUpdateQty(item.id, item.quantity - 1)} style={styles.qtyBtn}><Icon name="minus" size={12} /></button>
                        <span style={styles.qtyValue}>{item.quantity}</span>
                        <button onClick={() => handleUpdateQty(item.id, item.quantity + 1)} style={styles.qtyBtn}><Icon name="plus" size={12} /></button>
                      </div>
                      <button onClick={() => { setItemName(item.product.name); setItemToDelete(item.id) }} className="btn-delete" style={styles.deleteIcon}><Icon name="trash" size={16} /></button>
                    </div>
                  </td>



                </tr>




              ))}


            </tbody>

          </table>

          {showCreateModel && (

            <div
              className="modal-overlay"
              onClick={() => setShowCreateModel(false)}
            >

              <div
                className="box"
                onClick={(e) => e.stopPropagation()}
              >

                <h3>Create Shopping List</h3>

                <input
                  value={newListName}
                  onChange={(e) => setNewListName(e.target.value)}
                  className="modal-input"
                  placeholder="Enter list name"
                  autoFocus
                />

                <div className="modal-actions">

                  <button
                    className="btn-cancel"
                    onClick={() => setShowCreateModel(false)}
                  >
                    Cancel
                  </button>

                  <button
                    className="btn-primary"
                    onClick={createListFromTemplate}
                    disabled={newListName.trim().length === 0}
                  >
                    Create
                  </button>

                </div>

              </div>

            </div>

          )}

        </div>



        <div
          style={{
            marginTop: "30px",
            display: "flex",
            justifyContent: "flex-end"
          }}
        >

          <div
            style={{
              background: "#fff",
              border: "1px solid #e2e8f0",
              borderRadius: "16px",
              padding: "24px",
              minWidth: "300px"
            }}
          >

            <div
              style={{
                display: "flex",
                justifyContent: "space-between",
                marginBottom: "10px"
              }}
            >




            </div>

          </div>

        </div>

      </div>

    </div>

  );

}

const thStyle: React.CSSProperties = {

  padding: "18px",
  textAlign: "left",
  fontWeight: 800,
  fontSize: "0.8rem",
  color: "#475569"


};

const tdStyle: React.CSSProperties = {

  padding: "18px",
  fontSize: "0.95rem"

};


const styles: Record<string, React.CSSProperties> = {
  pageShell: { minHeight: "100vh", background: "#f8fafc", fontFamily: "'Inter', sans-serif" },
  mainContent: { maxWidth: "1400px", margin: "0 auto", padding: "40px 24px" },
  loading: { textAlign: "center", padding: "100px", color: "#064e3b", fontWeight: 600 },
  header: { display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "32px" },
  storeControls: { display: "flex", alignItems: "center", gap: "16px" },
  selectWrapper: { position: "relative" },
  dropdown: { appearance: "none", background: "#fff", border: "1px solid #e2e8f0", padding: "10px 20px", borderRadius: "10px", fontWeight: 700, fontSize: "0.8rem", cursor: "pointer" },
  selectIcon: { position: "absolute", right: "12px", top: "11px", pointerEvents: "none", color: "#64748b" },
  badgeRow: { display: "flex", gap: "8px" },
  storeBadge: { background: "#1e293b", color: "white", padding: "8px 14px", borderRadius: "20px", fontSize: "0.75rem", fontWeight: 700, display: "flex", alignItems: "center", gap: "8px" },
  badgeClose: { border: "none", background: "none", color: "white", cursor: "pointer" },
  sortGroup: { display: "flex", alignItems: "center", gap: "10px", background: "#fff", padding: "8px 16px", borderRadius: "10px", border: "1px solid #e2e8f0" },
  sortSelect: { border: "none", background: "none", fontWeight: 700, color: "#475569", cursor: "pointer" },
  card: { background: "#fff", borderRadius: "20px", border: "1px solid #e2e8f0", overflow: "hidden", boxShadow: "0 4px 6px -1px rgba(0,0,0,0.05)" },
  table: { width: "100%", borderCollapse: "collapse" },
  th: { textAlign: "left", padding: "18px 24px", background: "#f1f5f9", color: "#475569", fontSize: "0.7rem", fontWeight: 800, borderBottom: "1px solid #e2e8f0" },
  thCenter: { textAlign: "center", padding: "18px 24px", background: "#f1f5f9", color: "#475569", fontSize: "0.7rem", fontWeight: 800, borderBottom: "1px solid #e2e8f0" },
  thRight: { textAlign: "right", padding: "18px 24px", background: "#f1f5f9", color: "#475569", fontSize: "0.7rem", fontWeight: 800, borderBottom: "1px solid #e2e8f0" },
  tr: { borderBottom: "1px solid #f1f5f9" },
  td: { padding: "18px 24px", verticalAlign: "middle" },
  tdCenter: { textAlign: "center", verticalAlign: "middle" },
  tdRight: { textAlign: "right", padding: "18px 24px" },
  productCell: { display: "flex", flexDirection: "column" },
  itemName: { fontWeight: 700, color: "#0f172a" },
  itemUnit: { fontSize: "0.7rem", color: "#94a3b8" },
  statusBadge: { padding: "4px 10px", borderRadius: "6px", fontSize: "0.65rem", fontWeight: 900 },
  qtyRow: { display: "flex", alignItems: "center", gap: "10px", paddingLeft: "5px" },
  qtyPicker: { display: "flex", alignItems: "center", background: "#f1f5f9", padding: "4px", borderRadius: "8px" },
  qtyBtn: { background: "#fff", border: "none", borderRadius: "6px", width: "24px", height: "24px", cursor: "pointer" },
  qtyValue: { padding: "0 10px", fontWeight: 700, fontSize: "0.9rem" },
  deleteIcon: { background: "none", border: "none", color: "#cbd5e1", cursor: "pointer" },
  innerSelect: { padding: "8px", borderRadius: "8px", border: "1px solid #e2e8f0", fontSize: "0.8rem", width: "130px" },
  strikeMRP: { textDecoration: 'line-through', color: '#94a3b8', fontSize: '0.8rem', marginRight: '4px' },
  darkGreenBadge: { fontSize: '0.6rem', background: '#064e3b', color: '#fff', padding: '3px 8px', borderRadius: '5px', marginTop: '4px', fontWeight: 800, whiteSpace: 'nowrap' },
  totalRow: { background: "#fafafa", borderTop: "2px solid #e2e8f0" },
  totalLabel: { padding: "20px", fontWeight: 800, color: "#64748b", textTransform: "uppercase" },
  totalAmountColumn: { fontWeight: 800, color: "#16a34a", padding: "20px", textAlign: "left" },
  modalOverlay: { position: 'fixed', top: 0, left: 0, right: 0, bottom: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 },
  modalContent: { background: '#fff', padding: '30px', borderRadius: '24px', width: '90%', maxWidth: '800px' },
  mutedText: { color: "#cbd5e1" },
  billSection: { marginTop: "50px", marginBottom: "50px" },
  billCard: { background: "#fff", borderRadius: "30px", border: "1px solid #e2e8f0", overflow: "hidden", boxShadow: "0 25px 50px -12px rgba(0, 0, 0, 0.08)" },
  billMain: { display: "flex", flexWrap: "wrap" },
  billDetails: { flex: 1, padding: "50px", minWidth: "320px" },
  billHeader: { display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: "40px" },
  billTitle: { fontSize: "1.8rem", fontWeight: 900, color: "#0f172a", margin: 0 },
  billBody: { display: "flex", flexDirection: "column", gap: "20px", marginTop: "30px" },
  billRow: { display: "flex", justifyContent: "space-between", alignItems: "center" },
  billLabel: { fontSize: "1rem", color: "#64748b", fontWeight: 500 },
  billValue: { fontSize: "1.1rem", fontWeight: 700, color: "#334155" },
  divider: { height: "1px", background: "#f1f5f9", margin: "10px 0" },
  billAction: { flex: "0 0 420px", padding: "50px", background: "#f8fafc", display: "flex", flexDirection: "column", justifyContent: "center", borderLeft: "1px solid #f1f5f9" },
  totalBlock: { textAlign: "right", marginBottom: "40px" },
  amountWrapper: { marginTop: "8px" },
  totalAmount: { fontSize: "3.5rem", fontWeight: 900, color: "#064e3b", lineHeight: "1" },
  checkoutBtn: { background: "#064e3b", color: "white", border: "none", padding: "24px", borderRadius: "18px", fontWeight: 900, fontSize: "1.1rem", cursor: "pointer", width: "100%" },
  heroBadge: { background: "#ecfdf5", color: "#065f46", padding: "8px 16px", borderRadius: "30px", fontSize: "0.75rem", fontWeight: 800, display: "flex", alignItems: "center", gap: "10px", border: "1px solid #d1fae5" },
  pulseDot: { width: "8px", height: "8px", background: "#10b981", borderRadius: "50%", boxShadow: "0 0 0 4px rgba(16, 185, 129, 0.2)" }
};


