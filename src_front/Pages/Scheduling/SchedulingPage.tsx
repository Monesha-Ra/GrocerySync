import { useState, useEffect, useMemo } from "react";
import { PurchaseListItem, ScheduleEntry, StoreScheduleState, StoreSlotInfo } from "../../types/SchedulingTypes";
import { GlobalStyle, S } from "../../Components/Global/GlobalStyle";
import { SectionHeader } from "../../Components/Global/SectionHeader";
import { PurchaseListTable } from "../../Components/Scheduling/PurchaseListTable";
import { StoreScheduleCard } from "../../Components/Scheduling/SlotScheduleCard";
import { useNavigate, useParams } from "react-router-dom";
import { buildSchedulePayload, groupItemsByStore } from "../../utils/scheduling";
import { ScheduleAPI } from "../../api/scheduleApi";




export default function SchedulingPage() {

    

    const { purchaseListId } = useParams<{ purchaseListId: string }>()

    const [purchaseListItems, setPurchaseListItems] = useState<PurchaseListItem[]>([]);
    const [storeSlots, setStoreSlots] = useState<StoreSlotInfo[]>([]);
    const [isLoadingItems, setIsLoadingItems] = useState<boolean>(false);
    const [isLoadingSlots, setIsLoadingSlots] = useState<boolean>(false);
    const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
    const [error, setError] = useState<string | null>(null);

    const [schedulePayload , setSchedulePayload] = useState<ScheduleEntry[]>([]);

    const [scheduleStates, setScheduleStates] = useState<Record<string, StoreScheduleState>>({});

    const nav = useNavigate();



    const fetchPurchaseListItems = async () => {
        setIsLoadingItems(true);
        setError(null)
        const res = await ScheduleAPI.getPurchaseListItems(Number(purchaseListId));
        if (res.success) {
            setPurchaseListItems(res.data!)
        } else {
            setError(res.error!)
        }
        setIsLoadingItems(false);
    }

    const fetchStoreSlots = async () => {
        // TODO getByPurchaseListId
        setIsLoadingSlots(true)
        setError(null)
        const res = await ScheduleAPI.getSlots(Number(purchaseListId));
        if (res.success) {
            setStoreSlots(res.data!)
        } else {
            setError(res.error!)
        }
        setIsLoadingSlots(false)
    }

    useEffect(() => {
        fetchPurchaseListItems()
    }, [purchaseListId])

    useEffect(() => {
        if (purchaseListItems.length > 0)
            fetchStoreSlots()
    }, [purchaseListItems])

    useEffect(() => {

        const init: Record<string, StoreScheduleState> = {};

        storeSlots.forEach(({ store }) => {

            if (!scheduleStates[store.id]) {

                init[store.id] = { type: "DELIVERY", selectedSlotId: null, selectedDate: null };

            }

        });

        if (Object.keys(init).length) setScheduleStates((prev) => ({ ...prev, ...init }));

    }, [storeSlots]);

    const itemsByStore = groupItemsByStore(purchaseListItems);

    // Per-store schedule state


    // Initialise state when storeSlots load



    const updateStore = (storeId: number, s: StoreScheduleState) =>

        setScheduleStates((prev) => ({ ...prev, [storeId]: s }));

    // Build the payload

    // const schedulePayload: ScheduleEntry[] = buildSchedulePayload(storeSlots, scheduleStates, Number(purchaseListId));
    useEffect(() => {
        setSchedulePayload(buildSchedulePayload(storeSlots, scheduleStates, Number(purchaseListId)))
        
    }, [storeSlots,scheduleStates,purchaseListId])

    const allScheduled = storeSlots.length > 0 && schedulePayload.length === storeSlots.length;

    const handleConfirm = async(payload: ScheduleEntry[]) => {
        setError("")
        setIsSubmitting(true);
        
        const res = await ScheduleAPI.scheduleDelivery(payload);
        if(res.success){
            nav("/schedules")
        }else{
            setError(res.error!)
        }
        setIsSubmitting(false)
        
    }

    if (isLoadingItems || isLoadingSlots) {

        return (

            <>

                <GlobalStyle />

                <div style={{ ...S.page, textAlign: "center", paddingTop: 100 }}>

                    <p style={{ color: "var(--muted)", fontFamily: "var(--mono)", fontSize: 14 }}>Loading purchase details…</p>

                </div>

            </>

        );

    }

    return (

        <>

            <GlobalStyle />

            <div style={S.page}>

                {/* Page header */}

                <div style={{ marginBottom: 32 }}>

                    <p style={{ fontSize: 11, fontWeight: 700, letterSpacing: "2px", color: "var(--muted)", marginBottom: 4 }}>CHECKOUT</p>

                    <h1 style={S.title}>

                        Schedule {storeSlots.length > 1 ? "Deliveries & Pickups" : "Delivery / Pickup"}

                    </h1>

                    <p style={{ marginTop: 6, fontSize: 13, color: "var(--muted)", fontFamily: "var(--mono)" }}>Order #{purchaseListId}</p>

                </div>

                {/* Purchase list */}

                <div style={S.card}>

                    <SectionHeader label="Your Order" />

                    <PurchaseListTable items={purchaseListItems} />

                </div>

                {/* Store schedule cards */}

                <div style={{ marginBottom: 8 }}>

                    <p style={{ ...S.sectionTitle, marginBottom: 16 }}>

                        Schedule by Store

                        <span style={{ marginLeft: 10, fontSize: 10, background: "var(--border)", padding: "2px 8px", borderRadius: 20, color: "var(--muted)" }}>

                            {schedulePayload.length}/{storeSlots.length} scheduled

                        </span>

                    </p>

                    {storeSlots.map((ss) => (

                        <StoreScheduleCard

                            key={ss.store.id}

                            storeSlot={ss}

                            items={itemsByStore.get(ss.store.id) ?? []}

                            state={scheduleStates[ss.store.id] ?? { type: "DELIVERY", selectedSlotId: null, selectedDate: null }}

                            onChange={(s) => updateStore(ss.store.id, s)}

                        />

                    ))}

                </div>

                {/* Confirm bar */}

                <div style={{ position: "sticky", bottom: 24, display: "flex", justifyContent: "flex-end" }}>

                    <div style={{

                        display: "flex",

                        alignItems: "center",

                        gap: 16,

                        background: "var(--surface)",

                        border: "1px solid var(--border)",

                        borderRadius: "var(--radius)",

                        padding: "14px 20px",

                        boxShadow: "0 4px 20px rgba(0,0,0,.10)",

                    }}>

                        {!allScheduled && (

                            <p style={{ fontSize: 12, color: "var(--muted)", fontFamily: "var(--mono)" }}>

                                {storeSlots.length - schedulePayload.length} store{storeSlots.length - schedulePayload.length !== 1 ? "s" : ""} still need a slot

                            </p>

                        )}

                        <button

                            style={{ ...S.primaryBtn, opacity: (!allScheduled || isSubmitting) ? 0.5 : 1, background: allScheduled ? "linear-gradient(135deg, var(--accent) 0%, var(--accent2) 100%)" : "var(--accent)" }}

                            disabled={!allScheduled || isSubmitting}

                            onClick={() => handleConfirm(schedulePayload)}

                        >

                            {isSubmitting ? "Confirming…" : "Confirm Schedule"}

                        </button>
                        <span className="text-danger">{error}</span>

                    </div>

                </div>

            </div>

        </>

    );

}