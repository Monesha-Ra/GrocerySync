import { FC } from "react";
import { ScheduleType } from "../../types/SchedulingTypes";
import { S } from "../Global/GlobalStyle";

type Props = { type: ScheduleType|string }
export const TypeBadge:FC<Props> = ({ type })=> {

  return (

    <span style={{ ...S.pill, background: type === "DELIVERY" ? "#eff6ff" : "#f5f3ff", color: type === "DELIVERY" ? "#2563eb" : "var(--accent)" }}>

      {type}
    </span>

  );

}