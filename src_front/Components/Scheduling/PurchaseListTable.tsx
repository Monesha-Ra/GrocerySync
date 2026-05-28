import { FC } from "react";
import { PurchaseListItem } from "../../types/SchedulingTypes";
import { S } from "../Global/GlobalStyle";
import { formatMoney } from "../../utils/format";
import { LocalStorage } from "../../utils/localStorage";
import { UserRole } from "../../types/AuthTypes";

type Props = { items: PurchaseListItem[] }

type ScheduleOwner = "USER" | "ADMIN";

export const PurchaseListTable: FC<Props> = ({ items }) => {

    const userRole = LocalStorage.getUserRole();

    const total = items.reduce((sum, it) => {

        // const disc = it.appliedPromotion ? it.priceAtPurchase * (it.appliedPromotion.percentage / 100) : 0;

        return sum + (it.priceAtPurchase) * it.quantity;

    }, 0);

    const userColumns = ["Product", "Store", "Unit Price", "Promotion", "Quantity", "Subtotal"]
    const adminColumns = ["Product ID", "Product", "Original price", "Purchased Price", "Promotion", "Quantity", "Stock", "Subtotal"]


    return (

        <div style={{ overflowX: "auto" }}>

            <table style={{ width: "100%", borderCollapse: "collapse", fontSize: 13 }}>

                <thead>

                    <tr style={{ borderBottom: "2px solid var(--border)" }}>

                        {
                            userRole === UserRole.USER ?
                                userColumns.map((h) => (

                                    <th key={h} style={{ padding: "10px 14px", textAlign: "left", fontSize: 10, fontWeight: 700, letterSpacing: "1px", textTransform: "uppercase", color: "var(--muted)", whiteSpace: "nowrap" }}>{h}</th>

                                )) :
                                adminColumns.map((h) => (

                                    <th key={h} style={{ padding: "10px 14px", textAlign: "left", fontSize: 10, fontWeight: 700, letterSpacing: "1px", textTransform: "uppercase", color: "var(--muted)", whiteSpace: "nowrap" }}>{h}</th>

                                ))
                        }

                    </tr>

                </thead>

                <tbody>

                    {items.map((it, i) => {

                        // const disc = it.appliedPromotion ? it.priceAtPurchase * (it.appliedPromotion.percentage / 100) : 0;

                        const subtotal = (it.priceAtPurchase) * it.quantity;

                        return (

                            <PurchaseListRow i={i} it={it} role={userRole!} subtotal={subtotal} />
                        );
                    })}
                </tbody>
                <tfoot>
                    <tr style={{ borderTop: "2px solid var(--border)" }}>
                        <td colSpan={7} style={{ padding: "12px 14px", fontSize: 12, fontWeight: 700, color: "var(--muted)", textTransform: "uppercase", letterSpacing: "0.5px" }}>Total</td>
                        <td style={{ padding: "12px 14px", fontFamily: "var(--mono)", fontSize: 15, fontWeight: 800, color: "var(--accent)" }}>{formatMoney(Number(total.toFixed(2)))}</td>
                    </tr>
                </tfoot>
            </table>
        </div>
    );
}

const PurchaseListRow = ({ it, subtotal, i, role }: { it: PurchaseListItem, subtotal: number, i: number, role: string }) => {
    if (role === UserRole.USER) {
        return (
            <tr key={it.id} style={{ borderBottom: "1px solid var(--border)", background: i % 2 === 0 ? "transparent" : "rgba(0,0,0,.018)" }}>
                <td style={{ padding: "11px 14px", fontWeight: 600 }}>{it.inventoryItem.product.name}</td>
                <td style={{ padding: "11px 14px", color: "var(--accent)", fontFamily: "var(--mono)", fontSize: 12 }}>{it.inventoryItem.store.name}</td>
                <td style={{ padding: "11px 14px", fontFamily: "var(--mono)", fontSize: 12 }}>{formatMoney(Number(it.priceAtPurchase.toFixed(2)))}</td>
                <td style={{ padding: "11px 14px" }}>
                    {it.appliedPromotion ? (
                        <span style={{ ...S.pill, background: "#fef3c7", color: "#92400e" }}>
                            {it.appliedPromotion.name} − {it.appliedPromotion.percentage}%
                        </span>
                    ) : (
                        <span style={{ color: "var(--muted)", fontSize: 12 }}>—</span>
                    )}
                </td>
                <td style={{ padding: "11px 14px", fontFamily: "var(--mono)", fontSize: 12 }}>×{it.quantity}</td>
                <td style={{ padding: "11px 14px", fontFamily: "var(--mono)", fontSize: 13, fontWeight: 700, color: "var(--text)" }}>
                    {formatMoney(Number(subtotal.toFixed(2)))}
                </td>
            </tr>
        )
    }

    return (
        <tr key={it.id} style={{ borderBottom: "1px solid var(--border)", background: i % 2 === 0 ? "transparent" : "rgba(0,0,0,.018)" }}>
            <td style={{ padding: "11px 14px", color:"var(--muted)" }}>#{it.inventoryItem.product.id}</td>
            <td style={{ padding: "11px 14px", fontWeight: 600 }}>{it.inventoryItem.product.name}</td>
            <td style={{ padding: "11px 14px", color: "var(--accent)", fontFamily: "var(--mono)", fontSize: 12 }}>{it.inventoryItem.price}</td>
            <td style={{ padding: "11px 14px", fontFamily: "var(--mono)", fontSize: 12 }}>{formatMoney(Number(it.priceAtPurchase.toFixed(2)))}</td>
            <td style={{ padding: "11px 14px" }}>
                {it.appliedPromotion ? (
                    <span style={{ ...S.pill, background: "#fef3c7", color: "#92400e" }}>
                        {it.appliedPromotion.name} − {it.appliedPromotion.percentage}%
                    </span>
                ) : (
                    <span style={{ color: "var(--muted)", fontSize: 12 }}>—</span>
                )}
            </td>
            <td style={{ padding: "11px 14px", fontFamily: "var(--mono)", fontSize: 12 }}>×{it.quantity}</td>
            <td style={{ padding: "11px 14px", fontFamily: "var(--mono)", fontSize: 12 }}>×{it.inventoryItem.stock}</td>
            <td style={{ padding: "11px 14px", fontFamily: "var(--mono)", fontSize: 13, fontWeight: 700, color: "var(--text)", }}>
                {formatMoney(Number(subtotal.toFixed(2)))}
            </td>
        </tr>
    )
}