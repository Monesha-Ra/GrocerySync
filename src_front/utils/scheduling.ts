import { PurchaseListItem, StoreScheduleState, StoreSlotInfo } from "../types/SchedulingTypes";

export const groupItemsByStore = (purchaseListItems: PurchaseListItem[]) => {
    const map = new Map<number, PurchaseListItem[]>();

    purchaseListItems.forEach((item) => {

        const sid = item.inventoryItem.store.id;

        if (!map.has(sid)) map.set(sid, []);

        map.get(sid)!.push(item);

    });

    return map;
}

export const buildSchedulePayload = (storeSlots: StoreSlotInfo[], scheduleStates: Record<number, StoreScheduleState>, purchaseListId: number) => {
    return storeSlots.flatMap(({store,deliverySlots})=>{
        const st = scheduleStates[store.id];

        if(!st || !st.selectedDate || !st.selectedSlotId) return []

        const slot = deliverySlots.find((s) => s.id === st.selectedSlotId);
        if(!slot) return []

        return [{
            storeId:store.id,
            purchaseListId,
            date:st.selectedDate,
            startTime:slot.startTime,
            endTime:slot.endTime,
            type:st.type
        }]
    })
}