import { FC } from "react";
import { useNavigate } from "react-router-dom";

import { Notification } from "../../types/NotificationTypes";
import { S } from "../Global/GlobalStyle";

import { RECURRING_TYPE } from "../../types/Recurring";

type Props = {
 notification: Notification;
 onDelete: (n: Notification) => void;
 onMarkRead: (n: Notification) => void;
 isRead: boolean;
};

export const NotificationCard: FC<Props> = ({
 notification,
 onDelete,
 onMarkRead,
 isRead,
}) => {

 const navigate = useNavigate();

 const isPromotion = notification.type === "PROMOTION";
 const isRecurring = notification.type === "RECURRING_LIST";

 const accentColor = isRecurring
   ? "#7c3aed"
   : isPromotion
   ? "#16a34a"
   : "#15803d";

 const bgColor = isRecurring
   ? "#f5f3ff"
   : isRead
   ? "#f0fdf4"
   : "#dcfce7";

 const handleViewRecurringList = () => {

   // change this based on your route
   navigate(`/lists/${notification.shoppingList.id}/compare`);

 };

 return (
   <div
     style={{
       ...S.card,
       borderLeft: `5px solid ${
         isRead ? "#c4b5fd" : accentColor
       }`,
       background: bgColor,
       display: "flex",
       justifyContent: "space-between",
       alignItems: "flex-start",
       gap: 20,
       flexWrap: "wrap",
       opacity: isRead ? 0.85 : 1,
     }}
   >

     {/* Left: notification info */}
     <div style={{ flex: 1, minWidth: 240 }}>

       {/* Type Label */}
       <p
         style={{
           fontSize: 11,
           fontWeight: 800,
           letterSpacing: "1px",
           color: isRead ? "var(--muted)" : accentColor,
           textTransform: "uppercase",
           marginBottom: 10,
           display: "flex",
           alignItems: "center",
           gap: 6,
         }}
       >
        {notification.message.split(" ")[0]}
         {!isRead && (
           <span
             style={{
               width: 8,
               height: 8,
               borderRadius: "50%",
               background:
                 notification.type === "PROMOTION"
                   ? "#16a34a"
                   : "#15803d",
               display: "inline-block",
             }}
           />
         )}

         {/* {notification.type === "PROMOTION"
           ? "Deals & Promotions"
           : notification.type === "RECURRING_LIST"
           ? "Recurring Shopping List"
           : "Delivery"} */}

         {!isRead && (
           <span
             style={{
               fontSize: 9,
               fontWeight: 800,
               background: accentColor,
               color: "#fff",
               borderRadius: 20,
               padding: "2px 8px",
               marginLeft: 4,
             }}
           >
             NEW
           </span>
         )}
       </p>

       {/* VIEW BUTTON FOR RECURRING LIST */}
       {isRecurring && (
         <button
           onClick={handleViewRecurringList}
           style={{
             marginBottom: 14,
             padding: "8px 14px",
             borderRadius: 10,
             border: "none",
             background: "#7c3aed",
             color: "#fff",
             fontWeight: 700,
             fontSize: 13,
             cursor: "pointer",
           }}
         >
           View {notification.name}
         </button>
       )}

       {/* Message */}
       <div style={{ display: "flex", gap: 24, flexWrap: "wrap" }}>
         <div>
           <p
             style={{
               fontSize: 10,
               fontWeight: 700,
               letterSpacing: "1px",
               color: "var(--muted)",
               textTransform: "uppercase",
               marginBottom: 3,
             }}
           >
             Message
           </p>

           <p
             style={{
               fontFamily: "var(--mono)",
               fontSize: 13,
               color: "var(--text)",
               fontWeight: 500,
             }}
           >
             {notification.message}
           </p>
         </div>
       </div>
     </div>

     {/* Right: actions */}
     <div
       style={{
         display: "flex",
         gap: 8,
         alignItems: "center",
         flexShrink: 0,
       }}
     >
       {!isRead && (
         <button
           style={{
             ...S.ghostBtn,
             border: `1px solid ${accentColor}`,
             color: accentColor,
             fontWeight: 700,
             fontSize: 12,
           }}
           onClick={() => onMarkRead(notification)}
         >
           Mark as Read
         </button>
       )}

       <button
         style={S.dangerBtn}
         onClick={() => onDelete(notification)}
       >
         Delete
       </button>
     </div>
   </div>
 );
};