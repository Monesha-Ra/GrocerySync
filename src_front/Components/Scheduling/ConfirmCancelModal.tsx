import { FC } from "react";
import { DeliverySchedule } from "../../types/SchedulingTypes";
import { formatDate } from "../../utils/format";
import { S } from "../Global/GlobalStyle";
import { LocalStorage } from "../../utils/localStorage";
import { UserRole } from "../../types/AuthTypes";

type Props = {
  schedule: DeliverySchedule;
  onClose: () => void;
  onConfirm: (id: number) => Promise<void>;
  isLoading: boolean;
}

export const ConfirmCancelModal: FC<Props> = ({ schedule, onClose, onConfirm, isLoading }) => {
  const userRole = LocalStorage.getUserRole();
  return (

    <div className="modal-backdrop" style={{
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
        border: "1px solid #fca5a5",
        borderRadius: "var(--radius)",
        boxShadow: "0 8px 40px rgba(0,0,0,.14)",
        width: "100%",
        maxWidth: 420,
        padding: 28,
      }}>

        <div style={{ marginBottom: 20 }}>
          <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px", color: "var(--danger)", textTransform: "uppercase", marginBottom: 6 }}>Cancel Schedule</p>
          <h2 style={{ fontSize: 17, fontWeight: 800, color: "var(--text)", marginBottom: 8 }}>Are you sure?</h2>
          {
            userRole === UserRole.USER ?
              <p style={{ fontSize: 13, color: "var(--muted)", lineHeight: 1.6 }}>
                You're about to cancel your{" "}
                <strong style={{ color: "var(--text)" }}>{schedule.type.toLowerCase()}</strong>{" "}
                from <strong style={{ color: "var(--text)" }}>{schedule.store.name}</strong> on{" "}
                <strong style={{ color: "var(--text)" }}>{formatDate(schedule.date)}</strong>.
                This action cannot be undone.
              </p> :
              <p style={{ fontSize: 13, color: "var(--muted)", lineHeight: 1.6 }}>
                You're about to cancel the {" "}
                <strong style={{ color: "var(--text)" }}>{schedule.type.toLowerCase()}</strong>{" "}
                {schedule.type === "DELIVERY" ? "to" : "by"} {" "}
                <strong style={{ color: "var(--text)" }}>{schedule.customerName} {schedule.type === "DELIVERY" && `(${schedule.deliveryAddress})`}</strong> on{" "}
                <strong style={{ color: "var(--text)" }}>{formatDate(schedule.date)}</strong>.
                This action cannot be undone.
              </p>

          }
        </div>

        <div style={{ display: "flex", gap: 10, justifyContent: "flex-end" }}>
          <button style={S.ghostBtn} onClick={onClose}>Keep It</button>
          <button
            style={{ ...S.dangerBtn, opacity: isLoading ? 0.5 : 1, background: "#fee2e2" }}
            disabled={isLoading}
            onClick={() => onConfirm(schedule.id)}
          >
            {isLoading ? "Cancelling…" : "Yes, Cancel"}
          </button>
        </div>
      </div>
    </div>

  );

}