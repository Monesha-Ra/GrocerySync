import { FC } from "react";
import { StockReport, StockUpdateResponse } from "../../types/InventoryTypes";
import {StatusBadge} from "./StatusBadge";

type Props = {
    rows:StockUpdateResponse[]
}

export const StockUpdateReport:FC<Props> = ({rows})=> {

    if (rows.length === 0) {

        return (

            <div style={{

                textAlign: "center",

                padding: "40px 0",

                color: "var(--muted)",

                fontFamily: "var(--mono)",

                fontSize: 13,

            }}>

                No report data yet. Upload a file to see results.

            </div>

        );

    }

    const cols = ["Row", "Status", "Product ID", "Stock", "Price", "Errors"];

    return (

        <div style={{ overflowX: "auto" }}>

            <table style={{

                width: "100%",

                borderCollapse: "collapse",

                fontFamily: "var(--mono)",

                fontSize: 13,

            }}>

                <thead>

                    <tr style={{ borderBottom: "2px solid var(--border)" }}>

                        {cols.map(c => (

                            <th key={c} style={{

                                padding: "10px 14px",

                                textAlign: "left",

                                fontSize: 10,

                                fontWeight: 700,

                                letterSpacing: "1px",

                                textTransform: "uppercase",

                                color: "var(--muted)",

                            }}>{c}</th>

                        ))}

                    </tr>

                </thead>

                <tbody>

                    {rows.map((r, i) => (

                        <tr key={i} style={{

                            borderBottom: "1px solid var(--border)",

                            transition: "background .15s",

                            background: i % 2 === 0 ? "transparent" : "rgba(0,0,0,.018)",

                        }}>

                            <td style={{ padding: "10px 14px", color: "var(--muted)" }}>#{r.rowNum}</td>

                            <td style={{ padding: "10px 14px" }}><StatusBadge isSuccess={r.isSuccess} /></td>

                            <td style={{ padding: "10px 14px", color: "var(--accent)" }}>{r.data.productId}</td>

                            <td style={{ padding: "10px 14px" }}>{r.data.stock ?? "—"}</td>

                            <td style={{ padding: "10px 14px" }}>

                                {r.data.price != null ? `Rs.${Number(r.data.price)}` : "—"}

                            </td>

                            <td style={{ padding: "10px 14px" }}>

                                {r.errors?.length > 0 ? (

                                    <ul style={{ listStyle: "none", display: "flex", flexDirection: "column", gap: 3 }}>

                                        {r.errors.map((e, j) => (

                                            <li key={j} style={{ color: "var(--danger)", fontSize: 11 }}>• {e}</li>

                                        ))}

                                    </ul>

                                ) : (

                                    <span style={{ color: "var(--success)", fontSize: 11 }}>—</span>

                                )}

                            </td>

                        </tr>

                    ))}

                </tbody>

            </table>

        </div>

    );

}