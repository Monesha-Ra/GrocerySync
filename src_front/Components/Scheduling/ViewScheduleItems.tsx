import { FC } from "react"
import { PurchaseListItem } from "../../types/SchedulingTypes";
import { PurchaseListTable } from "./PurchaseListTable";

type Props = {
    onClose: () => void;
    items: PurchaseListItem[]
}

const ViewScheduleItems: FC<Props> = ({ onClose, items }) => {
    return (
        <>
            <div className="modal-backdrop " style={{
                position: "fixed",
                inset: 0,
                background: "rgba(0,0,0,0.4)",
                backdropFilter: "blur(4px)",
                zIndex: 100,
                display: "flex",
                justifyContent: "center",
                alignItems: "center",
            }} onClick={(e) => e.target === e.currentTarget && onClose()}>
                <div style={{
                    background: "var(--surface)",
                    border: "1px solid var(--border)",
                    borderRadius: "var(--radius)",
                    boxShadow: "0 8px 40px rgba(0,0,0,.14)",
                    width: "80%",
                    // maxWidth: 480,
                    padding: 28,
                }}>
                    <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", marginBottom: 24 }}>
                        <div>
                            {/* <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px", color: "var(--accent)", textTransform: "uppercase", marginBottom: 3 }}>Items</p> */}
                            <h2 style={{ fontSize: 18, fontWeight: 800, color: "var(--accent2)" }}>Items</h2>
                            <p style={{ fontSize: 12, color: "var(--muted)", fontFamily: "var(--mono)", marginTop: 2 }}>{items.length} items</p>
                        </div>
                        <button onClick={onClose} style={{ background: "none", border: "none", fontSize: 20, cursor: "pointer", color: "var(--muted)", lineHeight: 1 }}>×</button>
                    </div>
                    <PurchaseListTable items={items} />
                    
                </div>
            </div>
        </>
    )
}

export default ViewScheduleItems

{/* <table style={{ width: "100%", borderCollapse: "collapse", fontSize: 13 }}>
                        <thead>
                            <tr style={{ borderBottom: "1px solid var(--border)" }}>
                                {["ID", "Product", "Price", "Quantity", ""].map((h) => (
                                    <th key={h} style={{ padding: "9px 16px", textAlign: "left", fontSize: 10, fontWeight: 700, letterSpacing: "1px", textTransform: "uppercase", color: "var(--muted)" }}>{h}</th>
                                ))}
                            </tr>
                        </thead>
                        <tbody>
                            {items.map((item, i) => (
                                <tr key={item.id} style={{ borderBottom: "1px solid var(--border)", background: i % 2 === 0 ? "transparent" : "rgba(0,0,0,.02)" }}>
                                    <td style={{ padding: "10px 16px", fontFamily: "var(--mono)", fontSize: 11, color: "var(--muted)" }}>#{item.id}</td>
                                    <td style={{ padding: "10px 16px", fontWeight: 600, color: "var(--text)" }}>{item.product.name}</td>
                                    <td style={{ padding: "10px 16px", fontFamily: "var(--mono)", fontSize: 12 }}>{item.stock}</td>
                                    <td style={{ padding: "10px 16px", fontFamily: "var(--mono)", fontSize: 12 }}> <DeltaCell oldVal={item.price} newVal={item.price * (1 - promotion!.percentage / 100)} type="PRICE" /> </td>
                                    <td style={{ padding: "10px 16px", textAlign: "right" }}>
                                        <button style={S.dangerBtn} onClick={() => handleRemove(item.id)}>✕ Remove</button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table> */}