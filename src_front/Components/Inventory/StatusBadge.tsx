import { FC } from "react";
import { ScheduleStatus } from "../../types/SchedulingTypes";
import { S, STATUS_STYLES } from "../Global/GlobalStyle";

type Props = {
    isSuccess: boolean
}
export const StatusBadge: FC<Props> = ({ isSuccess }) => {
    const map = {
        SUCCESS: { bg: "#dcfce7", color: "#15803d", label: "Success" },
        FAILED: { bg: "#fee2e2", color: "#b91c1c", label: "Failed" },
    };

    const s = isSuccess ? map.SUCCESS : map.FAILED;

    return (
        <span style={{
            display: "inline-block",
            padding: "2px 10px",
            borderRadius: 20,
            background: s.bg,
            color: s.color,
            fontSize: 11,
            fontWeight: 700,
            fontFamily: "var(--mono)",
            letterSpacing: "0.5px",

        }}>
            {s.label}
        </span>

    );

}



export const DeliveryStatusBadge = ({ status }: { status: ScheduleStatus }) => {
    const s = STATUS_STYLES[status];
    return (
        <span style={{ ...S.pill, background: s.bg, color: s.color }}>
            {status}
        </span>
    )
}

