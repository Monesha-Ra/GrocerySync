import { useEffect, useState } from "react";
import { Promotion } from "../../types/ProductTypes";
import { S } from "../Global/GlobalStyle";
import { PromotionCard } from "./PromotionCard";
import { PromotionAPI } from "../../api/promotionApi";
import { FilterBar } from "../Global/FilterBar";
import { UpdatePromotionForm } from "../../types/PromotionTypes";

const STATUSES = ["ONGOING", "UPCOMING", "EXPIRED"]

export const ViewPromotions = () => {
    const [promotions, setPromotions] = useState<Promotion[]>([]);
    const [active, setActive] = useState<string>("ALL");
    const [isUpdating, setIsUpdating] = useState<boolean>(false);

    useEffect(() => {
        const fetchData = async () => {
            const res = await PromotionAPI.getAllPromotions({})
            if (res.success) {
                setPromotions(res.data!)
            } else {
                alert(res.error)
            }
        }
        fetchData()
    }, [])

    const filterFunction = (p: Promotion, s: string) => {
        const now = new Date()
        const start = new Date(p.startDate);
        const end = new Date(p.endDate);

        if (s === "ALL") return true;
        if (s === "ONGOING") return now >= start && now <= end;
        if (s === "UPCOMING") return start > now;
        if (s === "EXPIRED") return now > end;
        return false
    }

    const counts = STATUSES.reduce((acc, s) => {

        acc[s] = promotions.filter((p) => filterFunction(p, s)).length;
        console.log(acc[s]);


        return acc;

    }, {} as Record<string, number>);

    const visible = active === "ALL"

        ? promotions

        : promotions.filter((p) => filterFunction(p, active));

    const handleUpdate = async (promotionId: number, form: UpdatePromotionForm) => {
        setIsUpdating(true)
        const res = await PromotionAPI.updatePromotion(promotionId, form);
        if (res.success) {
            setPromotions((prev) => prev.map((p) => p.id === promotionId ? res.data! : p))
        } else {
            alert(res.error)
        }
        setIsUpdating(false)

    }

    const handleDelete = async(promotionId: number) => {
        const res = await PromotionAPI.deletePromotion(promotionId);
        if(res.success){
            setPromotions((prev) => prev.filter((p) => p.id !== promotionId))
        }else{
            alert(res.error)
        }
    }

    if (promotions.length === 0) {
        return (
            <div style={{ ...S.card, textAlign: "center", padding: "56px 24px" }}>
                <p style={{ fontSize: 14, color: "var(--muted)", fontFamily: "var(--mono)" }}>No promotions found. Create one in the first tab.</p>
            </div>
        );
    }
    return (

        <div style={S.card}>
            <FilterBar counts={counts} active={active} items={STATUSES} onChange={setActive} />
            {/* All Promotions */}
            <span style={{ fontSize: 10, fontFamily: "var(--mono)", color: "var(--muted)", background: "var(--surface)", padding: "3px 10px", border: "1px solid var(--border)", borderRadius: 20 }}>{promotions.length} total
                {visible.map((promo) => (
                    <PromotionCard key={promo.id} promotion={promo} handleDelete={handleDelete} handleUpdate={handleUpdate} isUpdating={isUpdating} />
                ))}
            </span>
        </div>
    );
}

