import { FC, useEffect, useState } from "react";
import { InventoryItem, Promotion } from "../../types/ProductTypes";
import { S } from "../Global/GlobalStyle";
import { PromotionAPI } from "../../api/promotionApi";



export const ApplyPromotionsComponent: FC = () => {

    const [pendingSelections, setPendingSelections] = useState<Record<number, number>>({});

    const [items, setItems] = useState<InventoryItem[]>([]);
    const [activePromotions, setActivePromotions] = useState<Promotion[]>([]);

    useEffect(() => {
        const fetchData = async () => {
            const [i, p] = await Promise.all([
                PromotionAPI.getInventoryItems({}),
                PromotionAPI.getAllPromotions({ active: true })
            ])
            if (i.success && p.success) {
                setItems(i.data!)
                setActivePromotions(p.data!)
            } else {
                alert(i.error!)
            }
        }
        fetchData()
    }, [])

    const setPending = (itemId: number, promotionId: number) =>
        setPendingSelections((prev) => ({ ...prev, [itemId]: promotionId }));

    const clearPending = (itemId: number) =>
        setPendingSelections((prev) => { const next = { ...prev }; delete next[itemId]; return next; });

    const handleApplyPromotion = async (itemId: number) => {
        const promoId = pendingSelections[itemId];
        if (!promoId) return;
        const res = await PromotionAPI.applyPromotion(itemId, promoId);
        if (res.success) {
            setItems((prev) => prev.map((p) => p.id === itemId ? { ...p, promotion: res.data!, isSuggested: false } : p))
        } else {
            alert(res.error)
        }
        clearPending(itemId);
    };

    const handleRemovePromotion = async (itemId: number) => {
        const res = await PromotionAPI.removePromotion(itemId);
        if (res.success) {
            setItems((prev) => prev.map((p) => p.id === itemId ? { ...p, promotion: null } : p))

        } else {
            alert(res.error)
        }
    }

    const suggested = items.filter((i) => i.isSuggested);
    const promoted = items.filter((i) => i.promotion)
    const rest = items.filter((i) => !suggested.includes(i) && !promoted.includes(i));
    const orderedItems = [...suggested, ...promoted, ...rest];

    return (
        <div>
            {suggested.length > 0 && (
                <div style={{ display: "flex", alignItems: "center", gap: 8, marginBottom: 14, padding: "8px 14px", background: "#fefce8", border: "1px solid #fde68a", borderRadius: "var(--radius)" }}>
                    <span style={{ fontSize: 14 }}></span>
                    <p style={{ fontSize: 12, color: "#92400e", fontWeight: 600 }}>
                        {suggested.length} item{suggested.length !== 1 ? "s are" : " is"} suggested for a promotion based on performance.
                    </p>
                </div>
            )}

            <div style={{ ...S.card, padding: 0, overflow: "hidden" }}>
                <div style={{ padding: "16px 20px", borderBottom: "1px solid var(--border)", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                    <p style={{ ...S.sectionTitle, marginBottom: 0 }}>Inventory Items</p>
                    <span style={{ fontSize: 10, fontFamily: "var(--mono)", color: "var(--muted)", background: "var(--bg)", padding: "3px 10px", border: "1px solid var(--border)", borderRadius: 20 }}>
                        {items.length} items
                    </span>
                </div>

                <div style={{ overflowX: "auto" }}>
                    <table style={{ width: "100%", borderCollapse: "collapse", fontSize: 13 }}>
                        <thead>
                            <tr style={{ borderBottom: "2px solid var(--border)" }}>
                                {["ID", "Product", "Stock", "Price", "Promotion"].map((h) => (
                                    <th key={h} style={{ padding: "10px 16px", textAlign: "left", fontSize: 10, fontWeight: 700, letterSpacing: "1px", textTransform: "uppercase", color: "var(--muted)", whiteSpace: "nowrap" }}>{h}</th>
                                ))}
                            </tr>
                        </thead>

                        <tbody>
                            {orderedItems.map((item, i) => (
                                <tr
                                    key={item.id}
                                    style={{
                                        borderBottom: "1px solid var(--border)",
                                        background: item.isSuggested
                                            ? "#fffbeb"
                                            : i % 2 === 0 ? "transparent" : "rgba(0,0,0,.018)",
                                    }}
                                >
                                    {/* ID */}
                                    <td style={{ padding: "12px 16px" }}>
                                        <span style={{ fontFamily: "var(--mono)", fontSize: 11, color: "var(--muted)" }}>#{item.product.id}</span>
                                    </td>

                                    {/* Name */}
                                    <td style={{ padding: "12px 16px", fontWeight: 600, color: "var(--text)" }}>{item.product.name}</td>

                                    {/* Stock */}
                                    <td style={{ padding: "12px 16px", fontFamily: "var(--mono)", fontSize: 12, color: "var(--text)" }}>{item.stock}</td>

                                    {/* Price */}
                                    <td style={{ padding: "12px 16px", fontFamily: "var(--mono)", fontSize: 12, color: "var(--text)" }}>
                                        Rs.{item.price.toFixed(2)}
                                    </td>

                                    {/* Promotion column */}
                                    <td style={{ padding: "10px 16px", minWidth: 320 }}>
                                        {item.promotion ? (
                                            // ── Has promotion: show badge + remove button ──────────
                                            <div style={{ display: "flex", alignItems: "center", gap: 10, flexWrap: "wrap" }}>
                                                <span style={{ ...S.pill, background: "#ede9fe", color: "#6d28d9", fontSize: 12, padding: "4px 12px" }}>
                                                    {item.promotion.name}-{item.promotion.type}-{item.promotion.percentage}%
                                                </span>
                                                <button
                                                    style={S.dangerBtn}
                                                    onClick={() => handleRemovePromotion(item.id)}
                                                >
                                                    ✕ Remove
                                                </button>
                                            </div>
                                        ) : (
                                            // ── No promotion: dropdown + confirm button ────────────
                                            <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
                                                <div style={{ flex: 1, position: "relative", minWidth: 200 }}>
                                                    <select
                                                        style={{ ...S.select, width: "100%" }}
                                                        value={pendingSelections[item.id] ?? ""}
                                                        onChange={(e) => {
                                                            if (e.target.value) setPending(item.id, Number(e.target.value));
                                                            else clearPending(item.id);
                                                        }}
                                                    >
                                                        <option value="" disabled>Select promotion…</option>
                                                        {activePromotions.map((p) => (
                                                            <option key={p.id} value={p.id}>
                                                                {p.name} — {p.type} — {p.percentage}%
                                                            </option>
                                                        ))}
                                                    </select>
                                                    <span style={{ position: "absolute", right: 12, top: "50%", transform: "translateY(-50%)", pointerEvents: "none", color: "var(--muted)", fontSize: 11 }}>▾</span>
                                                </div>

                                                <button
                                                    style={{
                                                        ...S.successBtn,
                                                        opacity: pendingSelections[item.id] ? 1 : 0.4,
                                                        cursor: pendingSelections[item.id] ? "pointer" : "default",
                                                    }}
                                                    disabled={!pendingSelections[item.id]}
                                                    onClick={() => handleApplyPromotion(item.id)}
                                                    title="Apply promotion"
                                                >
                                                    ✓ Apply
                                                </button>
                                            </div>
                                        )}
                                    </td>
                                </tr>
                            ))}
                            {orderedItems.length === 0 && (
                                <tr>
                                    <td colSpan={5} style={{ padding: "48px 16px", textAlign: "center", color: "var(--muted)", fontFamily: "var(--mono)", fontSize: 13 }}>
                                        No inventory items found.
                                    </td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            </div>
        </div >

    );

}

