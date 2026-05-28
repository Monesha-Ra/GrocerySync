import { FC } from "react";

type Props = { checked: boolean; onChange: (v: boolean) => void; label: string }

export const ToggleSwitch: FC<Props> = ({ checked, onChange, label }) => {

    return (
        <div
            style={{ display: "flex", alignItems: "center", gap: 12, cursor: "pointer", userSelect: "none" }}
            onClick={() => onChange(!checked)}
        >
            <div style={{
                width: 44, height: 24, borderRadius: 12,
                background: checked ? "var(--accent2)" : "var(--border)",
                position: "relative", transition: "background .2s", flexShrink: 0,
            }}>
                <div style={{
                    width: 18, height: 18, borderRadius: "50%", background: "#fff",
                    position: "absolute", top: 3,
                    left: checked ? 23 : 3,
                    transition: "left .2s",
                    boxShadow: "0 1px 3px rgba(0,0,0,.2)",
                }} />
            </div>
            <span style={{ fontSize: 13, fontWeight: 600, color: checked ? "var(--text)" : "var(--muted)" }}>{label}</span>
        </div>
    );

}

