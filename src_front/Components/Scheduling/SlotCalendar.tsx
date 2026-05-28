import { FC, useMemo, useState } from "react";
import { DAY_SHORT } from "../../types/SchedulingTypes";



type Props = {

  availableDays: number[];          // unique dayOfWeek numbers

  selectedDate: string | null;

  onSelect: (date: string) => void;

}

export const SlotCalendar: FC<Props> = ({

  availableDays,

  selectedDate,

  onSelect,

}) => {

  const today = new Date();

  today.setHours(0, 0, 0, 0);

  const [viewYear, setViewYear] = useState(today.getFullYear());

  const [viewMonth, setViewMonth] = useState(today.getMonth());

  // All days in the current grid

  const gridDays = useMemo(() => {

    const first = new Date(viewYear, viewMonth, 1);

    const startOffset = first.getDay(); // weekday of the 1st

    const daysInMonth = new Date(viewYear, viewMonth + 1, 0).getDate();

    const cells: (Date | null)[] = [];

    for (let i = 0; i < startOffset; i++) cells.push(null);

    for (let d = 1; d <= daysInMonth; d++) cells.push(new Date(viewYear, viewMonth, d));

    // pad to complete last row

    while (cells.length % 7 !== 0) cells.push(null);

    return cells;

  }, [viewYear, viewMonth]);

  const toYMD = (d: Date) =>

    `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;

  const prevMonth = () => {

    if (viewMonth === 0) { setViewYear(y => y - 1); setViewMonth(11); }

    else setViewMonth(m => m - 1);

  };

  const nextMonth = () => {

    if (viewMonth === 11) { setViewYear(y => y + 1); setViewMonth(0); }

    else setViewMonth(m => m + 1);

  };

  const monthLabel = new Date(viewYear, viewMonth, 1).toLocaleString("en-US", { month: "long", year: "numeric" });

  return (

    <div style={{ userSelect: "none" }}>

      {/* Nav */}

      <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: 12 }}>

        <button onClick={prevMonth} style={{ background: "none", border: "1px solid var(--border)", borderRadius: 6, padding: "4px 10px", cursor: "pointer", fontFamily: "var(--font)", fontSize: 14, color: "var(--muted)" }}>‹</button>

        <span style={{ fontSize: 13, fontWeight: 700, color: "var(--text)" }}>{monthLabel}</span>

        <button onClick={nextMonth} style={{ background: "none", border: "1px solid var(--border)", borderRadius: 6, padding: "4px 10px", cursor: "pointer", fontFamily: "var(--font)", fontSize: 14, color: "var(--muted)" }}>›</button>

      </div>

      {/* Day-of-week headers */}

      <div style={{ display: "grid", gridTemplateColumns: "repeat(7, 1fr)", gap: 3, marginBottom: 4 }}>

        {DAY_SHORT.map((d) => (

          <div key={d} style={{ textAlign: "center", fontSize: 10, fontWeight: 700, color: "var(--muted)", letterSpacing: "0.5px", padding: "4px 0" }}>{d}</div>

        ))}

      </div>

      {/* Date grid */}

      <div style={{ display: "grid", gridTemplateColumns: "repeat(7, 1fr)", gap: 3 }}>

        {gridDays.map((date, idx) => {

          if (!date) return <div key={idx} />;

          const isPast = date < today;

          const isAvailable = availableDays.includes(date.getDay()) && !isPast;

          const ymd = toYMD(date);

          const isSelected = ymd === selectedDate;

          const isToday = ymd === toYMD(today);

          return (

            <button

              key={idx}

              disabled={!isAvailable}

              onClick={() => isAvailable && onSelect(ymd)}

              style={{

                padding: "6px 2px",

                borderRadius: 7,

                border: isToday ? "1px solid var(--accent)" : "1px solid transparent",

                background: isSelected

                  ? "var(--accent)"

                  : isAvailable

                    ? "var(--bg)"

                    : "transparent",

                color: isSelected

                  ? "#fff"

                  : isAvailable

                    ? "var(--text)"

                    : "var(--border)",

                fontFamily: "var(--mono)",

                fontSize: 12,

                fontWeight: isSelected ? 700 : 400,

                cursor: isAvailable ? "pointer" : "default",

                transition: "all .15s",

                textAlign: "center",

              }}

            >

              {date.getDate()}

            </button>

          );

        })}

      </div>

    </div>

  );

}