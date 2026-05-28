import { FC, useMemo } from "react";
import { DAY_NAMES, DAY_SHORT, PurchaseListItem, StoreScheduleState, StoreSlotInfo } from "../../types/SchedulingTypes";
import { S } from "../Global/GlobalStyle";
import { TypeToggle } from "./TypeToggle";
import { SectionHeader } from "../Global/SectionHeader";
import { SlotCalendar } from "./SlotCalendar";

type Props = {

  storeSlot: StoreSlotInfo;

  items: PurchaseListItem[];

  state: StoreScheduleState;

  onChange: (s: StoreScheduleState) => void;

}
export const StoreScheduleCard: FC<Props> = ({

  storeSlot,

  items,

  state,

  onChange,

}) => {

  const { store, deliverySlots } = storeSlot;

  // unique dayOfWeeks available

  const availableDays: number[] = []
  deliverySlots.forEach((s) => !availableDays.includes(s.dayOfWeek) && availableDays.push(s.dayOfWeek))
  // slots matching the selected date's day

  const slotsForDate = useMemo(() => {

    if (!state.selectedDate) return [];

    const dow = new Date(state.selectedDate + "T00:00:00").getDay();

    return deliverySlots.filter((s) => s.dayOfWeek === dow);

  }, [state.selectedDate, deliverySlots]);

  const formatTime = (t: string) => {

    const [h, m] = t.split(":").map(Number);

    const ampm = h >= 12 ? "PM" : "AM";

    return `${h % 12 || 12}:${String(m).padStart(2, "0")} ${ampm}`;

  };

  const selectedSlot = deliverySlots.find((s) => s.id === state.selectedSlotId) ?? null;

  return (

    <div style={{ ...S.card, marginBottom: 16 }}>

      {/* Store header */}

      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 20 }}>

        <div>

          <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px", color: "var(--accent)", textTransform: "uppercase", marginBottom: 3 }}>Store</p>

          <h3 style={{ fontSize: 17, fontWeight: 800, color: "var(--text)" }}>{store.name}</h3>

          <p style={{ fontSize: 12, color: "var(--muted)", fontFamily: "var(--mono)", marginTop: 2 }}>

            {items.length} item{items.length !== 1 ? "s" : ""} · {items.map(i => i.inventoryItem.product.name).join(", ")}

          </p>

        </div>

        <TypeToggle value={state.type} onChange={(type) => onChange({ ...state, type })} />

      </div>

      <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 20 }}>

        {/* Calendar */}

        <div>

          <SectionHeader label="Select Date" />

          <div style={{ background: "var(--bg)", border: "1px solid var(--border)", borderRadius: "var(--radius)", padding: 16 }}>

            <SlotCalendar

              availableDays={availableDays}

              selectedDate={state.selectedDate}

              onSelect={(date) => onChange({ ...state, selectedDate: date, selectedSlotId: null })}

            />

            {availableDays.length > 0 && (

              <p style={{ marginTop: 10, fontSize: 11, color: "var(--muted)", fontFamily: "var(--mono)" }}>

                Available: {availableDays.map((d) => DAY_SHORT[d]).join(", ")}

              </p>

            )}

          </div>

        </div>

        {/* Slot picker */}

        <div>

          <SectionHeader label={`Available ${state.type === "DELIVERY" ? "Delivery" : "Pickup"} Slots`} />

          {!state.selectedDate ? (

            <div style={{ background: "var(--bg)", border: "1px solid var(--border)", borderRadius: "var(--radius)", padding: "32px 16px", textAlign: "center" }}>

              <p style={{ fontSize: 13, color: "var(--muted)", fontFamily: "var(--mono)" }}>← Select a date first</p>

            </div>

          ) : slotsForDate.length === 0 ? (

            <div style={{ background: "var(--bg)", border: "1px solid var(--border)", borderRadius: "var(--radius)", padding: "32px 16px", textAlign: "center" }}>

              <p style={{ fontSize: 13, color: "var(--muted)" }}>No slots on this day.</p>

            </div>

          ) : (

            <div style={{ display: "flex", flexDirection: "column", gap: 8 }}>

              {slotsForDate.map((slot) => {

                const isSelected = slot.id === state.selectedSlotId;

                return (

                  <button

                    key={slot.id}

                    onClick={() => onChange({ ...state, selectedSlotId: isSelected ? null : slot.id })}

                    style={{

                      display: "flex",

                      justifyContent: "space-between",

                      alignItems: "center",

                      padding: "12px 16px",

                      background: isSelected ? "#e7eeeb" : "var(--bg)",

                      border: `1px solid ${isSelected ? "var(--accent)" : "var(--border)"}`,

                      borderRadius: "var(--radius)",

                      cursor: "pointer",

                      transition: "all .15s",

                      textAlign: "left",

                    }}

                  >

                    <div>

                      <p style={{ fontFamily: "var(--mono)", fontSize: 13, fontWeight: 600, color: isSelected ? "var(--accent)" : "var(--text)" }}>

                        {formatTime(slot.startTime)} – {formatTime(slot.endTime)}

                      </p>

                      <p style={{ fontSize: 11, color: "var(--muted)", marginTop: 2 }}>{DAY_NAMES[slot.dayOfWeek]}</p>

                    </div>

                    <div style={{

                      width: 18, height: 18, borderRadius: "50%",

                      border: `2px solid ${isSelected ? "var(--accent)" : "var(--border)"}`,

                      background: isSelected ? "var(--accent)" : "transparent",

                      display: "flex", alignItems: "center", justifyContent: "center",

                      flexShrink: 0,

                    }}>

                      {isSelected && <div style={{ width: 6, height: 6, borderRadius: "50%", background: "#fff" }} />}

                    </div>

                  </button>

                );

              })}

            </div>

          )}

          {/* Selected summary */}

          {selectedSlot && state.selectedDate && (

            <div style={{ marginTop: 12, padding: "10px 14px", background: "#e7eeeb", border: "1px solid #d1f8ec", borderRadius: "var(--radius)" }}>

              <p style={{ fontSize: 11, fontWeight: 700, color: "var(--accent)", letterSpacing: "0.5px", marginBottom: 4 }}>SELECTED</p>

              <p style={{ fontFamily: "var(--mono)", fontSize: 12, color: "var(--text)" }}>

                {new Date(state.selectedDate + "T00:00:00").toLocaleDateString("en-US", { weekday: "long", month: "short", day: "numeric", year: "numeric" })}

              </p>

              <p style={{ fontFamily: "var(--mono)", fontSize: 12, color: "var(--muted)", marginTop: 2 }}>

                {formatTime(selectedSlot.startTime)} – {formatTime(selectedSlot.endTime)}

              </p>

              <span style={{ ...S.pill, background: state.type === "DELIVERY" ? "#c3d5cf" : "#ede9fe", color: state.type === "DELIVERY" ? "#215a49" : "#6d28d9", marginTop: 6, display: "inline-block" }}>

                {state.type}

              </span>

            </div>

          )}

        </div>

      </div>

    </div>

  );

}