import { useEffect, useState } from "react";
import { InventoryChangeLogTable } from "../../Components/Inventory/InventoryLogTable";
import { InventoryChangeLog } from "../../types/InventoryTypes";
import { GlobalStyle, S } from "../../Components/Global/GlobalStyle";
import { InventoryAPI } from "../../api/inventoryApi";



export default function InventoryChangeLogPage() {

    const [rows, setRows] = useState<InventoryChangeLog[]>([]);

    useEffect(() => {
        InventoryAPI.getChangelog().then((data)=>{
            if(data.success){
                setRows(data.data!)
            }else{
                alert(data.error)
            }
        })
        return () => {
    
        }
    }, [])

    return (

        <>

            <GlobalStyle />

            <div style={{

                maxWidth: 1100,

                margin: "0 auto",

                padding: "40px 24px 80px",

            }}>

                {/* Header */}

                <div style={{ marginBottom: 36 }}>

                    <p style={{

                        fontSize: 11, fontWeight: 700, letterSpacing: "2px",

                        color: "var(--accent)", marginBottom: 4,

                    }}>

                        ADMIN PANEL

                    </p>

                    <h1 style={{

                        fontSize: 28,

                        fontWeight: 800,

                        letterSpacing: "-0.5px",

                        background: "linear-gradient(135deg, #111827 0%, #2563eb 100%)",

                        WebkitBackgroundClip: "text",

                        WebkitTextFillColor: "transparent",

                    }}>

                        Inventory Change Log

                    </h1>

                </div>

                {/* Stats bar */}

                <div style={{

                    display: "flex",

                    gap: 12,

                    marginBottom: 20,

                    flexWrap: "wrap",

                }}>

                    {[

                        { label: "Total Entries", value: rows.length },

                        {
                            label: "Price Changes",

                            value: rows.filter(r => r.oldPrice !== r.newPrice).length
                        },

                        {
                            label: "Stock Changes",

                            value: rows.filter(r => r.oldStock !== r.newStock).length
                        },

                    ].map((s) => (

                        <div key={s.label} style={S.statCard}>

                            <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px", color: "var(--muted)", textTransform: "uppercase", marginBottom: 4 }}>

                                {s.label}

                            </p>

                            <p style={{ fontSize: 22, fontWeight: 800, color: "var(--text)", fontFamily: "var(--mono)" }}>

                                {s.value}

                            </p>

                        </div>

                    ))}

                </div>

                {/* Table card */}

                <div style={{

                    background: "var(--surface)",

                    border: "1px solid var(--border)",

                    borderRadius: "var(--radius)",

                    boxShadow: "0 1px 6px rgba(0,0,0,.06)",

                    overflow: "hidden",

                }}>

                    <div style={{

                        padding: "16px 20px",

                        borderBottom: "1px solid var(--border)",

                        display: "flex",

                        justifyContent: "space-between",

                        alignItems: "center",

                    }}>

                        <p style={{

                            fontSize: 11, fontWeight: 700, letterSpacing: "1px",

                            textTransform: "uppercase", color: "var(--muted)",

                        }}>

                            Change Records

                        </p>

                        <span style={{

                            fontSize: 10, fontFamily: "var(--mono)", color: "var(--muted)",

                            background: "var(--bg)", padding: "3px 10px",

                            border: "1px solid var(--border)", borderRadius: 20,

                        }}>

                            {rows.length} entries

                        </span>

                    </div>

                    <InventoryChangeLogTable rows={rows} />

                </div>

            </div>

        </>

    );

}

