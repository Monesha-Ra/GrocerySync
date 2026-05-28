import { FC } from "react";
import { DeliverySchedule } from "../../types/SchedulingTypes";
import { S, STATUS_STYLES } from "../Global/GlobalStyle";
import { DeliveryStatusBadge, StatusBadge } from "../Inventory/StatusBadge";
import { formatDate, formatTime } from "../../utils/format";
import { TypeBadge } from "./TypeBadge";

type Props = {

  schedule: DeliverySchedule;

  onEdit: (s: DeliverySchedule) => void;

  onCancel: (s: DeliverySchedule) => void;

}
export const ScheduleCard:FC<Props> = ({schedule,onEdit,onCancel}) => {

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
          <h3 style={{ fontSize: 15, fontWeight: 800, color: "var(--text)" }}>{schedule.store.name}</h3>
          <DeliveryStatusBadge status={schedule.status} />
        </div>

        <p style={{ fontSize: 12, color: "var(--muted)", fontFamily: "var(--mono)", marginBottom: 12 }}>
          📍 {schedule.store.location}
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

        </div>

      </div>

      {/* Right: actions */}

      {mutable && (
        <div style={{ display: "flex", gap: 8, alignItems: "center", flexShrink: 0 }}>
          <button
            style={S.ghostBtn}
            onClick={() => onEdit(schedule)}
          >
            ✏ Edit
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