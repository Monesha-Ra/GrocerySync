import { FC } from "react";
import { Notification } from "../../types/NotificationTypes";
import { S } from "../Global/GlobalStyle";

type Props = {
  notification: Notification;
  onClose: () => void;
  onConfirm: (id: number) => Promise<void>;
  isLoading: boolean;
}

export const ConfirmDeleteModal:FC<Props> = ({notification,onClose,onConfirm,isLoading}) => {
    return (
        <>
        {/* Backdrop */}
        <div style={{
            position: "fixed",
            inset: 0,
            background: "rgba(0,0,0,0.4)", 
            backdropFilter: "blur(4px)",
            zIndex: 100,
            display: "flex",
            justifyContent: "center",
            alignItems: "center",
        }}
        onClick={(e) => e.target === e.currentTarget && onClose()}>
          
            {/* Modal box */}
            <div style={{
            background: "var(--surface)",
            border: "1px solid #fca5a5",
            borderRadius: "var(--radius)",
            boxShadow: "0 8px 40px rgba(0,0,0,.14)",
            width: 420,
            padding: 28,
            }}>
        
            <div style={{ marginBottom: 20 }}>
              <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px",
                  color: "var(--danger)", textTransform: "uppercase", marginBottom: 4 }}>
                Notifications
              </p>
        
              <h2 style={{ fontSize: 17, fontWeight: 800,
                  color: "var(--text)", marginBottom: 8 }}>
                Are you sure?
              </h2>
        
              <p style={{ fontSize: 13, color: "var(--muted)", lineHeight: 1.6 }}>
                You're about to delete the notification{" "}
                <strong style={{ color: "var(--text)" }}>
                  {notification.name}
                </strong>.{" "}
                This action cannot be undone.
              </p>
            </div>
        
            <div style={{ display: "flex", gap: 10, justifyContent: "flex-end" }}>
              <button style={S.ghostBtn} onClick={onClose}>
                Keep It
              </button>
              <button
                style={{ ...S.dangerBtn, opacity: isLoading ? 0.5 : 1,
                    background: "#fee2e2" }}
                disabled={isLoading}
                onClick={() => onConfirm(notification.id)}
              >
                {isLoading ? "Deleting…" : "Yes, Delete"}
              </button>
            </div>
        
          </div>
        </div>
        </>
    );
};