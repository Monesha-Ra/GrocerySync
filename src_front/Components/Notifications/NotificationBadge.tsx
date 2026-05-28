import { FC } from "react";
import { Notification } from "../../types/NotificationTypes";
import { S } from "../Global/GlobalStyle";

type Props = { type: Notification["type"] }
export const NotificationBadge:FC<Props> = ({ type })=> {

  return (
    <span style={{ ...S.pill, background: type === "PROMOTION" ? "#eff6ff" : "#f5f3ff", color: type === "PROMOTION" ? "#2563eb" : "#7c3aed" }}>
      {type === "PROMOTION" ? "Delivery" : "Pickup"}

    </span>

  );

}