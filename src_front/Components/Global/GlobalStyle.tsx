import { ScheduleStatus } from "../../types/SchedulingTypes";

export const GlobalStyle = () => (

    <style>{`

    @import url('https://fonts.googleapis.com/css2?family=Syne:wght@400;600;700;800&family=DM+Mono:wght@400;500&display=swap');

    *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

    :root {

      --bg:        #f4f6fb;

      --surface:   #ffffff;

      --border:    #dde2ee;

      --accent:    #16a34a;

      --accent2:   #0d4731;

      --success:   #16a34a;

      --warning:   #d97706;

      --danger:    #dc2626;

      --text:      #111827;

      --muted:     #6b7280;

      --radius:    10px;

      --font:      'Syne', sans-serif;

      --mono:      'DM Mono', monospace;

    }

    body {

      background: var(--bg);

      color: var(--text);

      font-family: var(--font);

      min-height: 100vh;

    }

    /* scrollbar */

    ::-webkit-scrollbar { width: 6px; height: 6px; }

    ::-webkit-scrollbar-track { background: var(--bg); }

    ::-webkit-scrollbar-thumb { background: var(--border); border-radius: 3px; }

  `}</style>

);

export const S = {

    page: {

        maxWidth: 1100,

        margin: "0 auto",

        padding: "40px 24px 80px",

    },

    header: {

        display: "flex",

        justifyContent: "space-between",

        alignItems: "flex-end",

        marginBottom: 36,

    },

    title: {

        fontSize: 28,

        fontWeight: 800,

        letterSpacing: "-0.5px",

        background: "linear-gradient(135deg, #111827 0%, var(--accent) 100%)",

        WebkitBackgroundClip: "text",

        WebkitTextFillColor: "transparent",

    },

    redirectBtn: {

        display: "flex",

        alignItems: "center",

        gap: 8,

        padding: "9px 18px",

        background: "transparent",

        border: "1px solid var(--border)",

        borderRadius: "var(--radius)",

        color: "var(--muted)",

        fontFamily: "var(--font)",

        fontSize: 13,

        fontWeight: 600,

        cursor: "pointer",

        transition: "all .2s",

    },

    tabBar: {

        display: "flex",

        gap: 4,

        background: "var(--surface)",

        border: "1px solid var(--border)",

        borderRadius: "var(--radius)",

        padding: 4,

        marginBottom: 28,

        width: "fit-content",

        boxShadow: "0 1px 4px rgba(0,0,0,.07)",

    },

    tab: (active: boolean) => ({

        padding: "9px 22px",

        border: "none",

        borderRadius: 7,

        fontFamily: "var(--font)",

        fontSize: 13,

        fontWeight: 700,

        cursor: "pointer",

        transition: "all .2s",

        background: active ? "var(--accent)" : "transparent",

        color: active ? "#fff" : "var(--muted)",

        letterSpacing: "0.2px",

    }),

    card: {

        background: "var(--surface)",

        border: "1px solid var(--border)",

        borderRadius: "var(--radius)",

        padding: 24,

        marginBottom: 20,

        boxShadow: "0 1px 6px rgba(0,0,0,.06)",

    },

    label: {

        display: "block",

        fontSize: 11,

        fontWeight: 700,

        letterSpacing: "1px",

        color: "var(--muted)",

        textTransform: "uppercase",

        marginBottom: 8,

    },

    input: {

        width: "100%",

        background: "var(--bg)",

        border: "1px solid var(--border)",

        borderRadius: "var(--radius)",

        padding: "10px 14px",

        color: "var(--text)",

        fontFamily: "var(--mono)",

        fontSize: 14,

        outline: "none",

        transition: "border-color .2s",

    },

    primaryBtn: {

        padding: "10px 22px",

        background: "var(--accent)",

        border: "none",

        borderRadius: "var(--radius)",

        color: "#fff",

        fontFamily: "var(--font)",

        fontSize: 14,

        fontWeight: 700,

        cursor: "pointer",

        transition: "opacity .2s",

        whiteSpace: "nowrap",

    },

    secondaryBtn: {

        padding: "10px 22px",

        background: "transparent",

        border: "1px solid var(--accent)",

        borderRadius: "var(--radius)",

        color: "var(--accent)",

        fontFamily: "var(--font)",

        fontSize: 14,

        fontWeight: 700,

        cursor: "pointer",

        transition: "all .2s",

        whiteSpace: "nowrap",

    },

    row: {

        display: "flex",

        gap: 12,

        alignItems: "flex-end",

    },

    sectionTitle: {

        fontSize: 13,

        fontWeight: 700,

        letterSpacing: "0.5px",

        color: "var(--muted)",

        textTransform: "uppercase",

        marginBottom: 14,

    },

    infoBox: {

        background: "var(--bg)",

        border: "1px solid var(--border)",

        borderRadius: "var(--radius)",

        padding: "12px 16px",

        fontFamily: "var(--mono)",

        fontSize: 13,

    },

    infoRow: {

        display: "flex",

        justifyContent: "space-between",

        padding: "6px 0",

        borderBottom: "1px solid var(--border)",

    },

    statCard: {
        background: "var(--surface)",
        border: "1px solid var(--border)",
        borderRadius: "var(--radius)",
        padding: "12px 20px",
        boxShadow: "0 1px 4px rgba(0,0,0,.06)",
        minWidth: 130,
    },

    pill: { display: "inline-block", padding: "2px 10px", borderRadius: 20, fontSize: 11, fontWeight: 700, fontFamily: "var(--mono)", letterSpacing: "0.5px" },

    ghostBtn: { padding: "9px 18px", background: "transparent", border: "1px solid var(--border)", borderRadius: "var(--radius)", color: "var(--muted)", fontFamily: "var(--font)", fontSize: 13, fontWeight: 600, cursor: "pointer", whiteSpace: "nowrap" as const, transition: "all .2s" },

    dangerBtn: { padding: "9px 18px", background: "transparent", border: "1px solid #fca5a5", borderRadius: "var(--radius)", color: "var(--danger)", fontFamily: "var(--font)", fontSize: 13, fontWeight: 600, cursor: "pointer", whiteSpace: "nowrap" as const, transition: "all .2s" },

    successBtn: { padding: "9px 18px", background: "#dcfce7", border: "1px solid #86efac", borderRadius: "var(--radius)", color: "var(--success)", fontFamily: "var(--font)", fontSize: 13, fontWeight: 600, cursor: "pointer", whiteSpace: "nowrap" as const, transition: "all .2s" },

    grid2: { display: "grid", gridTemplateColumns: "1fr 1fr", gap: 16 },

    grid3: { display: "grid", gridTemplateColumns: "1fr 1fr 1fr", gap: 16 },

    select: { width: "100%", background: "var(--bg)", border: "solid 1px var(--border)", borderRadius: "var(--borderRadius)", padding: "10px 14px", color: "var(--text)", fontFamily: "var(--mono)", fontSize: 13, outline: "none", cursor: "pointer", appearance: "none" as const }

};

export const STATUS_STYLES: Record<ScheduleStatus, { bg: string; color: string }> = {
    SCHEDULED: { bg: "#dcfce7", color: "#15803d" },
    CANCELLED: { bg: "#fee2e2", color: "#b91c1c" },
    COMPLETED: { bg: "#f3f4f6", color: "#4b5563" },

};