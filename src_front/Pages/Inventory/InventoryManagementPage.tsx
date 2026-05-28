import { useState } from "react";
import { GlobalStyle, S } from "../../Components/Global/GlobalStyle";
import { IndividualInventoryUpdate } from "../../Components/Inventory/IndividualInventoryUpdate";
import { BulkInventoryUpdate } from "../../Components/Inventory/BulkInventoryUpdate";
import Navbar from "../../Components/Global/AdminNavbar";
import { useNavigate } from "react-router-dom";



export default function InventoryManagementPage() {

    const TABS = ["Bulk Update", "Individual Update"];

    const [activeTab, setActiveTab] = useState(0);

    const nav = useNavigate();

    const handleRedirectToChangeLog = () => {
    
            // TODO: implement navigation
    
            nav("/inventory/log")
    
        };


    return (

        <>

            <GlobalStyle />
            <div style={S.page}>

                {/* Header */}

                <div style={S.header}>

                    <div>

                        <p style={{ fontSize: 11, fontWeight: 700, letterSpacing: "2px", color: "var(--muted)", marginBottom: 4 }}>

                            ADMIN PANEL

                        </p>

                        <h1 style={S.title}>Inventory Management</h1>

                    </div>

                    <button

                        style={S.redirectBtn}

                        onMouseEnter={e => { e.currentTarget.style.borderColor = "var(--accent)"; e.currentTarget.style.color = "var(--accent)"; }}

                        onMouseLeave={e => { e.currentTarget.style.borderColor = "var(--border)"; e.currentTarget.style.color = "var(--muted)"; }}

                        onClick={handleRedirectToChangeLog}

                    >

                        <span>📋</span> View Change Log

                    </button>

                </div>

                {/* Tab Bar */}

                <div style={S.tabBar}>

                    {TABS.map((t, i) => (

                        <button key={t} style={S.tab(activeTab === i)} onClick={() => setActiveTab(i)}>

                            {i === 0 ? "⬆ " : "✏ "}{t}

                        </button>

                    ))}

                </div>

                {/* Tab Content */}

                {activeTab === 0 && (

                    <BulkInventoryUpdate />

                )}

                {activeTab === 1 && (

                    <IndividualInventoryUpdate />

                )}

            </div>

        </>

    );

}

