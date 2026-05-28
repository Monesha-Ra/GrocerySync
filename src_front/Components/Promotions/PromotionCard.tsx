import { ChangeEvent, FC, useEffect, useState } from "react";
import { UpdatePromotionForm } from "../../types/PromotionTypes";
import { InventoryItem, Promotion } from "../../types/ProductTypes";
import { TypeBadge } from "../Scheduling/TypeBadge";
import { formatDateTime } from "../../utils/format";
import { S } from "../Global/GlobalStyle";
import { PromotionAPI } from "../../api/promotionApi";
import { DeltaCell } from "../Inventory/DeltaCell";

interface ManagePromotionsProps {
    promotion: Promotion;
    isUpdating:boolean;
    handleUpdate:(promotionId:number,form:UpdatePromotionForm)=>void;
    handleDelete:(promotionId:number)=>void;
}

export const PromotionCard: FC<ManagePromotionsProps> = ({ promotion ,isUpdating,handleDelete,handleUpdate}) => {

    const [isExpanded, setIsExpanded] = useState(false);
    const [itemsFetched, setItemsFetched] = useState(false);

    const [appliedItems, setAppliedItems] = useState<InventoryItem[]>([]);
    const [form, setForm] = useState<UpdatePromotionForm>({ description: promotion.description, endDate: promotion.endDate, name: promotion.name, startDate: promotion.startDate, type: promotion.type });

    const handleChange = (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }))
    }

    const handleFetchItems = async (promotionId: number) => {
        const res = await PromotionAPI.getInventoryItems({ promotionId })
        if (res.success) {
            setAppliedItems(res.data!)
        } else {
            alert(res.error)
        }
    }

    

    const handleRemove = async (inventoryItemId: number) => {
        const res = await PromotionAPI.removePromotion(inventoryItemId);
        if (res.success) {
            setAppliedItems((prev) => prev.filter((p) => p.id !== inventoryItemId))
        }else{
            alert(res.error)
        }
    }

    const isDirty = form.name !== promotion!.name || form.type !== promotion!.type ||
        form.description !== promotion!.description || form.startDate !== promotion!.startDate || form.endDate !== promotion!.endDate;

    const endInvalid = !!form.endDate && !!form.startDate && new Date(form.endDate) <= new Date(form.startDate);
    const isValid = form.name.trim() !== "" && form.startDate !== "" && form.endDate !== "" && !endInvalid;

    const handleToggleItems = () => {
        if (!itemsFetched) { handleFetchItems(promotion!.id); setItemsFetched(true); }
        setIsExpanded((v) => !v);
    };

    return (
        <div style={{ background: "var(--surface)", border: "1px solid var(--border)", borderRadius: "var(--radius)", marginBottom: 16, boxShadow: "0 1px 6px rgba(0,0,0,.06)", overflow: "hidden" }}>

            {/* Header bar */}
            <div style={{ padding: "13px 20px", borderBottom: "1px solid var(--border)", display: "flex", alignItems: "center", justifyContent: "space-between", gap: 12, background: "var(--bg)" }}>
                <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
                    <TypeBadge type={promotion!.type} />
                    <span style={{ fontFamily: "var(--mono)", fontSize: 12, color: "var(--muted)" }}>#{promotion!.id}</span>
                </div>
                <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
                    <span style={{ fontSize: 11, color: "var(--muted)", fontFamily: "var(--mono)" }}>
                        {formatDateTime(promotion!.startDate)} → {formatDateTime(promotion!.endDate)}
                    </span>
                    {promotion.percentage && <span style={{ ...S.pill, background: "#dcfce7", color: "#15803d", fontSize: 11 }}>{promotion.percentage}% off</span>}
                    {promotion.isSeasonal && <span style={{ ...S.pill, background: "#dcfce7", color: "#15803d", fontSize: 11 }}>Seasonal</span>}
                </div>
            </div>

            {/* Editable body */}
            <div style={{ padding: 20 }}>
                <div style={{ ...S.grid2, marginBottom: 14 }}>
                    <div>
                        <label style={S.label}>Name</label>
                        <input style={S.input} value={form.name} onChange={handleChange} name="name" />
                    </div>
                    <div>
                        <label style={S.label}>Type</label>
                        <input style={S.input} value={form.type} onChange={handleChange} name="type" />
                    </div>

                </div>
                <div style={{ marginBottom: 14 }}>

                    <label style={S.label}>Description</label>

                    <textarea style={{ ...S.input, resize: "vertical", minHeight: 64, fontFamily: "var(--font)", fontSize: 13, lineHeight: 1.6 }} value={form.description} onChange={handleChange} name="description" />

                </div>

                <div style={{ ...S.grid2, marginBottom: 20 }}>

                    <div>

                        <label style={S.label}>Start Date & Time</label>

                        <input style={S.input} type="datetime-local" value={form.startDate} onChange={handleChange} name="startDate" />

                    </div>

                    <div>

                        <label style={S.label}>End Date & Time</label>

                        <input style={{ ...S.input, borderColor: endInvalid ? "var(--danger)" : "var(--border)" }} type="datetime-local" value={form.endDate} min={form.startDate || undefined} onChange={handleChange} name="endDate" />

                        {endInvalid && <p style={{ fontSize: 11, color: "var(--danger)", marginTop: 5, fontFamily: "var(--mono)" }}>End must be after start</p>}

                    </div>

                </div>

                {/* Action row */}

                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: 10 }}>

                    <button

                        onClick={handleToggleItems}

                        style={{ display: "flex", alignItems: "center", gap: 7, padding: "8px 16px", background: isExpanded ? "#ede9fe" : "transparent", border: `1px solid ${isExpanded ? "var(--accent2)" : "var(--border)"}`, borderRadius: "var(--radius)", color: isExpanded ? "var(--accent2)" : "var(--muted)", fontFamily: "var(--font)", fontSize: 13, fontWeight: 600, cursor: "pointer", transition: "all .2s" }}

                    >

                        <span style={{ display: "inline-block", transition: "transform .2s", transform: isExpanded ? "rotate(90deg)" : "rotate(0deg)" }}>▶</span>

                        {isExpanded ? "Hide Items" : "View Items"}

                        {appliedItems.length > 0 && (

                            <span style={{ ...S.pill, background: "#ede9fe", color: "var(--accent2)", padding: "1px 8px", fontSize: 10 }}>{appliedItems.length}</span>

                        )}

                    </button>

                    <div style={{ display: "flex", gap: 8 }}>

                        <button style={{ ...S.dangerBtn, padding: "9px 18px", fontSize: 13 }} onClick={() => handleDelete(promotion!.id)}>

                            🗑 Delete

                        </button>

                        {new Date() < new Date(promotion!.endDate) && <button

                            style={{ ...S.primaryBtn, fontSize: 13, padding: "9px 18px", opacity: (!isDirty || !isValid) ? 0.45 : 1 }}

                            disabled={!isDirty || !isValid || isUpdating}

                            onClick={() => handleUpdate(promotion!.id, form)}

                        >

                           {isUpdating ? "Updating..." :  "↑ Update"}

                        </button>}

                    </div>

                </div>

            </div>

            {/* Expanded items panel */}

            {isExpanded && (

                <div style={{ borderTop: "1px solid var(--border)", background: "var(--bg)" }}>

                    {appliedItems.length === 0 ? (

                        <p style={{ padding: "24px 20px", textAlign: "center", fontSize: 13, color: "var(--muted)", fontFamily: "var(--mono)" }}>

                            No items have this promotion applied.

                        </p>

                    ) : (

                        <table style={{ width: "100%", borderCollapse: "collapse", fontSize: 13 }}>

                            <thead>

                                <tr style={{ borderBottom: "1px solid var(--border)" }}>

                                    {["ID", "Product", "Stock", "Price", ""].map((h) => (

                                        <th key={h} style={{ padding: "9px 16px", textAlign: "left", fontSize: 10, fontWeight: 700, letterSpacing: "1px", textTransform: "uppercase", color: "var(--muted)" }}>{h}</th>

                                    ))}

                                </tr>

                            </thead>

                            <tbody>

                                {appliedItems.map((item, i) => (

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

                        </table>

                    )}

                </div>

            )}

        </div>

    );

}