import { ChangeEvent, FC, useEffect, useState } from "react";
import { DeliverySchedule, DeliverySlot, ScheduleType, ScheduleUpdatePayload, StoreSlotInfo } from "../../types/SchedulingTypes";
import { S } from "../Global/GlobalStyle";
import { TypeToggle } from "./TypeToggle";
import { ScheduleAPI } from "../../api/scheduleApi";
import { formatTime } from "../../utils/format";

type Props = {

    schedule: DeliverySchedule;

    onClose: () => void;

    onSave: (id: number, payload: ScheduleUpdatePayload) => Promise<void>;

    isSaving: boolean;

}

export const UpdateModal: FC<Props> = ({ schedule, onClose, onSave, isSaving }) => {

    const [type, setType] = useState<ScheduleType>(schedule.type);
    const [date, setDate] = useState(schedule.date);
    const [startTime, setStartTime] = useState(schedule.startTime);
    const [endTime, setEndTime] = useState(schedule.endTime);

    const [storeSlots, setStoreSlots] = useState<StoreSlotInfo | null>(null);
    const [availableSlots, setAvailableSlots] = useState<DeliverySlot[]>([]);


    useEffect(() => {

        ScheduleAPI.getSlots(schedule.purchaseListId).then((r) => {
            setStoreSlots(r.data!.filter(s => s.store.id === schedule.store.id)[0])

        })
        return () => {

        }
    }, [])

    useEffect(() => {
        if (storeSlots) {
            let dayOfWeek = new Date(date).getDay()
            dayOfWeek = dayOfWeek === 0 ? 7 : dayOfWeek;

            setAvailableSlots(storeSlots!.deliverySlots.filter(sc => sc.dayOfWeek === dayOfWeek))
        }
    }, [date, storeSlots])

    const dirty = type !== schedule.type ||

        new Date(date).toDateString() !== new Date(schedule.date).toDateString() ||

        startTime !== schedule.startTime ||

        endTime !== schedule.endTime

    const isValid = availableSlots.length !== 0 && startTime !== "" && endTime !== "";




    const handleSave = () => onSave(schedule.id, { date, startTime, endTime, type });

    const handleDateChange = (e: ChangeEvent<HTMLInputElement>) => {
        e.preventDefault()
        setDate(e.target.value)
        setStartTime("")
        setEndTime("")
    }

    return (

        <div className="modal-backdrop " style={{
            position: "fixed",
            inset: 0,
            background: "rgba(0,0,0,0.4)",
            backdropFilter: "blur(4px)",
            zIndex: 100,
            display: "flex",
            justifyContent: "center",
            alignItems: "center",
        }} onClick={(e) => e.target === e.currentTarget && onClose()}>
            <div style={{
                background: "var(--surface)",
                border: "1px solid var(--border)",
                borderRadius: "var(--radius)",
                boxShadow: "0 8px 40px rgba(0,0,0,.14)",
                width: "100%",
                maxWidth: 480,
                padding: 28,
            }}>

                {/* Modal header */}

                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", marginBottom: 24 }}>
                    <div>
                        <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px", color: "var(--accent)", textTransform: "uppercase", marginBottom: 3 }}>Edit Schedule</p>
                        <h2 style={{ fontSize: 18, fontWeight: 800, color: "var(--text)" }}>{schedule.store.name}</h2>
                        <p style={{ fontSize: 12, color: "var(--muted)", fontFamily: "var(--mono)", marginTop: 2 }}>{schedule.store.location}</p>
                    </div>
                    <button onClick={onClose} style={{ background: "none", border: "none", fontSize: 20, cursor: "pointer", color: "var(--muted)", lineHeight: 1 }}>×</button>
                </div>

                {/* Type toggle */}

                <div style={{ marginBottom: 20 }}>
                    <label style={S.label}>Type</label>
                    <TypeToggle value={type} onChange={setType} />
                </div>

                {/* Date */}

                <div style={{ marginBottom: 16 }}>
                    <label style={S.label}>Date</label>
                    <input
                        type="date"
                        value={date}
                        min={new Date().toISOString().split("T")[0]}
                        onChange={handleDateChange}
                        style={S.input}
                    />
                </div>

                <div style={{ marginBottom: 16 }} >
                    <label style={S.label} >Selected Slot</label>
                    <div style={S.input} >{formatTime(schedule.startTime)} - {formatTime(schedule.endTime)}</div>

                </div>

                {/* Time range */}
                {availableSlots.length > 0 &&
                    <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 12, marginBottom: 28 }}>
                        <label style={S.label} >Time slots</label> <div></div>
                        {
                            availableSlots.map((slot) => (
                                <div
                                    // className="border-success border-2"
                                    key={slot.id}
                                    style={{ ...S.input, ...S.tab(startTime === slot.startTime) }}
                                    onClick={() => { setStartTime(slot.startTime); setEndTime(slot.endTime) }}
                                >
                                    {formatTime(slot.startTime)} - {formatTime(slot.endTime)}
                                </div>
                            ))
                        }
                    </div>}

                {/* Actions */}

                <div style={{ display: "flex", gap: 10, justifyContent: "flex-end" }}>
                    <button style={S.ghostBtn} onClick={onClose}>Cancel</button>
                    <button
                        style={{ ...S.primaryBtn, opacity: (!dirty || isSaving || availableSlots.length === 0 || !isValid) ? 0.5 : 1 }}
                        disabled={!dirty || isSaving || availableSlots.length === 0 || !isValid}
                        onClick={handleSave}
                    >
                        {isSaving ? "Saving…" : "Save Changes"}
                    </button>
                </div>
            </div>
        </div>
    );

}