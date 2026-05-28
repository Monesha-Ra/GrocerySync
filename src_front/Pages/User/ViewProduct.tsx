import { useParams } from "react-router-dom";
import { useEffect, useState } from "react";
import { motion } from "framer-motion";
import { ShoppingListAPI } from "../../api/userShoppingListApi";
import { ProductDTO } from "../../types/ProductTypes";
import { SustainabilityApi } from "../../api/sustainabilityApi";
import '../../styles/ViewProduct.css';
// import "../../styles/Home.css";
const ViewProduct = ()=> {
  const { id } = useParams();
  const [product, setProduct] = useState<ProductDTO | null>(null);
  useEffect(() => {
    getproduct();
  }, [id]);
  const getproduct = async (): Promise<void> => {
    const res = await ShoppingListAPI.getProduct(Number(id));
    if (res.success) {
      setProduct(res.data);
    } else {
      console.log("error");
    }
  };
  const [inventory, setInventory] = useState<any>(null);
    const getInventory = async (): Promise<void> => {
        const res = await SustainabilityApi.getEcoFriendlyProducts(0);
        if (res.success) {
            const match = res.data.find((item: any) => item.productId === Number(id));
            setInventory(match || null);
        }
    };
    useEffect(() => {
      getproduct();
      getInventory(); 
  }, [id]);
  
  const healthData = (
    score: number | undefined
  ): { color: string; label: string; icon: string } => {
    if (!score) return { color: "#6c757d", label: "No Data", icon: "❓" };
    if (score >= 80)
      return { color: "#28a745", label: "Healthy", icon: "✅" };
    if (score >= 50)
      return { color: "#ffc107", label: "Moderate", icon: "⚠️" };
    return { color: "#dc3545", label: "Unhealthy", icon: "❌" };
  };
  const { color, label, icon } = healthData(product?.health_score);
  if (!product || !product.id) {
    return (
      <div className="container mt-5">
        <div className="text-center py-5">
          <div className="text-muted">
            <span style={{ fontSize: "3rem" }}>📦</span>
            <h5 className="mt-3">Product not found</h5>
          </div>
        </div>
      </div>
    );
  }
  return (
    <div className="container py-5" style={{width:'70%'}} >
       
              {/* <div className="product-image-wrapper" style={{width:'300px',height:'150px'}}> */}
                {/* <img
                  src={require(`../../assets/${product?.id}.png`)}
                  alt={product?.name}
                  className="img-fluid product-image"
                  style={{height:'100%',width:'100%'}}
                /> */}
                {/* {product?.category === "Food" && (
                  <div className="health-badge" style={{ background: color }}>
                    <span className="me-1">{icon}</span>
                    {label}
                  </div>
                )} */}
              {/* </div> */}
           
      <motion.div
        className="card border-0 shadow-lg"
        initial={{ opacity: 0, y: 30 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.5 }}
        style={{ overflow: "hidden"}}
        
      >
        
        <div className="card-body p-4 p-md-5" >
          <div className="row g-4 g-md-5">
        
            
           
            <motion.div
              className="col-md-7"
              initial={{ opacity: 0, x: 30 }}
              animate={{ opacity: 1, x: 0 }}
              transition={{ duration: 0.5, delay: 0.2 }}
              
            >
              
                 
                <h2 className="fw-bold mb-2">{product?.name}</h2>
                <div className="d-flex align-items-center gap-2 flex-wrap">
                  
                 <img
                  src={require(`../../assets/${product?.id}.png`)}
                  alt={product?.name}
                  className="img-fluid product-image"
                  // style={{height:'100px',width:'100px',marginLeft:'150%'}}
                />
               
                  <span className="badge bg-primary-subtle text-primary px-3 py-2">
                    {product?.category}
                  </span>
                  {product?.subCategory && (
                    <span className="badge bg-secondary-subtle text-secondary px-3 py-2">
                      {product?.subCategory}
                    </span>
                  )}
                  {product?.brand && (
                    <span className="text-muted">
                      by <strong>{product?.brand}</strong>
                    </span>
                  )}
                </div>
             
            
              <div className="info-section mb-4">
                <div className="row g-3">
                  <div className="col-sm-6">
                    <div className="info-item">
                      <label className="info-label">Category</label>
                      <p className="info-value">{product?.category}</p>
                    </div>
                  </div>
                  <div className="col-sm-6">
                    <div className="info-item">
                      <label className="info-label">Sub Category</label>
                      <p className="info-value">{product?.subCategory || "N/A"}</p>
                    </div>
                  </div>
                  <div className="col-sm-6">
                    <div className="info-item">
                      <label className="info-label">Brand</label>
                      <p className="info-value">{product?.brand || "N/A"}</p>
                    </div>
                  </div>
                </div>
              </div>
              
              {product?.description && (
                <div className="description-section mb-4">
                  <h6 className="section-title">📝 Description</h6>
                  <p className="text-muted">{product?.description}</p>
                </div>
              )}
            
              {product?.category === "Food" && (
                <motion.div
                  className="food-details"
                  initial={{ opacity: 0 }}
                  animate={{ opacity: 1 }}
                  transition={{ delay: 0.4 }}
                >
                  {/* <hr className="my-4" /> */}
                 
                  {product?.ingredientsList && (
                    <div className="detail-section mb-4">
                      <h6 className="section-title">🥄 Ingredients</h6>
                      <p className="text-muted bg-light p-3 rounded-3">
                        {product?.ingredientsList}
                      </p>
                    </div>
                  )}
               
                  {product?.nutritionInformation && (
                    <div className="detail-section mb-4">
                      <h6 className="section-title">📊 Nutrition Information</h6>
                      <p className="text-muted bg-light p-3 rounded-3">
                        {product?.nutritionInformation}
                      </p>
                    </div>
                  )}
                
                  {product?.allergenWarnings && (
                    <div className="detail-section mb-4">
                      <h6 className="section-title text-danger">
                        ⚠️ Allergen Warnings
                      </h6>
                      <div className={`${product.allergenWarnings==="None"?"no-allergen-warning":"allergen-warning"}`}>
                        <p className={`${product.allergenWarnings==="None"?"text-success":"text-danger"} mb-0`}>
                          {product?.allergenWarnings}
                        </p>
                      </div>
                    </div>
                  )}
               
                  <div className="detail-section mb-4">
                    <h6 className="section-title">💪 Health Score</h6>
                    <div className="health-score-container">
                      <div className="health-score-bar">
                        <div
                          className="health-score-fill"
                          style={{
                            width: `${product.health_score || 0}%`,
                            background: color,
                          }}
                        >
                          {product.health_score && product.health_score > 20 && (
                            <span className="health-score-text">
                              {product.health_score}%
                            </span>
                          )}
                        </div>
                      </div>
                      <div
                        className="health-score-label"
                        style={{ color }}
                      >
                        <span className="me-1">{icon}</span>
                        {label}
                      </div>
                    </div>
                  </div>
                
                  {product?.tags && product.tags.length > 0 && (
                    <div className="detail-section">
                      <h6 className="section-title">🏷️ Dietary Tags</h6>
                      <div className="d-flex flex-wrap gap-2">
                        {product.tags.map((tag) => (
                          <span
                            key={tag.id}
                            className="badge bg-success-subtle text-success px-3 py-2"
                          >
                            {tag.name}
                          </span>
                        ))}
                      </div>
                    </div>
                  )}
                </motion.div>
              )}
              {inventory && (
                <div className="detail-section mb-4" style={{ marginTop: "24px" }}>
                    <hr className="my-4" />
                    <h6 className="section-title">🌿 Sustainability</h6>
                    <div className="row g-2 mt-2">
                        <div className="col-sm-6">
                            <label className="info-label">Packaging</label>
                            <p className="info-value">{inventory.packagingType || "N/A"}</p>
                        </div>
                        <div className="col-sm-6">
                            <label className="info-label">Recyclable</label>
                            <p className="info-value">{inventory.isRecyclable ? "Yes" : "No"}</p>
                        </div>
                        <div className="col-sm-6">
                            <label className="info-label">Eco Label</label>
                            <p className="info-value">{inventory.ecoLabel || "None"}</p>
                        </div>
                        <div className="col-sm-12 mt-2">
                            <label className="info-label">Sustainability Score</label>
                            <div className="health-score-container">
                                <div className="health-score-bar">
                                    <div
                                        className="health-score-fill"
                                        style={{
                                            width: `${inventory.sustainabilityScore || 0}%`,
                                            background: inventory.sustainabilityScore >= 75
                                                ? "#28a745"
                                                : inventory.sustainabilityScore >= 50
                                                ? "#ffc107"
                                                : "#dc3545"
                                        }}
                                    >
                                        {inventory.sustainabilityScore > 20 && (
                                            <span className="health-score-text">
                                                {inventory.sustainabilityScore}%
                                            </span>
                                        )}
                                    </div>
                                </div>
                                <div className="health-score-label" style={{
                                    color: inventory.sustainabilityScore >= 75
                                        ? "#28a745"
                                        : inventory.sustainabilityScore >= 50
                                        ? "#ffc107"
                                        : "#dc3545"
                                }}>
                                    {inventory.sustainabilityScore >= 75 ? "✅ Excellent"
                                        : inventory.sustainabilityScore >= 50 ? "⚠️ Moderate"
                                        : "❌ Low"}
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                )}
                
            </motion.div>
          </div>
        </div>
      </motion.div>
    </div>
  );
};
export default ViewProduct;