import { useEffect, useState } from "react";
import { useLocation, useParams } from "react-router-dom";
import { ShoppingListAPI } from "../../api/userShoppingListApi";
import { ActionType, ShoppingListItemLogDTO } from "../../types/SharingListType";
export default function ShoppingListLogsPage() {
const { listId } = useParams();
const location=useLocation();
const {listName}=location.state;
const [logs, setLogs] = useState<ShoppingListItemLogDTO[]>([]);
const [loading, setLoading] =
useState(true);
const [error, setError] =
useState("");
useEffect(() => {
fetchLogs();
}, [listId]);
const fetchLogs = async () => {
try {
  setLoading(true);
  setError("");
  const response =
    await ShoppingListAPI.getShoppingListLogs(
      Number(listId)
    );
  setLogs(response.data??[]);
} catch (err) {
  console.error(err);
  setError(
    "Failed to load logs"
  );
} finally {
  setLoading(false);
}
};
const formatDate = (
date: string
) => {
return new Date(date)
  .toLocaleString();
};
if (loading) {
return (
  <div style={styles.center}>
    Loading logs…
  </div>
);
}
if (error) {
return (
  <div style={styles.error}>
    {error}
  </div>
);
}
// Define an interface for the log configuration structure
interface LogConfig {
  message: string;
  icon: string;
  style: string;
}
const logMap :Record< ActionType,LogConfig>= {
 
    [ActionType.ADD]: {
      message: "Added an item",
      icon: "bi bi-plus-circle-fill",
      style: "text-success"
    },
    [ActionType.ADD_NOTE]: {
      message: "Added a note",
      icon: "bi bi-sticky-fill",
      style: "text-info"
    },
    [ActionType.DELETE]: {
      message: "Deleted an item",
      icon: "bi bi-trash-fill",
      style: "text-danger"
    },
    [ActionType.EDIT_NOTE]: {
      message: "Edited a note",
      icon: "bi bi-pencil-square",
      style: "text-warning"
    },
    [ActionType.UPDATE]: {
      message: "Updated item quantity",
      icon: "bi bi-arrow-repeat",
      style: "text-primary"
    },
    [ActionType.DELETE_NOTE]: {
      message: "Deleted a note in the list",
      icon: "bi bi-file-earmark-x-fill",
      style: "text-secondary"
    }
  };
  const getLogDetails = (action:ActionType):LogConfig=>{
  return (logMap[action]);
 }
  

return (
<div style={styles.page}>
  <div style={styles.container}>
    <h1 style={styles.title} >
      {listName.toUpperCase()}    Shopping List Logs 
    </h1>
    {logs.length === 0 && (
      <div style={styles.empty}>
        No logs found
      </div>
    )}
    {logs.map((log) => (
      <div
        key={log.id}
        style={styles.card}
      >
        <div style={styles.topRow}>
          <div style={styles.action}  className={`${getLogDetails(log.action).icon} ${getLogDetails(log.action).style}`}>
        {"  "+getLogDetails(log.action).message}
          </div>
          <div style={styles.date}>
            {formatDate(
              log.createdAt
            )}
          </div>
        </div>
        <div style={styles.product}>
          Product :
          {" "}
          {
            log.
            shoppingListItem
            ?.product?.name
          }
        </div>
        {/* <div style={styles.quantity}>
          Quantity :
          {" "}
          {
            log
            .shoppingListItem
            ?.quantity
          }
        </div> */}

        <div style={styles.user} className="display-flex bi bi-person-fill">
         Action By :
          {" "}
          {
            log.user?.name
          }
          <div className="d-flex align-items-center gap-2" style={{marginTop:'-25px'}}>
    {log.recurring_list_log ? (
     
        <span
            className="badge bg-warning text-dark"
            style={{
                fontSize: "12px",
                padding: "6px 10px",
                borderRadius: "20px",
                marginLeft:'90%'
            }}
        >
            Recurring
        </span>
      
    ) : (
     <span
            className="badge bg-primary"
            style={{
                fontSize: "12px",
                padding: "6px 10px",
                borderRadius: "20px",
               marginLeft:'90%'
            }}
        >
            Shopping List
        </span>
        
    )}
</div>
        </div>
      </div>
    ))}
  </div>
</div>
);
}
const styles: any = {
page: {
minHeight: "100vh",
background: "#f8fafc",
padding: "24px"
},
container: {
maxWidth: "900px",
margin: "0 auto"
},
title: {
fontSize: "28px",
fontWeight: 700,
marginBottom: "24px",
color: "#2e7d32"
},
card: {
background: "white",
borderRadius: "12px",
padding: "20px",
marginBottom: "16px",
boxShadow:
"0 0 10px rgba(34,197,94,0.25)",
border:'3px solid #2cab43',
transition:"all 0.3s ease"
},
topRow: {
display: "flex",
justifyContent:
"space-between",
marginBottom: "12px"
},
action: {
fontWeight: 700,
color: "#2563eb"
},
date: {
color: "#64748b",
fontSize: "14px"
},
product: {
marginBottom: "8px",
color: "#0f172a"
},
quantity: {
marginBottom: "8px",
color: "#334155"
},
user: {
color: "#475569"
},
empty: {
background: "white",
padding: "24px",
borderRadius: "12px",
textAlign: "center",
color: "#64748b"
},
center: {
minHeight: "100vh",
display: "flex",
justifyContent: "center",
alignItems: "center"
},
error: {
minHeight: "100vh",
display: "flex",
justifyContent: "center",
alignItems: "center",
color: "red",
fontWeight: 600
}
,
badge:{
padding:'5px',
marginBottom:'0px'
}
};