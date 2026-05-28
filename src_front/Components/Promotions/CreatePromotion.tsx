import { ChangeEvent, useEffect, useState } from "react";
import { CreatePromotionForm, PromotionType } from "../../types/PromotionTypes";
import { S } from "../Global/GlobalStyle";
import { TypeBadge } from "../Scheduling/TypeBadge";
import { ToggleSwitch } from "./ToggleSwitch";
import { PromotionAPI } from "../../api/promotionApi";
import { FilterBar } from "../Global/FilterBar";

const EMPTY_FORM: CreatePromotionForm = {
    name: "",
    type: "",
    percentage: "",
    description: "",
    isSeasonal: false,
    startDate: "",
    endDate: "",
};

const PROMOTION_TYPES = ["FLAT_DISCOUNT", "BUY_1_GET_1", "BUY_2_GET_OFF", "BUY_3_GET_OFF"]

const TEMPLATES: Record<PromotionType | "DEFAULT", CreatePromotionForm> = {
    DEFAULT: EMPTY_FORM,
    BUY_1_GET_1: {
        name: "Buy One Get One Free", type: "BUY_1_GET_1", percentage: "", description: "Buy one item and get the next one absolutely free", isSeasonal: false, startDate: "", endDate: "",
    },
    BUY_2_GET_OFF: {
        name: "Buy Two Get Discount", type: "BUY_2_GET_OFF", percentage: "10", description: "Buy two pieces of an item and get a discount of 10%", isSeasonal: false, startDate: "", endDate: "",
    },
    BUY_3_GET_OFF: {
        name: "Buy Three Get Discount", type: "BUY_3_GET_OFF", percentage: "10", description: "Buy three pieces of an item and get a discount of 10%", isSeasonal: false, startDate: "", endDate: "",
    },
    FLAT_DISCOUNT: {
        name: "Flat Discount", type: "FLAT_DISCOUNT", percentage: "10", description: "Get a flat discount of 10%", isSeasonal: false, startDate: "", endDate: "",
    },
}

export const CreatePromotionComponent = () => {
    const [form, setForm] = useState<CreatePromotionForm>(EMPTY_FORM);
    const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
    const [result, setResult] = useState<Record<string, string>>({});

    const [active, setActive] = useState<PromotionType | "DEFAULT">("DEFAULT");

    useEffect(() => {
        setForm(TEMPLATES[active])
    }, [active])

    const handleChange = (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) =>
        setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));

    const isValid =
        form.name.trim() !== "" &&
        form.type !== "" &&
        (
            form.type === "BUY_1_GET_1" || (form.percentage !== "" && Number(form.percentage) > 0)
        ) &&
        form.startDate !== "" &&
        form.endDate !== "" &&
        new Date(form.startDate) > new Date(Date.now()) &&
        new Date(form.endDate) > new Date(form.startDate);

    const handleSubmit = async () => {
        if (!isValid || isSubmitting) return;
        setIsSubmitting(true)
        const res = await PromotionAPI.createPromotion(form)
        if (res.success) {
            setResult({ "success": "Promotion created successfully" })
            handleReset()
            setActive("DEFAULT")
        } else {
            setResult({ "danger": res.error! })
        }
        setIsSubmitting(false)

    };

    const handleReset = () => setForm(EMPTY_FORM);

    return (
        <div>
            <div style={S.card}>
                <p style={S.sectionTitle}>Promotion Details</p>

                <FilterBar defaultLabel="DEFAULT" items={PROMOTION_TYPES} active={active} onChange={(v) => setActive(v as PromotionType)} />

                {/* Name + Type */}

                <div style={{ ...S.grid2, marginBottom: 16 }}>
                    <div>
                        <label style={S.label}>Promotion Name</label>
                        <input
                            style={S.input}
                            placeholder="e.g. Summer Sale"
                            value={form.name}
                            name="name"
                            onChange={handleChange}
                        />
                    </div>

                    <div>
                        <label style={S.label}>Type</label>
                        {/* <input
                            style={S.input}
                            placeholder="e.g., FLAT_DISCOUNT"
                            value={form.type}
                            name="type"
                            onChange={handleChange}
                        /> */}
                        <select name="type" value={form.type} style={S.input} onChange={handleChange} id="">
                            <option value="" disabled>Select promotion type</option>
                            {
                                PROMOTION_TYPES.map((type) => (
                                    <option value={type}>{type}</option>
                                ))
                            }
                        </select>

                    </div>

                </div>

                {/* Percentage + isSeasonal */}

                <div style={{ ...S.grid2, marginBottom: 16 }}>
                    <div>
                        <label style={S.label}>Discount Percentage (%)</label>
                        <input
                            style={S.input}
                            type="number"
                            min={0}
                            max={100}
                            step={0.01}
                            disabled={form.type === "BUY_1_GET_1"}
                            placeholder="e.g. 15"
                            name="percentage"
                            value={form.percentage}
                            onChange={handleChange}
                        />

                    </div>

                    <div style={{ display: "flex", alignItems: "flex-end", paddingBottom: 10 }}>
                        <ToggleSwitch
                            checked={form.isSeasonal}
                            onChange={(v: boolean) => setForm((prev) => ({ ...prev, isSeasonal: v }))}
                            label="Seasonal Promotion"
                        />
                    </div>

                </div>

                {/* Description */}

                <div style={{ marginBottom: 16 }}>
                    <label style={S.label}>Description</label>
                    <textarea
                        style={{ ...S.input, resize: "vertical", minHeight: 80, fontFamily: "var(--font)", fontSize: 13, lineHeight: 1.6 }}
                        placeholder="Brief description of this promotion…"
                        value={form.description}
                        name="description"
                        onChange={handleChange}
                    />

                </div>

                {/* Date range */}

                <div style={{ ...S.grid2, marginBottom: 24 }}>
                    <div>
                        <label style={S.label}>Start Date & Time</label>
                        <input
                            style={S.input}
                            type="datetime-local"
                            value={form.startDate}
                            name="startDate"
                            onChange={handleChange}
                        />
                    </div>

                    <div>
                        <label style={S.label}>End Date & Time</label>
                        <input
                            style={{ ...S.input, borderColor: form.endDate && form.startDate && new Date(form.endDate) <= new Date(form.startDate) ? "var(--danger)" : "var(--border)" }}
                            type="datetime-local"
                            value={form.endDate}
                            min={form.startDate || undefined}
                            name="endDate"
                            onChange={handleChange}
                        />

                        {form.endDate && form.startDate && new Date(form.endDate) <= new Date(form.startDate) && (
                            <p style={{ fontSize: 11, color: "var(--danger)", marginTop: 5, fontFamily: "var(--mono)" }}>End must be after start</p>
                        )}
                    </div>

                </div>

                {/* Actions */}
                <div style={{ display: "flex", justifyContent: "flex-end", gap: 10 }}>
                    <button style={S.ghostBtn} onClick={handleReset}>Reset</button>
                    <button
                        style={{ ...S.primaryBtn, opacity: (!isValid || isSubmitting) ? 0.5 : 1 }}
                        disabled={!isValid || isSubmitting}
                        onClick={handleSubmit}
                    >
                        {isSubmitting ? "Creating…" : "Create Promotion"}
                    </button>
                </div>

                <div className={`text-center text-${Object.keys(result)[0]}`} style={{ fontWeight: "bold", fontSize: 16 }}>
                    {Object.values(result)[0]}
                </div>
            </div>
        </div>

    );

}

