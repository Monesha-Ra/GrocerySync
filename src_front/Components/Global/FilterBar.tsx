import { FC } from "react";
import { ScheduleStatus } from "../../types/SchedulingTypes";


type Props = {
  active: string;
  counts?: Record<string, number>;
  items: string[]
  onChange: (v: string) => void;
  defaultLabel?: string;
}

export const FilterBar: FC<Props> = ({ active, counts, onChange, items, defaultLabel = "ALL" }) => {
  const tabs: (string)[] = defaultLabel ? [defaultLabel, ...items] : [...items]

  return (
    <div style={{ display: "flex", gap: 6, flexWrap: "wrap", marginBottom: 24 }}>
      {tabs.map((t) => {
        const isActive = active === t;
        const count = counts ? t === "ALL" ? Object.values(counts).reduce((a, b) => a + b, 0) : (counts[t] ?? 0) : null;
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
            {t}
            {count !== null && <span style={{
              background: isActive ? "var(--accent)" : "var(--border)",
              color: isActive ? "#fff" : "var(--muted)",
              borderRadius: 20,
              padding: "0 6px",
              fontSize: 10,
              fontWeight: 800,
              fontFamily: "var(--mono)",
            }}>
              {count}
            </span>}
          </button>
        );
      })}
    </div>
  );
}