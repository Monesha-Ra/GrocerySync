// export const formatPrice = (v: string | number) => `$${Number(v).toFixed(2)}`;

export const formatMoney = (val: number) => `₹${val.toFixed(2)}`;

export const formatDate = (v: string) => {
    try {
        return new Date(v).toLocaleString("en-US", {
            month: "short", day: "numeric", year: "numeric",
            // hour: "2-digit", minute: "2-digit",
        });
    } catch {
        return v;
    }
};
export const formatDateTime = (v: string) => {
    try {
        return new Date(v).toLocaleString("en-US", {
            month: "short", day: "numeric", year: "numeric",
            hour: "2-digit", minute: "2-digit",
        });
    } catch {
        return v;
    }
};

export const formatTime = (t: string) => {

    const [h, m] = t.split(":").map(Number);

    return `${h % 12 || 12}:${String(m).padStart(2, "0")} ${h >= 12 ? "PM" : "AM"}`;

}

// function formatDate(d: string) {

//   return new Date(d + "T00:00:00").toLocaleDateString("en-US", {

//     weekday: "short", month: "short", day: "numeric", year: "numeric",

//   });

// }