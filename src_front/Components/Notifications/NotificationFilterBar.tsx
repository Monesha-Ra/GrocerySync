import { FC } from "react";
import { Notification } from "../../types/NotificationTypes";

type NotificationType = Notification["type"] | "ALL";
type NotificationStatus = "ALL" | "READ" | "UNREAD";
export const ALL_TYPES: Notification["type"][] = ["PROMOTION", "DELIVERY", "RECURRING_LIST"];

type Props = {
  active: NotificationType;
  counts: Record<string, number>;
  onChange: (v: NotificationType) => void;
  statusFilter: NotificationStatus;
  onStatusChange: (v: NotificationStatus) => void;
  statusCounts: Record<string, number>;
}

export const FilterBar:FC<Props> = ({active,counts,onChange, statusFilter, onStatusChange, statusCounts}) => {
  const tabs: (NotificationType | "ALL")[] = ["ALL", ...ALL_TYPES];
  const statusTabs: NotificationStatus[] = ["ALL", "UNREAD", "READ"];

  const btnStyle = (isActive: boolean) => ({
    padding: "7px 14px",
    border: `1px solid ${isActive ? "var(--accent)" : "var(--border)"}`,
    borderRadius: 20,
    fontFamily: "var(--font)",
    fontSize: 12,
    fontWeight: 700,
    cursor: "pointer",
    transition: "all .15s",
    background: isActive ? "#eff6ff" : "var(--surface)",
    color: isActive ? "var(--accent)" : "var(--muted)",
    display: "flex",
    alignItems: "center",
    gap: 6,
  });

  return (
    <div style={{marginBottom: 24}}>

      {/* Row 1 - Type filter */}
      <div style={{ display: "flex", gap: 6, flexWrap: "wrap", marginBottom: 24 }}>
        {tabs.map((t) => {
          const isActive = active === t;
          const count = t === "ALL" ? Object.values(counts).reduce((a, b) => a + b, 0) : (counts[t] ?? 0);
          return (
            <button
              key={t}
              onClick={() => onChange(t)}
              style={{
                padding: "7px 14px",
                border: `1px solid ${isActive ? "var(--accent)" : "var(--border)"}`,
                borderRadius: 20,
                fontFamily: "var(--font)",
                fontSize: 12,
                fontWeight: 700,
                cursor: "pointer",
                transition: "all .15s",
                background: isActive ? "#eff6ff" : "var(--surface)",
                color: isActive ? "var(--accent)" : "var(--muted)",
                display: "flex",
                alignItems: "center",
                gap: 6,
              }}
            >

              {t === "ALL" ? "ALL" : t === "PROMOTION" ? "Deals & Promotions" : t == "DELIVERY" ? "Delivery & Pickup" : "Recurring Lists"}
              <span style={{
                background: isActive ? "var(--accent)" : "var(--border)",
                color: isActive ? "#fff" : "var(--muted)",
                borderRadius: 20,
                padding: "0 6px",
                fontSize: 10,
                fontWeight: 800,
                fontFamily: "var(--mono)",
              }}>
                {count}
              </span>
            </button>
          );
        })}
      </div>

      {/* Row 2 - Read/Unread filter */}
      <div style={{ display: "flex", gap: 6, flexWrap: "wrap" }}>
      {statusTabs.map((s) => {
        const isActive = statusFilter === s;
        const count = statusCounts[s] ?? 0;
        return (
          <button key={s} onClick={() => onStatusChange(s)}
            style={btnStyle(isActive)}>
            {s === "ALL" ? "All Messages" : s === "UNREAD" ? "Unread" : "Read"}
            {count > 0 && (
              <span style={{
                marginLeft: 6,
                background: isActive ? "white" : "var(--accent)",
                color: isActive ? "var(--accent)" : "white",
                borderRadius: 10,
                padding: "1px 7px",
                fontSize: 11
              }}>
                {count}
              </span>
            )}
          </button>
        );
      })}
    </div>
  </div>
  );
};