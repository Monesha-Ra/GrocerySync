import { InventoryItem } from "./ProductTypes";

export interface Store {

  id: number;

  name: string;
  location?: string;
  adminEmailId?: string;

}

export interface Product {

  id: number;

  name: string;

}


export interface AppliedPromotion {

  name: string;

  percentage: number;

}

export interface PurchaseListItem {

  id: number;

  inventoryItem: InventoryItem;

  priceAtPurchase: number;

  appliedPromotion: AppliedPromotion | null;

  quantity: number;

}

export interface DeliverySlot {

  id: number;

  dayOfWeek: number; // 0 = Sunday … 6 = Saturday

  startTime: string; // “HH:mm”

  endTime: string;   // “HH:mm”

}

export interface StoreSlotInfo {

  store: Store;

  deliverySlots: DeliverySlot[];

}

export type ScheduleType = "DELIVERY" | "PICKUP";

export type ScheduleStatus = "SCHEDULED" | "COMPLETED" | "CANCELLED";

export const DAY_NAMES = ["Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"];

export const DAY_SHORT = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];

export interface ScheduleEntry {

  storeId: number;

  purchaseListId: number;

  date: string;      // “YYYY-MM-DD”

  startTime: string; // “HH:mm”

  endTime: string;   // “HH:mm”

  type: ScheduleType;

}

export interface StoreScheduleState {

  type: ScheduleType;

  selectedSlotId: number | null;

  selectedDate: string | null; // “YYYY-MM-DD”

}

export interface DeliverySchedule {
  id: number,
  store: Store,
  purchaseListId:number;
  purchaseListItems:PurchaseListItem[]
  date: string,
  startTime: string,
  endTime: string,
  status: ScheduleStatus,
  type: ScheduleType;
  deliveryAddress:string;
  customerName:string;
}

export interface ScheduleUpdatePayload {
  date: string;
  startTime: string;
  endTime: string;
  type: ScheduleType;

}