import { FC } from "react";
import { ScheduleType } from "../../types/SchedulingTypes";

type Props = { value: ScheduleType; onChange: (v: ScheduleType) => void }

export const TypeToggle:FC<Props> = ({ value, onChange }) => {

  const opts: ScheduleType[] = ["DELIVERY", "PICKUP"];

  return (

    <div style={{ display: "flex", gap: 4, background: "var(--bg)", border: "1px solid var(--border)", borderRadius: "var(--radius)", padding: 4, width: "fit-content" }}>

      {opts.map((o) => (

        <button

          key={o}

          onClick={() => onChange(o)}

          style={{

            padding: "7px 18px",

            border: "none",

            borderRadius: 7,

            fontFamily: "var(--font)",

            fontSize: 12,

            fontWeight: 700,

            cursor: "pointer",

            transition: "all .2s",

            background: value === o ? "var(--accent)" : "transparent",

            color: value === o ? "#fff" : "var(--muted)",

          }}

        >

          {o === "DELIVERY" ? " Delivery" : " Pickup"}

        </button>

      ))}

    </div>

  );

}