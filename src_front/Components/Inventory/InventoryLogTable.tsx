import { FC } from "react";
import { InventoryChangeLog } from "../../types/InventoryTypes";
import { DeltaCell } from "./DeltaCell";
import { formatDate, formatDateTime } from "../../utils/format";

type Props = {
    rows:InventoryChangeLog[];
}

export const InventoryChangeLogTable:FC<Props> = ({ rows }) => {

  

  const cols = [

    { label: "ID",           width: 60  },

    { label: "Product ID",   width: 110 },

    { label: "Product Name", width: 160 },

    { label: "Price",        width: 180 },

    { label: "Stock",        width: 160 },

    { label: "Recorded At",  width: 170 },

  ];

  return (

    <div style={{ overflowX: "auto" }}>

      <table style={{

        width: "100%",

        borderCollapse: "collapse",

        fontSize: 13,

      }}>

        <thead>

          <tr style={{ borderBottom: "2px solid var(--border)" }}>

            {cols.map((c) => (

              <th key={c.label} style={{

                padding: "11px 16px",

                textAlign: "left",

                fontSize: 10,

                fontWeight: 700,

                letterSpacing: "1px",

                textTransform: "uppercase",

                color: "var(--muted)",

                minWidth: c.width,

                whiteSpace: "nowrap",

              }}>

                {c.label}

              </th>

            ))}

          </tr>

        </thead>

        <tbody>

          {rows.length === 0 ? (

            <tr>

              <td colSpan={cols.length} style={{

                padding: "48px 16px",

                textAlign: "center",

                color: "var(--muted)",

                fontFamily: "var(--mono)",

                fontSize: 13,

              }}>

                No change log entries found.

              </td>

            </tr>

          ) : rows.map((r, i) => (

            <tr key={r.id ?? i} style={{

              borderBottom: "1px solid var(--border)",

              background: i % 2 === 0 ? "transparent" : "rgba(0,0,0,.018)",

              transition: "background .15s",

            }}>

              {/* ID */}

              <td style={{ padding: "12px 16px" }}>

                <span style={{

                  fontFamily: "var(--mono)",

                  fontSize: 12,

                  color: "var(--muted)",

                }}>

                  #{r.id}

                </span>

              </td>

              {/* Product ID */}

              <td style={{ padding: "12px 16px" }}>

                <span style={{

                  fontFamily: "var(--mono)",

                  fontSize: 12,

                  color: "var(--accent)",

                  fontWeight: 500,

                }}>

                  {r.productId}

                </span>

              </td>

              {/* Product Name */}

              <td style={{ padding: "12px 16px" }}>

                <span style={{

                  fontFamily: "var(--font)",

                  fontSize: 13,

                  fontWeight: 600,

                  color: "var(--text)",

                }}>

                  {r.productName}

                </span>

              </td>

              {/* Price delta */}

              <td style={{ padding: "12px 16px" }}>

                <DeltaCell oldVal={r.oldPrice} newVal={r.newPrice} type="PRICE" />

              </td>

              {/* Stock delta */}

              <td style={{ padding: "12px 16px" }}>

                <DeltaCell oldVal={r.oldStock} newVal={r.newStock} type="STOCK" />

              </td>

              {/* Recorded At */}

              <td style={{ padding: "12px 16px" }}>

                <span style={{

                  fontFamily: "var(--mono)",

                  fontSize: 12,

                  color: "var(--muted)",

                  whiteSpace: "nowrap",

                }}>

                  {formatDateTime(r.recordedAt)}

                </span>

              </td>

            </tr>

          ))}

        </tbody>

      </table>

    </div>

  );

}