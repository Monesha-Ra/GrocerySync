import { useState, useEffect } from "react";
import { DeliverySchedule, ScheduleStatus, ScheduleUpdatePayload } from "../../types/SchedulingTypes";
import { FilterBar } from "../../Components/Global/FilterBar";
import { GlobalStyle, S } from "../../Components/Global/GlobalStyle";
import { UpdateModal } from "../../Components/Scheduling/UpdateModal";
import { ConfirmCancelModal } from "../../Components/Scheduling/ConfirmCancelModal";
import { ScheduleCard } from "../../Components/Scheduling/ScheduleCard";
import { ScheduleAPI } from "../../api/scheduleApi";

const ALL_STATUSES = ["SCHEDULED", "COMPLETED", "CANCELLED"]

export default function ViewSchedulesPage() {

    const [schedules, setSchedules] = useState<DeliverySchedule[]>([]);
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [filter, setFilter] = useState<string | "ALL">("ALL");


    const [editTarget, setEditTarget] = useState<DeliverySchedule | null>(null);
    const [cancelTarget, setCancelTarget] = useState<DeliverySchedule | null>(null);
    const [isSaving, setIsSaving] = useState(false);
    const [isCancelling, setIsCancelling] = useState(false);


    const fetchSchedules = async () => {
        setError(null);
        setIsLoading(true)
        const res = await ScheduleAPI.getMySchedules();
        if (res.success) {
            setSchedules(res.data!);
        } else {
            setError(res.error!)
        }
        setIsLoading(false)
    };

    useEffect(() => { fetchSchedules(); }, []);


    const handleUpdate = async (id: number, payload: ScheduleUpdatePayload) => {

        setIsSaving(true);

        const res = await ScheduleAPI.updateSchedule(id, payload)
        if (res.success) {
            setSchedules((prev) =>
                prev.map((s) => s.id === id ? { ...s, ...payload } : s)
            );
            setEditTarget(null)
        } else {
            setError(res.error!)
        }
        setIsSaving(false)

    };

    // ── Cancel handler ────────────────────────────────────────────────────────────

    const handleCancel = async (id: number) => {

        setIsCancelling(true);

        const res = await ScheduleAPI.deleteSchedule(id);
        if (res.success) {
            setSchedules((prev) =>
                prev.map((s) => s.id === id ? { ...s, status: "CANCELLED" } : s)
            );
            setCancelTarget(null);
        } else {
            setError(res.error!)
        }
        setIsCancelling(false)

    };

    // ── Derived data ──────────────────────────────────────────────────────────────

    const counts = ALL_STATUSES.reduce((acc, s) => {

        acc[s] = schedules.filter((sc) => sc.status === s).length;

        return acc;

    }, {} as Record<string, number>);

    const visible = filter === "ALL"

        ? schedules

        : schedules.filter((s) => s.status === filter);

    // ── Loading / error states ────────────────────────────────────────────────────

    if (isLoading) {

        return (

            <>

                <GlobalStyle />

                <div style={{ ...S.page, textAlign: "center", paddingTop: 100 }}>

                    <p style={{ color: "var(--muted)", fontFamily: "var(--mono)", fontSize: 14 }}>Loading schedules…</p>

                </div>

            </>

        );

    }

    return (

        <>

            <GlobalStyle />

            {/* Modals */}

            {editTarget && (

                <UpdateModal

                    schedule={editTarget}

                    onClose={() => setEditTarget(null)}

                    onSave={handleUpdate}

                    isSaving={isSaving}

                />

            )}

            {cancelTarget && (

                <ConfirmCancelModal

                    schedule={cancelTarget}
                    onClose={() => setCancelTarget(null)}

                    onConfirm={handleCancel}

                    isLoading={isCancelling}

                />

            )}

            <div style={S.page}>

                {/* Header */}

                <div style={{ marginBottom: 32 }}>

                    <p style={{ fontSize: 11, fontWeight: 700, letterSpacing: "2px", color: "var(--muted)", marginBottom: 4 }}>ORDERS</p>

                    <h1 style={S.title}>

                        My Schedules

                    </h1>

                </div>

                {/* Error banner */}

                {error && (

                    <div style={{ background: "#fee2e2", border: "1px solid #fca5a5", borderRadius: "var(--radius)", padding: "12px 16px", marginBottom: 20, display: "flex", justifyContent: "space-between", alignItems: "center" }}>

                        <p style={{ fontSize: 13, color: "var(--danger)" }}>{error}</p>

                        <button style={{ ...S.ghostBtn, fontSize: 12, padding: "6px 14px" }} onClick={() => { setError(null); fetchSchedules(); }}>Retry</button>

                    </div>

                )}

                {/* Filter bar */}

                <FilterBar items={ALL_STATUSES} active={filter} counts={counts} onChange={setFilter} />

                {/* Schedule list */}

                {visible.length === 0 ? (

                    <div style={{ ...S.card, textAlign: "center", padding: "56px 24px" }}>

                        <p style={{ fontSize: 14, color: "var(--muted)", fontFamily: "var(--mono)" }}>

                            {filter === "ALL" ? "No schedules found." : `No ${filter.toLowerCase()} schedules.`}

                        </p>

                    </div>

                ) : (

                    visible.map((schedule) => (

                        <ScheduleCard

                            key={schedule.id}

                            schedule={schedule}

                            onEdit={setEditTarget}

                            onCancel={setCancelTarget}

                        />

                    ))

                )}

            </div>

        </>

    );

}

