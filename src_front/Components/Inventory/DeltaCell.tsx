import { FC } from "react";
import { formatMoney } from "../../utils/format";

type Props = {
    oldVal:number,
    newVal:number,
    type:"PRICE" | "STOCK"
}
export const DeltaCell:FC<Props> = ({ oldVal, newVal,type}) => {

  const unchanged = String(oldVal) === String(newVal);

  if (unchanged) {

    return (

      <span style={{ fontFamily: "var(--mono)", fontSize: 13, color: "var(--muted)" }}>

        {type === "PRICE" ?  formatMoney(newVal) : newVal}

      </span>

    );

  }

  return (

    <span style={{ display: "inline-flex", alignItems: "center", gap: 5, flexWrap: "wrap" }}>

      <span style={{

        fontFamily: "var(--mono)",

        fontSize: 12,

        fontWeight: 500,

        color: "#b91c1c",

        background: "#fee2e2",

        padding: "2px 7px",

        borderRadius: 5,

        textDecoration: "line-through",

        textDecorationColor: "#fca5a5",

      }}>

        {type === "PRICE" ?  formatMoney(oldVal) : oldVal}

      </span>

      <span style={{ color: "var(--muted)", fontSize: 11, fontWeight: 700 }}>→</span>

      <span style={{

        fontFamily: "var(--mono)",

        fontSize: 12,

        fontWeight: 500,

        color: "#15803d",

        background: "#dcfce7",

        padding: "2px 7px",

        borderRadius: 5,

      }}>

        {type === "PRICE" ?  formatMoney(newVal) : newVal}

      </span>

    </span>

  );

}