import { FC, useState } from "react";
import { InventoryItem, Promotion } from "../../types/ProductTypes";
import { CreatePromotionForm } from "../../types/PromotionTypes";
import { GlobalStyle, S } from "../../Components/Global/GlobalStyle";
import { CreatePromotionComponent } from "../../Components/Promotions/CreatePromotion";
import { ApplyPromotionsComponent } from "../../Components/Promotions/ApplyPromotions";
import { ViewPromotions } from "../../Components/Promotions/ViewPromotions";

const TABS = ["Create Promotion", "Apply Promotions", "View Promotions"];

export const PromotionManagementPage: FC = () => {

    const [activeTab, setActiveTab] = useState(0);
    return (

        <>
            <GlobalStyle />
            <div style={S.page}>
                {/* Header */}
                <div style={S.header}>
                    <div>
                        <p style={{ fontSize: 11, fontWeight: 700, letterSpacing: "2px", color: "var(--muted)", marginBottom: 4 }}>ADMIN PANEL</p>
                        <h1 style={S.title}>Promotion Management</h1>
                    </div>
                </div>
                {/* Tab bar */}

                <div style={S.tabBar}>
                    {TABS.map((t, i) => (
                        <button key={t} style={S.tab(activeTab === i)} onClick={() => setActiveTab(i)}>
                            {i === 0 ? "＋ " : "🏷 "}{t}
                        </button>
                    ))}
                </div>

                {/* Tab content */}
                {activeTab === 0 && (
                    <CreatePromotionComponent />
                )}

                {activeTab === 1 && (
                    <ApplyPromotionsComponent />
                )}

                {activeTab === 2 && (
                    <ViewPromotions />
                )}
            </div>
        </>
    );
}
