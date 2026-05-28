import { useState } from "react";
import { GlobalStyle, S } from "../../Components/Global/GlobalStyle";
import { IndividualInventoryUpdate } from "../../Components/Inventory/IndividualInventoryUpdate";
import { BulkInventoryUpdate } from "../../Components/Inventory/BulkInventoryUpdate";
import Navbar from "../../Components/Global/AdminNavbar";
import { useNavigate } from "react-router-dom";
import ProductAnalytics from "../../Components/Analytics/ProductAnalytics";
import PromotionAnalytics from "../../Components/Analytics/PromotionAnalytics";


const TABS = ["Product","Promotions"];

export default function AnalyticsPage() {
    const [activeTab, setActiveTab] = useState(1);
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
                        <h1 style={S.title}>Analytics</h1>
                    </div>
                </div>
                {/* Tab Bar */}
                <div style={S.tabBar}>
                    {TABS.map((t, i) => (
                        <button key={t} style={S.tab(activeTab === i)} onClick={() => setActiveTab(i)}>
                            {t}
                        </button>
                    ))}
                </div>
                {/* Tab Content */}
                {activeTab === 0 && (
                    <ProductAnalytics />
                )}
                {activeTab === 1 && (
                    <PromotionAnalytics />
                )}
            </div>
        </>
    );
}

