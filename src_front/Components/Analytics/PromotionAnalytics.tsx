import { ChangeEvent, FC, useEffect, useState } from "react"
import { S } from "../Global/GlobalStyle"
import { Promotion } from "../../types/ProductTypes";
import { PromotionAPI } from "../../api/promotionApi";
import { PromotionAnalyticsReport } from "../../types/PromotionTypes";
import { Bar, BarChart, Cell, Legend, Line, LineChart, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { TypeBadge } from "../Scheduling/TypeBadge";
import { formatMoney } from "../../utils/format";

type Props = {}
const COLORS = ["#0088FE", "#00C49F", "#FFbb28", "#ff8042"]
// const analytics = {
//     "dailyPromotionUsage": [
//         {
//             "date": "2026-04-27",
//             "Friday sale": 0,
//             "Buy Two Get Discount": 0
//         },
//         {
//             "date": "2026-04-28",
//             "Friday sale": 0,
//             "Buy Two Get Discount": 0
//         },
//         {
//             "date": "2026-04-29",
//             "Friday sale": 0,
//             "Buy Two Get Discount": 0
//         },
//         {
//             "date": "2026-04-30",
//             "Friday sale": 0,
//             "Buy Two Get Discount": 0
//         },
//         {
//             "date": "2026-05-01",
//             "Friday sale": 1,
//             "Buy Two Get Discount": 1
//         },
//         {
//             "date": "2026-05-02",
//             "Friday sale": 0,
//             "Buy Two Get Discount": 0
//         },
//         {
//             "date": "2026-05-03",
//             "Friday sale": 0,
//             "Buy Two Get Discount": 1
//         },
//         {
//             "date": "2026-05-04",
//             "Friday sale": 0,
//             "Buy Two Get Discount": 0
//         },
//         {
//             "date": "2026-05-05",
//             "Friday sale": 0,
//             "Buy Two Get Discount": 1
//         },
//         {
//             "date": "2026-05-06",
//             "Friday sale": 2,
//             "Buy Two Get Discount": 1
//         },
//         {
//             "date": "2026-05-07",
//             "Friday sale": 0,
//             "Buy Two Get Discount": 0
//         }
//     ],
//     "perItemUsage": [
//         {
//             "totalQuantity": 15,
//             "totalSales": 620,
//             "promotionId": 9000,
//             "promotion": "Friday sale",
//             "products": [
//                 {
//                     "product": "Tomato",
//                     "quantity": 12,
//                     "sales": 530
//                 },
//                 {
//                     "product": "Potato",
//                     "quantity": 0,
//                     "sales": 0
//                 },
//                 {
//                     "product": "Bread",
//                     "quantity": 3,
//                     "sales": 90
//                 },
//                 {
//                     "product": "Wheat Flour 5kg",
//                     "quantity": 0,
//                     "sales": 0
//                 }
//             ]
//         },
//         {
//             "totalQuantity": 9,
//             "totalSales": 1770,
//             "promotionId": 9002,
//             "promotion": "Buy Two Get Discount",
//             "products": [
//                 {
//                     "product": "Onion",
//                     "quantity": 6,
//                     "sales": 270
//                 },
//                 {
//                     "product": "Rice 5kg",
//                     "quantity": 3,
//                     "sales": 1500
//                 }
//             ]
//         }
//     ],
//     "promotionNames": [
//         "Friday sale",
//         "Buy Two Get Discount"
//     ]
// }

const GRAPH_TABS = ["Pie Chart", "Bar Graph"]

const PromotionAnalytics: FC<Props> = () => {
    const [promotions, setPromotions] = useState<Promotion[]>([]);
    const [activeGraph, setActiveGraph] = useState<number>(0);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [startDate, setStartDate] = useState<string>("");
    const [endDate, setEndDate] = useState<string>("");

    const [lineGraphData, setLineGraphData] = useState<{ date: string, [key: string]: string | number }[]>([]);

    const [selectedIds, setSelectedIds] = useState<{ id: number, name: string }[]>([]);
    const [analytics, setAnalytics] = useState<PromotionAnalyticsReport>();

    const getIds = (data: { id: number, name: string }[]) => {
        return data.map((d) => d.id)
    }

    const getPromotionById = (id: number) => {
        return promotions.find((promo) => promo.id === id);
    }

    const getPromotionStatus = (start: string, end: string) => {
        const startDate = new Date(start);
        const endDate = new Date(end);
        const today = new Date(Date.now());
        if (endDate < today) return "EXPIRED"
        if (startDate > today) return "UPCOMING"
        return "ONGOING"

    }

    const handleSelection = (id: number, name: string) => {
        setSelectedIds(
            (prev) =>
                !getIds(prev).includes(id)
                    ? [...prev, { id, name }]
                    : prev.filter((p) => p.id !== id)
        );
    }

    const handleSelectAll = (e: ChangeEvent<HTMLInputElement>) => {
        if (e.target.checked) {
            setSelectedIds(promotions.map((promo) => ({ id: promo.id, name: promo.name })))
        } else {
            setSelectedIds([])
        }
    }

    const handleFetchData = async () => {
        setIsLoading(true)
        const res = await PromotionAPI.getAnalytics({ ids: getIds(selectedIds) })
        if (res.success) {
            const data = res.data;
            const ongoing = data?.perItemUsage.filter((promo) => getPromotionStatus(getPromotionById(promo.promotionId)?.startDate!, getPromotionById(promo.promotionId)?.endDate!) === "ONGOING")
            const expired = data?.perItemUsage.filter((promo) => getPromotionStatus(getPromotionById(promo.promotionId)?.startDate!, getPromotionById(promo.promotionId)?.endDate!) === "EXPIRED")
            const upcoming = data?.perItemUsage.filter((promo) => getPromotionStatus(getPromotionById(promo.promotionId)?.startDate!, getPromotionById(promo.promotionId)?.endDate!) === "UPCOMING")
            const analytics: PromotionAnalyticsReport = {
                dailyPromotionUsage: data?.dailyPromotionUsage!,
                perItemUsage: [...ongoing!, ...upcoming!, ...expired!],
                promotionNames: data?.promotionNames!
            }
            setAnalytics(analytics);
            setLineGraphData(res.data?.dailyPromotionUsage ?? [])
        } else {
            alert(res.error)
        }
        setIsLoading(false)

    }

    useEffect(() => {
        if (startDate === "" || endDate === "") return;
        const start = new Date(startDate);
        const end = new Date(endDate);
        setLineGraphData((prev) => (
            analytics?.dailyPromotionUsage.filter((val) => {
                const date = new Date(val.date);
                return date >= start && date <= end;
            }) ?? []
        ))
        return () => {

        }
    }, [startDate, endDate])

    useEffect(() => {
        const fetchData = async () => {
            const res = await PromotionAPI.getAllPromotions({})
            if (res.success) {
                setPromotions(res.data!)
            } else {
                alert(res.error)
            }
        }
        fetchData()
        return () => {

        }
    }, [])

    return (
        <>
            <div style={{ display: "flex", flexDirection: "column" }} >
                <div style={S.card} >
                    <div style={S.label} >Promotions</div>
                    <div className="d-flex align-items-center gap-1 mb-2">
                        <input id="selectall" type="checkbox" onChange={handleSelectAll} />
                        <label style={S.label} className="mt-2" htmlFor="selectall" >Select all</label>
                    </div>
                    <div className="d-flex gap-2 flex-wrap" >
                        {promotions.map((promo) => (
                            <div
                                key={promo.id}
                                onClick={() => handleSelection(promo.id, promo.name)}
                                style={{ ...S.infoBox, cursor: "pointer" }}
                                className={`mb-3 ${getIds(selectedIds).includes(promo.id) && 'border-success border-2'}`}
                            >
                                {promo.name} - {promo.type}
                            </div>
                        ))}

                    </div>
                    <button disabled={isLoading || selectedIds.length === 0} onClick={handleFetchData} style={S.secondaryBtn}>{isLoading ? "Loading..." : "Get Data"}</button>
                    <button className="ms-2" onClick={() => { setAnalytics(undefined); setLineGraphData([]);setSelectedIds([]) }} style={S.ghostBtn}>Reset</button>
                </div>
                {analytics &&
                    <div className="d-flex flex-column">

                        {analytics.perItemUsage.map((promotion) => {
                            const promo: Promotion = getPromotionById(promotion.promotionId) as Promotion;
                            const status: string = getPromotionStatus(promo.startDate, promo.endDate)
                            return (
                                <div style={S.card} >
                                    <div className="d-flex gap-2 justify-items-center">
                                        <div style={S.label} >{promotion.promotion}</div>
                                        <TypeBadge type={promotion.promotionType} />
                                        <TypeBadge type={status} />

                                    </div>

                                    <div className="d-flex gap-2 mt-2">
                                        <div style={S.statCard}>
                                            <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px", color: "var(--muted)", textTransform: "uppercase", marginBottom: 4 }}>
                                                Total Sales
                                            </p>
                                            <p style={{ fontSize: 22, fontWeight: 800, color: "var(--text)", fontFamily: "var(--mono)" }}>
                                                {formatMoney(promotion.totalSales)}
                                            </p>
                                        </div>
                                        <div style={S.statCard}>
                                            <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px", color: "var(--muted)", textTransform: "uppercase", marginBottom: 4 }}>
                                                Total Quantity
                                            </p>
                                            <p style={{ fontSize: 22, fontWeight: 800, color: "var(--text)", fontFamily: "var(--mono)" }}>
                                                {promotion.totalQuantity}
                                            </p>
                                        </div>
                                    </div>

                                    {promotion.products.length > 0 ? 
                                        <div className="w-100 d-flex gap-2 mt-2">
                                        <ResponsiveContainer width={300} height={300} >
                                            <div className="d-flex flex-column mt-2">
                                                <div style={S.tabBar} >
                                                    {
                                                        GRAPH_TABS.map((tab, i) => (
                                                            <button key={tab} style={S.tab(activeGraph === i)} onClick={() => setActiveGraph(i)}>
                                                                {tab}
                                                            </button>
                                                        ))
                                                    }
                                                </div>
                                                <div className="d-flex gap-2">
                                                    <div className="d-flex flex-column">
                                                        {activeGraph === 0 &&
                                                            <PieChart width={100} height={100} style={{ backgroundColor: "#f9f9f7", borderRadius: 10 }} >
                                                                <Pie
                                                                    data={promotion.products}
                                                                    dataKey={"quantity"}
                                                                    nameKey={"product"}
                                                                    outerRadius={100}
                                                                    label
                                                                >
                                                                    {
                                                                        promotion.products.map((p, index) => (
                                                                            <Cell key={index} fill={COLORS[index % COLORS.length]} >{p.product}</Cell>
                                                                        ))
                                                                    }
                                                                </Pie>
                                                                <Tooltip />
                                                                <Legend />
                                                            </PieChart>}
                                                        {activeGraph === 1 &&
                                                            <BarChart
                                                                width={100}
                                                                height={100}
                                                                data={promotion.products}
                                                                style={{ padding: 10, backgroundColor: "#f9f9f7", borderRadius: 10 }}
                                                            >
                                                                <XAxis dataKey={"product"} />
                                                                <YAxis />
                                                                <Tooltip />
                                                                <Bar dataKey={"quantity"}>
                                                                    {promotion.products.map((_, ind) => (
                                                                        <Cell key={ind} fill={COLORS[ind % COLORS.length]} />
                                                                    ))}
                                                                </Bar>
                                                            </BarChart>}
                                                        <div style={S.label} className="text-center mt-2" >Sale volume</div>
                                                    </div>
                                                    <div className="d-flex flex-column">
                                                        {activeGraph === 0 &&
                                                            <PieChart width={100} height={100} style={{ backgroundColor: "#f9f9f7", borderRadius: 10 }} >
                                                                <Pie
                                                                    data={promotion.products}
                                                                    dataKey={"sales"}
                                                                    nameKey={"product"}
                                                                    outerRadius={100}
                                                                    label
                                                                >
                                                                    {
                                                                        promotion.products.map((p, index) => (
                                                                            <Cell key={index} fill={COLORS[index % COLORS.length]} >{p.product}</Cell>
                                                                        ))
                                                                    }
                                                                </Pie>
                                                                <Tooltip />
                                                                <Legend />
                                                            </PieChart>}
                                                        {activeGraph === 1 &&
                                                            <BarChart
                                                                width={100}
                                                                height={100}
                                                                data={promotion.products}
                                                                style={{ padding: 10, backgroundColor: "#f9f9f7", borderRadius: 10 }}
                                                            >
                                                                <XAxis dataKey={"product"} />
                                                                <YAxis />
                                                                <Tooltip />
                                                                <Bar dataKey={"quantity"}>
                                                                    {promotion.products.map((_, ind) => (
                                                                        <Cell key={ind} fill={COLORS[ind % COLORS.length]} />
                                                                    ))}
                                                                </Bar>
                                                            </BarChart>}
                                                        <div style={S.label} className="text-center mt-2" >Sale Amount</div>
                                                    </div>
                                                </div>
                                            </div>
                                        </ResponsiveContainer>
                                    </div> : <div className="text-center" style={S.label} >No data found</div>
                                    }
                                </div>
                            )
                        }
                        )
                        }
                        {lineGraphData.length > 0 &&
                            <div style={S.card} >
                                <div className="">
                                    <div style={S.label} >Usage</div>
                                </div>
                                <div>
                                    <div className="d-flex flex-column">
                                        <div className="d-flex gap-2 mb-4 mt-3" >
                                            <div className="d-flex flex-column">
                                                <div style={S.label} >Start date</div>
                                                <input value={startDate} onChange={(e) => setStartDate(e.target.value)} type="date" style={S.input} />
                                            </div>
                                            <div className="d-flex flex-column">
                                                <div style={S.label} >End date</div>
                                                <input value={endDate} onChange={(e) => setEndDate(e.target.value)} type="date" style={S.input} />
                                            </div>
                                            <div className="mt-4" >
                                                <button onClick={() => { setLineGraphData(analytics.dailyPromotionUsage); setStartDate(""); setEndDate("") }} style={{ ...S.ghostBtn, alignmentBaseline: "baseline" }} >Reset</button>
                                            </div>
                                        </div>
                                        <div style={{ height: 400 }} >
                                            <ResponsiveContainer width={"100%"} height={"100%"} >
                                                <LineChart data={lineGraphData} >
                                                    <XAxis dataKey={"date"} />
                                                    <YAxis />
                                                    <Tooltip />
                                                    <Legend />

                                                    {analytics.promotionNames.map((name, index) => (
                                                        <Line dataKey={name} stroke={COLORS[index % COLORS.length]} />
                                                    ))}
                                                </LineChart>
                                            </ResponsiveContainer>
                                        </div>
                                    </div>
                                </div>
                            </div>}
                    </div>
                }


            </div>
        </>
    )
}

export default PromotionAnalytics

{/* <div style={{ ...S.card, width: "100%" }} >
                    <ResponsiveContainer width={"100%"} height={"100%"} >
                        <LineChart data={analytics.dailyPromotionUsage} >
                            <XAxis dataKey={"date"} />
                            <YAxis />
                            <Tooltip />
                            <Legend />

                            {analytics.promotionNames.map((name, index) => (
                                <Line dataKey={name} stroke={COLORS[index % COLORS.length]} />
                            ))}
                        </LineChart>

                        <div style={{ display: "flex", gap: 2, flexWrap: "wrap" }} ></div>
                        {
                            analytics.perItemUsage.map((data) => (
                                <>
                                    <div style={S.label} >{data.promotion}</div>
                                    <PieChart width={100} height={100} style={{ backgroundColor: "#f9f9f7", borderRadius: 10 }} >
                                        <Pie
                                            data={data.products}
                                            dataKey={"quantity"}
                                            nameKey={"product"}
                                            outerRadius={100}
                                            label
                                        >
                                            {
                                                data.products.map((p, index) => (
                                                    <Cell key={index} fill={COLORS[index % COLORS.length]} >{p.product}</Cell>
                                                ))
                                            }
                                        </Pie>
                                        <Tooltip />
                                        <Legend />
                                    </PieChart>
                                </>
                            ))
                        }

                    </ResponsiveContainer>
                </div> */}