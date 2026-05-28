import { useState, useEffect } from "react";
import { Notification } from "../../types/NotificationTypes";
import { NotificationAPI } from "../../api/notificationApi";
import { NotificationCard } from "../../Components/Notifications/NotificationCard";
import { ConfirmDeleteModal } from "../../Components/Notifications/ConfirmDeleteModal";
import { ALL_TYPES, FilterBar } from "../../Components/Notifications/NotificationFilterBar";
import { GlobalStyle, S } from "../../Components/Global/GlobalStyle";

export default function NotificationPage(){
    const [notifications, setNotifications] = useState<Notification[]>([]);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [error, setError] = useState<string | null>(null);
    const [filter, setFilter] = useState<Notification["type"] | "ALL">("ALL");
    const [statusFilter, setStatusFilter] = useState<"ALL" | "UNREAD" | "READ">("ALL");
    // const [readIds, setReadIds] = useState<number[]>([]);

    // const handleMarkRead = (notification: Notification) => {
    //   setNotifications(prev =>
    //     prev.map(n => n.id === notification.id ? {...n, isRead: true} : n)
    //   ); 
    // };
    const handleMarkRead = async (notification: Notification) => {
      const res = await NotificationAPI.markAsRead(notification.id);
      if (res.success) {
          setNotifications((prev) => prev.map((n) => n.id === notification.id 
          ? {...n, isRead:true} : n)
        );
      } else {
          console.error(res.error);
      }
  };
    const statusCounts = {
      ALL: notifications.length,
      UNREAD: notifications.filter(n => !n.isRead).length,
      READ: notifications.filter(n => n.isRead).length,
    };
    
    const fetchNotifications = async () => {
        setError(null)
        setIsLoading(true);

        const res = await NotificationAPI.getNotifications();
        if (res.success) {
            console.log("After map:", res.data);
            setNotifications(res.data!)
        } else {
            setError(res.error!)
        }
        setIsLoading(false);
    }

    useEffect(() => {
        fetchNotifications()
    }, [])

    //delete notofication
    const [deleteTarget, setDeleteTarget] = useState<Notification | null>(null);
    const [isDeleting, setIsDeleting] = useState(false);

    const handleDelete = async (id: number) => {
        setIsDeleting(true);
        const res = await NotificationAPI.deleteNotifications(id);
        if (res.success) {
            setNotifications((prev) => prev.filter((n) => n.id !== id));
            setDeleteTarget(null);
        } else {
            setError(res.error!);
        }    
        setIsDeleting(false);
    };

    

    // Counts per type
    const counts = ALL_TYPES.reduce((acc,t) => {
        acc[t] = notifications.filter((n) => n.type === t).length;
        return acc;
    }, {} as Record<string, number>);

    //Filtered list
    const visible = notifications
      .filter((n) => filter === "ALL" || n.type === filter)
      .filter((n) => {
        if(statusFilter === "ALL") return true;
        return statusFilter === "READ" ? n.isRead: !n.isRead;
      })

    if (isLoading) {
        return (
            <>
                <GlobalStyle />
                <div style={{ ...S.page, textAlign: "center", paddingTop: 100 }}>
                    <p style={{ color: "var(--muted)", fontFamily: "var(--mono)", fontSize: 14 }}>Loading notifications…</p>
                </div>
            </>
        );
    }

    return (
        <>
            <GlobalStyle />

            {deleteTarget && (
            <ConfirmDeleteModal
                notification={deleteTarget}
                onClose={() => setDeleteTarget(null)}    
                onConfirm={handleDelete}
                isLoading={isDeleting}
            />
            )}

            <div style={{ ...S.page, paddingTop: 24 }}>
        
            {/* Header */}
            <div style={{ marginBottom: 32 }}>
              <p style={{ fontSize: 11, fontWeight: 700, letterSpacing: "2px",
                  color: "var(--accent)", marginBottom: 4 }}>
                INBOX
              </p>
              <h1 style={{ fontSize: 28, fontWeight: 800, letterSpacing: "-0.5px",
                  background: "linear-gradient(135deg, #111827 0%, #2563eb 100%)",
                  WebkitBackgroundClip: "text", WebkitTextFillColor: "transparent" }}>
                My Notifications
              </h1>
            </div>
        
            {/* Error banner */}
            {error && (
              <div style={{ background: "#fee2e2", border: "1px solid #fca5a5",
                  borderRadius: "var(--radius)", padding: "12px 16px",
                  marginBottom: 20, display: "flex",
                  justifyContent: "space-between", alignItems: "center" }}>
                <p style={{ fontSize: 13, color: "var(--danger)" }}>{error}</p>
                <button style={{ ...S.ghostBtn, fontSize: 12, padding: "6px 14px" }}
                  onClick={() => { setError(null); fetchNotifications(); }}>
                  Retry
                </button>
              </div>
            )}
        
            {/* Filter bar */}
            <FilterBar 
              active={filter} 
              counts={counts} 
              onChange={setFilter}
              statusFilter= {statusFilter}
              onStatusChange={setStatusFilter}
              statusCounts={statusCounts}
            />     
            
               
                                                                    
            {/* Notification list */}
            {visible.length === 0 ? (
              <div style={{ ...S.card, textAlign: "center", padding: "56px 24px" }}>
                <p style={{ fontSize: 14, color: "var(--muted)", fontFamily: "var(--mono)" }}>
                  {filter === "ALL"
                    ? "No notifications found."
                    : `No ${filter === "PROMOTION"
                        ? "deals & promotions"
                        : "DELIVERY"} notifications.`}
                </p>
              </div>
            ) : (
              visible.map((notification) => (
                <>
                <NotificationCard
                  key={notification.id}
                  notification={notification}
                  onDelete={setDeleteTarget}
                  onMarkRead={handleMarkRead}
                  isRead = {notification.isRead}
                /></>
                
             
                
              ))
            )}
        
        </div>
    </>
    );
}