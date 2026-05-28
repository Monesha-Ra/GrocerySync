import { FC, useEffect, useState } from "react"
import { GlobalStyle, S } from "../../Components/Global/GlobalStyle";
import { DeliverySchedule, PurchaseListItem } from "../../types/SchedulingTypes";
import { ConfirmCancelModal } from "../../Components/Scheduling/ConfirmCancelModal";
import { ScheduleAPI } from "../../api/scheduleApi";
import { FilterBar } from "../../Components/Global/FilterBar";
import { AdminScheduleCard } from "../../Components/Scheduling/AdminScheduleCard";
import ViewScheduleItems from "../../Components/Scheduling/ViewScheduleItems";


const ALL_STATUSES = ["SCHEDULED", "COMPLETED", "CANCELLED"]

type Props = {}

const ManageSchedulesPage: FC<Props> = () => {
    const [cancelTarget, setCancelTarget] = useState<DeliverySchedule | null>(null);
    const [isCancelling, setIsCancelling] = useState(false);
    const [schedules, setSchedules] = useState<DeliverySchedule[]>([]);
    const [filter, setFilter] = useState<string | "ALL">("ALL");
    const [isLoading, setIsLoading] = useState<boolean>(false);

    const [selectedScheduleItems, setSelectedScheduleItems] = useState<PurchaseListItem[]>([]);

    const fetchSchedules = async () => {
        setIsLoading(true)
        const res = await ScheduleAPI.getMySchedules();
        if (res.success) {
            setSchedules(res.data!);
        } else {
            // alertS
        }
        setIsLoading(false)
    };

    useEffect(() => { fetchSchedules(); }, []);

    const handleComplete = async(scheduleId: number) => {
        const res = await ScheduleAPI.completeSchedule(scheduleId);
        if(res.success){
            setSchedules((prev)=>prev.map((s)=>s.id === scheduleId ? {...s,status:"COMPLETED"} : s))
        }else{
            // alert
        }
    }



    const handleCancel = async (id: number) => {
        setIsCancelling(true);
        const res = await ScheduleAPI.deleteSchedule(id);
        if (res.success) {
            setSchedules((prev) =>
                prev.map((s) => s.id === id ? { ...s, status: "CANCELLED" } : s)
            );
            setCancelTarget(null);
        } else {
            // setError(res.error!)
        }
        setIsCancelling(false)

    };

    const counts = ALL_STATUSES.reduce((acc, s) => {
        acc[s] = schedules.filter((sc) => sc.status === s).length;
        return acc;
    }, {} as Record<string, number>);

    const visible = filter === "ALL"
        ? schedules
        : schedules.filter((s) => s.status === filter);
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
            {cancelTarget && (

                <ConfirmCancelModal
                    schedule={cancelTarget}
                    onClose={() => setCancelTarget(null)}
                    onConfirm={handleCancel}
                    isLoading={isCancelling}
                />
            )}

            {selectedScheduleItems.length > 0 && (
                <ViewScheduleItems onClose={()=>setSelectedScheduleItems([])} items={selectedScheduleItems} />
            )}

            <div style={S.page}>
                {/* Header */}
                <div style={{ marginBottom: 32 }}>
                    <p style={{ fontSize: 11, fontWeight: 700, letterSpacing: "2px", color: "var(--muted)", marginBottom: 4 }}>ORDERS</p>
                    <h1 style={S.title}>
                        My Schedules
                    </h1>
                </div>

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
                        <AdminScheduleCard
                            key={schedule.id}
                            schedule={schedule}
                            setSelectedScheduleItems={setSelectedScheduleItems}
                            onComplete={handleComplete}
                            onCancel={setCancelTarget}
                        />
                    ))
                )}
            </div>
        </>
    );
}

export default ManageSchedulesPage