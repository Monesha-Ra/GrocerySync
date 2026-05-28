
import { Variants } from "framer-motion";
import { useEffect, useState } from "react";
import { HomeAPI } from "../../api/homeApi";
import UserProductCard from "../../Components/Global/UserProductCard";
import { ProductDTO } from "../../types/ProductTypes";
import { motion, AnimatePresence } from "framer-motion";
import { FavouriteAPI } from "../../api/favouriteApi";
export default function MyFavourite() {
  const [favoriteIds, setFavoriteIds] = useState<number[]>([]);
  const [products, setProducts] = useState<ProductDTO[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  useEffect(() => {
    fetchFavorites();
  }, []);
  const fetchFavorites = async () => {
    setIsLoading(true);
    const favIds = await FavouriteAPI.getAllFavourites();
    setFavoriteIds(favIds.data ?? []);
    
    if (favIds.data?.length??0> 0) {
      //console.log("yes")
      const res = await HomeAPI.getFavouriteProducts(favIds.data ?? []);
      setProducts(res.data ?? []);
      
      
    } else {
      setProducts([]);
    }
    
    setIsLoading(false);
  };
  
  const handleFavourite=async (productId:number)=>{
    const res=await FavouriteAPI.toggleFavourite(productId);
    setFavoriteIds(prev=>
      res.data?[...prev,productId]:prev.filter(id=>id!==productId)
    )
    setProducts(prev=>prev.filter(p=>p.id!=productId))
 }
  const containerVariants = {
    hidden: { opacity: 0 },
    visible: {
      opacity: 1,
      transition: {
        staggerChildren: 0.1,
        delayChildren: 0.2
      }
    }
  };
  const itemVariants:Variants = {
    hidden: { opacity: 0, y: 20, scale: 0.95 },
    visible: { 
      opacity: 1, 
      y: 0, 
      scale: 1,
      transition: {
        type: "spring",
        stiffness: 100,
        damping: 12
      }
    }
  };
  return (
    <div className="container py-5">
      {/* Header Section */}
      <motion.div
        initial={{ opacity: 0, x: -20 }}
        animate={{ opacity: 1, x: 0 }}
        transition={{ duration: 0.5 }}
        className="d-flex justify-content-between align-items-center mb-5"
      >
        <div className="d-flex align-items-center gap-3">
          <motion.div
            className="favorite-icon-wrapper"
            animate={{ 
              scale: [1, 1.2, 1],
              rotate: [0, -10, 10, -10, 0]
            }}
            transition={{ 
              duration: 2,
              repeat: Infinity,
              repeatDelay: 3
            }}
          >
            <span className="favorite-header-icon">❤️</span>
          </motion.div>
          <div>
            <h4 className="fw-bold mb-1">My Favorites</h4>
            {!isLoading && (
              <motion.p 
                className="text-muted mb-0"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
              >
                {products.length > 0 
                  ? `You have ${products.length} favorite ${products.length === 1 ? 'item' : 'items'}`
                  : "Start adding items you love"
                }
              </motion.p>
            )}
          </div>
        </div>
        {/* {products.length > 0 && (
          <motion.button
            className="btn btn-outline-secondary d-flex align-items-center gap-2 refresh-btn"
            onClick={fetchFavorites}
            whileHover={{ scale: 1.05 }}
            whileTap={{ scale: 0.95 }}
          >
            <motion.svg 
              width="16" 
              height="16" 
              viewBox="0 0 16 16" 
              fill="currentColor"
              animate={{ rotate: isLoading ? 360 : 0 }}
              transition={{ duration: 0.5 }}
            >
              <path d="M11.534 7h3.932a.25.25 0 0 1 .192.41l-1.966 2.36a.25.25 0 0 1-.384 0l-1.966-2.36a.25.25 0 0 1 .192-.41zm-11 2h3.932a.25.25 0 0 0 .192-.41L2.692 6.23a.25.25 0 0 0-.384 0L.342 8.59A.25.25 0 0 0 .534 9z"/>
              <path fillRule="evenodd" d="M8 3c-1.552 0-2.94.707-3.857 1.818a.5.5 0 1 1-.771-.636A6.002 6.002 0 0 1 13.917 7H12.9A5.002 5.002 0 0 0 8 3zM3.1 9a5.002 5.002 0 0 0 8.757 2.182.5.5 0 1 1 .771.636A6.002 6.002 0 0 1 2.083 9H3.1z"/>
            </motion.svg>
            Refresh
          </motion.button>
        )} */}
      </motion.div>
      {/* Content Section */}
      <AnimatePresence mode="wait">
        {isLoading ? (
          <motion.div
            key="loading"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="text-center py-5"
          >
            <div className="loading-cards">
              {[1, 2, 3, 4].map((i) => (
                <motion.div
                  key={i}
                  className="skeleton-card"
                  animate={{ opacity: [0.3, 0.6, 0.3] }}
                  transition={{ 
                    duration: 1.5, 
                    repeat: Infinity,
                    delay: i * 0.2
                  }}
                />
              ))}
            </div>
          </motion.div>
        ) : products.length === 0 ? (
          <motion.div
            key="empty"
            initial={{ opacity: 0, scale: 0.9 }}
            animate={{ opacity: 1, scale: 1 }}
            exit={{ opacity: 0, scale: 0.9 }}
            transition={{ duration: 0.4 }}
            className="text-center py-5"
          >
            <motion.div
              className="empty-favorites-wrapper"
              animate={{ y: [0, -10, 0] }}
              transition={{ duration: 3, repeat: Infinity }}
            >
              <div className="empty-favorites-icon mb-4">
                <motion.span
                  className="d-inline-block"
                  style={{ fontSize: "5rem" }}
                  animate={{ 
                    scale: [1, 1.1, 1],
                    rotate: [0, 5, -5, 0]
                  }}
                  transition={{ duration: 4, repeat: Infinity }}
                >
                  💝
                </motion.span>
              </div>
              <h5 className="fw-bold mb-3">Your favorites list is empty</h5>
              <p className="text-muted mb-4">
                Start exploring products and add them to your favorites
              </p>
              <motion.div
                className="empty-state-suggestions"
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ delay: 0.3 }}
              >
                <div className="row g-3 justify-content-center">
                  <div className="col-md-4">
                    <div className="suggestion-card">
                      <span className="suggestion-icon">🔍</span>
                      <p className="mb-0">Browse Products</p>
                    </div>
                  </div>
                  <div className="col-md-4">
                    <div className="suggestion-card">
                      <span className="suggestion-icon">🏷️</span>
                      <p className="mb-0">Check Deals</p>
                    </div>
                  </div>
                  <div className="col-md-4">
                    <div className="suggestion-card">
                      <span className="suggestion-icon">⭐</span>
                      <p className="mb-0">Add Favorites</p>
                    </div>
                  </div>
                </div>
              </motion.div>
            </motion.div>
          </motion.div>
        ) : (
          <motion.div
            key="products"
            variants={containerVariants}
            initial="hidden"
            animate="visible"
            exit="hidden"
          >
            <motion.div className="row g-4">
              <AnimatePresence>
                {products.map((p) => (
                  <motion.div
                    key={p.id}
                    className="col-md-3"
                    variants={itemVariants}
                    layout
                    exit={{ 
                      opacity: 0, 
                      scale: 0.8,
                      transition: { duration: 0.3 }
                    }}
                  >
                    <motion.div
                      className="favorite-card-wrapper"
                      whileHover={{ y: -8 }}
                      transition={{ type: "spring", stiffness: 300 }}
                    >
                      <UserProductCard
                        product={p}
                        isFavourite={favoriteIds.includes(p.id)}
                        handleFavourite={() => handleFavourite(p.id)}
                      />
                      <motion.div
                        className="favorite-badge"
                        initial={{ scale: 0 }}
                        animate={{ scale: 1 }}
                        transition={{ delay: 0.5, type: "spring" }}
                      >
                        
                      </motion.div>
                    </motion.div>
                  </motion.div>
                ))}
              </AnimatePresence>
            </motion.div>
            {/* Product Count Summary */}
            {products.length > 0 && (
              <motion.div
                className="text-center mt-5"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                transition={{ delay: 0.5 }}
              >
                <div className="favorites-summary">
                  <motion.span
                    animate={{ scale: [1, 1.2, 1] }}
                    transition={{ duration: 2, repeat: Infinity }}
                  >
                    
                  </motion.span>
                  
                </div>
              </motion.div>
            )}
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}