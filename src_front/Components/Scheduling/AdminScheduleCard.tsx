import { FC, useState } from "react";
import { DeliverySchedule, PurchaseListItem } from "../../types/SchedulingTypes";
import { S, STATUS_STYLES } from "../Global/GlobalStyle";
import { DeliveryStatusBadge, StatusBadge } from "../Inventory/StatusBadge";
import { formatDate, formatMoney, formatTime } from "../../utils/format";
import { TypeBadge } from "./TypeBadge";

type Props = {
    schedule: DeliverySchedule;
    onComplete: (s: number) => void;
    onCancel: (s: DeliverySchedule) => void;
    setSelectedScheduleItems: React.Dispatch<React.SetStateAction<PurchaseListItem[]>>

}
export const AdminScheduleCard: FC<Props> = ({ schedule, onComplete, onCancel, setSelectedScheduleItems }) => {

    const mutable = schedule.status === "SCHEDULED";

    return (
        <div style={{
            ...S.card,
            borderLeft: `3px solid ${STATUS_STYLES[schedule.status].color}`,
            display: "flex",
            justifyContent: "space-between",
            alignItems: "flex-start",
            gap: 20,
            flexWrap: "wrap",
        }}>
            {/* Left: store + schedule info */}
            <div style={{ flex: 1, minWidth: 240 }}>
                <div style={{ display: "flex", alignItems: "center", gap: 10, marginBottom: 6 }}>
                    <h3 style={{ fontSize: 15, fontWeight: 800, color: "var(--text)" }}>{schedule.customerName}</h3>
                    <DeliveryStatusBadge status={schedule.status} />
                </div>

                <p style={{ fontSize: 12, color: "var(--muted)", fontFamily: "var(--mono)", marginBottom: 12 }}>
                    📍 {schedule.deliveryAddress}
                </p>

                <div style={{ display: "flex", gap: 24, flexWrap: "wrap" }}>
                    <div>
                        <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px", color: "var(--muted)", textTransform: "uppercase", marginBottom: 3 }}>Date</p>
                        <p style={{ fontFamily: "var(--mono)", fontSize: 13, color: "var(--text)", fontWeight: 500 }}>{formatDate(schedule.date)}</p>
                    </div>

                    <div>
                        <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px", color: "var(--muted)", textTransform: "uppercase", marginBottom: 3 }}>Time Slot</p>
                        <p style={{ fontFamily: "var(--mono)", fontSize: 13, color: "var(--text)", fontWeight: 500 }}>
                            {formatTime(schedule.startTime)} – {formatTime(schedule.endTime)}
                        </p>
                    </div>

                    <div>
                        <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px", color: "var(--muted)", textTransform: "uppercase", marginBottom: 3 }}>Type</p>
                        <TypeBadge type={schedule.type} />
                    </div>

                    <div>
                        <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px", color: "var(--muted)", textTransform: "uppercase", marginBottom: 3 }}>Order value</p>
                        <p style={{ fontFamily: "var(--mono)", fontSize: 13, color: "var(--text)", fontWeight: 500 }}>
                            {formatMoney(schedule.purchaseListItems.reduce((sum, it) => sum + (it.priceAtPurchase * it.quantity), 0))}
                        </p>
                    </div>

                </div>

                <button

                    onClick={() => { setSelectedScheduleItems(schedule.purchaseListItems) }}

                    style={{ display: "flex", alignItems: "center", gap: 7, padding: "8px 16px", background: "transparent", border: `1px solid var(--accent2)`, borderRadius: "var(--radius)", color: "var(--accent2)", fontFamily: "var(--font)", fontSize: 13, fontWeight: 600, cursor: "pointer", transition: "all .2s" }}

                >
                    View Items
                    {schedule.purchaseListItems.length > 0 && (
                        <span style={{ ...S.pill, background: "#ede9fe", color: "var(--accent2)", padding: "1px 8px", fontSize: 10 }}>{schedule.purchaseListItems.length}</span>
                    )}
                </button>

            </div>

            {/* Right: actions */}

            {mutable && (
                <div style={{ display: "flex", gap: 8, alignItems: "center", flexShrink: 0 }}>
                    <button
                        style={S.successBtn}
                        onClick={() => onComplete(schedule.id)}
                    >
                        ✏ Mark as Completed
                    </button>

                    <button
                        style={S.dangerBtn}
                        onClick={() => onCancel(schedule)}
                    >
                        ✕ Cancel
                    </button>
                </div>
            )}
        </div>
    );

}