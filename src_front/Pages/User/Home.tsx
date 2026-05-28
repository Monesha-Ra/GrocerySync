import { useEffect, useState } from "react";
import UserProductCard from "../../Components/Global/UserProductCard";
import UserPromotionCard from "../../Components/Global/UserPromotionCard";
import { HomeAPI } from "../../api/homeApi";
import "../../../node_modules/bootstrap/dist/css/bootstrap.min.css";
import { InventoryItem, ProductDTO, TagDTO } from "../../types/ProductTypes";
import "../../../src/styles/Home.css";
import { useOutletContext } from "react-router-dom";
import { Messages } from "../../utils/messages";
import { userAPI } from "../../api/userAPI";
import { motion, AnimatePresence } from "framer-motion";
import { axios } from "../../api/axiosInstance";
import { FavouriteAPI } from "../../api/favouriteApi";

// Define the suggestion DTO structure
type ProdSuggestionDTO = {
  products: ProductDTO[];
  suggestionLabel: "FAVORITE" | "NEW_ARRIVAL";
};

type HomeContextType = {
  groupByCategory: boolean;
  searchText: string;
  setGroupByCategory: React.Dispatch<React.SetStateAction<Boolean>>;
};

export default function Home() {
  const [favourite, setFavourite] = useState<number[]>([]);
  const [products, setProducts] = useState<ProductDTO[]>([]);
  const [promotions, setPromotions] = useState<InventoryItem[]>([]);
  const [suggestions, setSuggestions] = useState<ProdSuggestionDTO[]>([]);
  const { groupByCategory, searchText, setGroupByCategory } = useOutletContext<HomeContextType>();
  const [filteredProducts, setFilteredProducts] = useState<ProductDTO[]>([]);
  const [noResultMsg, setNoResultMsg] = useState("");
  const [now, setNow] = useState(new Date());
  const [userTags, setUserTags] = useState<TagDTO[]>([]);
  const [selectedTag, setSelectedTag] = useState<TagDTO | null>(null);
  const [filteredTagProducts, setFilteredTagProducts] = useState<ProductDTO[]>([]);
  const [isGridView, setIsGridView] = useState<boolean>(true);
  const isSearching = searchText && searchText.trim() !== "";
  const hasResults = filteredProducts.length > 0;
  const user = localStorage.getItem("name");

  useEffect(() => {
    fetchHome();
    fetchUserTags();
    fetchSuggestions();
    fetchFavourites();
  }, []);

  useEffect(() => {
    handleSearch(searchText);
  }, [searchText]);

  useEffect(() => {
    if (!selectedTag) {
      setFilteredTagProducts([]);
      return;
    }
    handleFilteredTagProducts();
  }, [selectedTag]);

  const fetchFavourites = async () => {
    const res = await FavouriteAPI.getAllFavourites();
    setFavourite(res.data ?? []);
  };

  const fetchHome = async () => {
    const res = await HomeAPI.getHomeData();
    setProducts(res.data?.products ?? []);
    setPromotions(res.data?.inventoryItems ?? []);
    setFilteredProducts(res.data?.products ?? []);
    setNow(new Date());
  };

  const fetchSuggestions = async () => {
    try {
      const res = await axios.get("/grocsync/suggestion");
      setSuggestions(res.data);
    } catch (err) {
      console.error("Failed to fetch suggestions", err);
    }
  };

  const fetchUserTags = async () => {
    const res = await userAPI.getProfile();
    setUserTags(res.data?.tags || []);
  };

  const handleFilteredTagProducts = async () => {
    if (!selectedTag) return;
    const res = await HomeAPI.filterProductsByTags(selectedTag);
    setFilteredTagProducts(res.data);
  };

  const handleSearch = async (value: string) => {
    if (!value.trim()) {
      setFilteredProducts([]);
      setNoResultMsg("");
      return;
    }
    const res = await HomeAPI.searchProduct(value);
    if (res.success && res.data.length > 0) {
      setFilteredProducts(res.data);
      setNoResultMsg("");
    } else {
      setFilteredProducts([]);
      setNoResultMsg(Messages.Search_Product_Not_Found);
    }
  };

  const handleFavourite = async (productId: number) => {
    const res = await FavouriteAPI.toggleFavourite(productId);
    setFavourite(prev =>
      res.data ? [...prev, productId] : prev.filter(id => id !== productId)
    );
  };

  const displayProducts = filteredProducts.length > 0 || noResultMsg ? filteredProducts : products;
  const activePromotions = promotions.filter((item) => {
    const promo = item.promotion;
    const enddate = new Date(promo!.endDate);
    return (enddate > now);
  }).sort((promotion1, promotion2) => {
    return Number(promotion2.promotion?.isSeasonal) - Number(promotion1.promotion?.isSeasonal)
  });


  const seasonal = promotions.filter((item) => {
    return (item.promotion?.isSeasonal)
  })
  const seasonalProducts=Array.from(
    new Map(promotions.filter(item=>item.promotion?.isSeasonal)
    .map(item=>[item.product.id,item])).values()
  );
  //console.log(seasonal.length)

  const favoriteSuggestions = suggestions.filter(s => s.suggestionLabel === "FAVORITE" && s.products.length > 0);
  const newArrivalSuggestions = suggestions.filter(s => s.suggestionLabel === "NEW_ARRIVAL" && s.products.length > 0);
  const distinctCategory = new Set(products.map(p => p.category)).size;
  return (
    <div className="home-page-wrapper">
      {/* Hero Section */}
      {!(isSearching && hasResults) && !noResultMsg && (
        <motion.section
          className="hero-section"
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ duration: 0.6 }}
        >
          <div className="container"  >

            <div className="col-lg-12">
              <motion.div
                initial={{ opacity: 0, x: -30 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ delay: 0.2 }}
              >
                <span className="hero-badge" style={{ fontSize: '25px' }}>
                  <span ></span>
                  Hi,{" " + user + "  "}
                </span>
                <p className="hero-title" >Welcome to GrocerySync</p>

                <h1 className="hero-title">
                  Discover Fresh Deals
                  <br />
                  <span className="hero-highlight">Every Day</span>
                </h1>
                <div className="data d-flex">
                  <p className="hero-description">
                    Shop smart with personalized recommendations, exclusive deals, and your favorite products all in one place.
                  </p>

                  <div className="hero-stats-row d-flex">
                    <div className="stat-card" >
                      <div className="stat-icon">📦</div>
                      <div className="stat-info">
                        <h4>{products.length}+</h4>
                        <p>Products</p>
                      </div>
                    </div>
                    <div className="stat-card">
                      <div className="stat-icon">🔥</div>
                      <div className="stat-info">
                        <h4>{activePromotions.length}</h4>
                        <p>Active Deals</p>
                      </div>
                    </div>
                    <div className="stat-card">
                      <div className="stat-icon">🏷️</div>
                      <div className="stat-info">
                        <h4>{distinctCategory}+</h4>
                        <p>Categories</p>
                      </div>
                    </div>

                  </div>
                </div>


              </motion.div>
            </div>


          </div>
        </motion.section>
      )}

      <div className="container main-wrapper">
        {!(isSearching && hasResults) && !noResultMsg && (
          <>
            {/* Hot Deals Section */}
            <motion.section
              className="content-section"
              initial={{ opacity: 0, y: 30 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: 0.3 }}
            >
              <div className="section-header-row">
                <div className="section-title-group">
                  <div className="section-icon-wrapper deal-icon-bg">
                    <span>🔥</span>
                  </div>
                  <div>
                    <h3 className="explore-deals">Hot Deals & Promotions</h3>
                    <p className="section-subtext text-primary">Limited time offers you don't want to miss</p>
                  </div>
                </div>
                {activePromotions.length > 0 && (
                  <motion.span
                    className="live-badge"
                    animate={{ scale: [1, 1.05, 1] }}
                    transition={{ duration: 2, repeat: Infinity }}
                  >
                    <span className="live-dot"></span>
                    {activePromotions.length} Active Now
                  </motion.span>
                )}
              </div>

              {activePromotions.length > 0 ? (
                <div className="horizontal-scroll-container">
                  <div className="horizontal-scroll">
                    {activePromotions.map((promo, index) => (
                      <motion.div
                        key={promo.id}
                        className="scroll-card"
                        initial={{ opacity: 0, x: 30 }}
                        animate={{ opacity: 1, x: 0 }}
                        transition={{ delay: index * 0.1 }}
                      >
                        <div className="promo-card-premium">
                          <UserPromotionCard promotion={promo} isSeasonal={false} />
                        </div>
                      </motion.div>
                    ))}
                  </div>
                </div>
              ) : (
                <motion.div
                  className="empty-state-card"
                  initial={{ opacity: 0 }}
                  animate={{ opacity: 1 }}
                >
                  <div className="empty-icon">🎉</div>
                  <h5>No Active Promotions</h5>
                  <p>Check back soon for exciting deals!</p>
                </motion.div>
              )}
            </motion.section>

            {/* Suggested For You Section */}

             <motion.section
              className="content-section"
              initial={{ opacity: 0, y: 30 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: 0.3 }}
            >
               <div className="section-title-group">
                  <div className="section-header-row">
                    <div>
                  <i className="seasonal-badge1 bi bi-leaf-fill"></i>
                   <h3 className="explore-deals" style={{marginLeft:'10px'}}>Seasonal products</h3>
                   <p className="section-subtext text-primary" style={{marginLeft:'30px'}}>Don't miss it!!!</p>
                   </div>
                   </div>
                
                    
                  
                </div>
           
              {seasonalProducts.length > 0 ? (
                <div className="horizontal-scroll-container">
                  <div className="horizontal-scroll">
                    {seasonalProducts.map((promo, index) => (
                      <motion.div
                        key={promo.id}
                        className="scroll-card"
                        initial={{ opacity: 0, x: 30 }}
                        animate={{ opacity: 1, x: 0 }}
                        transition={{ delay: index * 0.1 }}
                      >
                        <div className="promo-card-premium">
                          <UserPromotionCard promotion={promo} isSeasonal={true}  />
                        </div>
                      </motion.div>
                    ))}
                  </div>
                </div>
              ) : (
                <motion.div
                  className="empty-state-card"
                  initial={{ opacity: 0 }}
                  animate={{ opacity: 1 }}
                >
                  <div className="empty-icon">🎉</div>
                  <h5>No Seasonal Products Available</h5>
                  <p>Check back later</p>
                </motion.div>
              )}
            </motion.section>

            {favoriteSuggestions.map((section, idx) => (
              <motion.section
                key={`favorites-${idx}`}
                className="content-section"
                initial={{ opacity: 0, y: 30 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ duration: 0.5, delay: 0.4 }}
              >
                <div className="section-header-row">
                  <div className="section-title-group">
                    <div className="section-icon-wrapper favorite-icon-bg">
                      <span>❤️</span>
                    </div>
                    <div>
                      <h3 className="section-heading explore-deals">Suggested For You</h3>
                      <p className="section-subtext">Based on your preferences</p>
                    </div>
                  </div>
                </div>
                <div className="horizontal-scroll-container">
                  <div className="horizontal-scroll">
                    {section.products.map((p, index) => (
                      <motion.div
                        key={p.id}
                        className="scroll-card product-scroll-card"
                        initial={{ opacity: 0, y: 20 }}
                        animate={{ opacity: 1, y: 0 }}
                        transition={{ delay: index * 0.08 }}
                      >
                        <UserProductCard
                          product={p}
                          isFavourite={favourite.includes(p.id)}
                          handleFavourite={handleFavourite}
                        />
                      </motion.div>
                    ))}

                  </div>
                </div>
              </motion.section>
            ))}


            {/* New Arrivals Section */}
            {
              (newArrivalSuggestions.map((section, idx) => (
                <motion.section
                  key={`new-arrivals-${idx}`}
                  className="content-section"
                  initial={{ opacity: 0, y: 30 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ duration: 0.5, delay: 0.5 }}
                >
                  <div className="section-header-row">
                    <div className="section-title-group">
                      <div className="section-icon-wrapper new-icon-bg">
                        <span>✨</span>
                      </div>
                      <div>
                        <h3 className="section-heading explore-deals">New Arrivals</h3>
                        <p className="section-subtext">Fresh products just for you</p>
                      </div>
                    </div>
                    <span className="new-tag">NEW</span>
                  </div>
                  <div className="horizontal-scroll-container">
                    <div className="horizontal-scroll">
                      {section.products.map((p, index) => (
                        <motion.div
                          key={p.id}
                          className="scroll-card product-scroll-card"
                          initial={{ opacity: 0, y: 20 }}
                          animate={{ opacity: 1, y: 0 }}
                          transition={{ delay: index * 0.08 }}
                        >
                          <UserProductCard
                            product={p}
                            isFavourite={favourite.includes(p.id)}
                            handleFavourite={handleFavourite}
                          />
                        </motion.div>
                      ))}
                    </div>
                  </div>
                </motion.section>
              )))
            }
          </>
        )}


        {/* Explore Products Section */}
        <motion.section
          className="content-section products-explore-section"
          initial={{ opacity: 0, y: 30 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.6 }}
        >
          <div className="products-toolbar-wrapper">
            <div className="toolbar-main-row">
              <div className="toolbar-title-col">
                <h3 className="explore-deals">
                  <span className="title-icon">🛍️</span>
                  {isSearching ? 'Search Results' : selectedTag ? selectedTag.name : 'Explore Products'}
                </h3>
                {!isSearching && !selectedTag && (
                  <span className="item-count-badge">{displayProducts.length} items</span>
                )}
              </div>

              <div className="toolbar-actions-col">
                <select
                  className="filter-select"
                  value={selectedTag?.id || ""}
                  onChange={(e) => {
                    const id = Number(e.target.value);
                    const tag = userTags.find(t => t.id === id) || null;
                    setSelectedTag(tag);
                  }}
                >
                  <option value="">All Products</option>
                  {userTags.map(tag => (
                    <option key={tag.id} value={tag.id}>{tag.name}</option>
                  ))}
                </select>

                {/* <div className="view-toggle-group">
                 <button
                   className={`view-toggle-btn ${isGridView ? 'active' : ''}`}
                   onClick={() => setIsGridView(true)}
                   title="Grid View"
                 >
                   <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                     <path d="M3 3h7v7H3V3zm11 0h7v7h-7V3zM3 14h7v7H3v-7zm11 0h7v7h-7v-7z"/>
                   </svg>
                 </button>
                 <button
                   className={`view-toggle-btn ${!isGridView ? 'active' : ''}`}
                   onClick={() => setIsGridView(false)}
                   title="List View"
                 >
                   <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                     <path d="M3 4h18v2H3V4zm0 7h18v2H3v-2zm0 7h18v2H3v-2z"/>
                   </svg>
                 </button>
               </div> */}

                <button
                  className={`organize-toggle-btn ${groupByCategory ? 'active' : ''}`}
                  onClick={() => setGroupByCategory(prev => !prev)}
                >
                  {groupByCategory ? '📂 Grouped' : '📋 Organize by Category'}
                </button>
              </div>
            </div>
          </div>

          <AnimatePresence mode="wait">
            {noResultMsg ? (
              <motion.div
                className="no-results-container"
                initial={{ opacity: 0, scale: 0.95 }}
                animate={{ opacity: 1, scale: 1 }}
              >
                <div className="no-results-icon">🔍</div>
                <h4>{noResultMsg}</h4>
                <p>Try adjusting your search or browse different categories</p>
              </motion.div>
            ) : (
              <motion.div
                key={selectedTag ? 'filtered' : groupByCategory ? 'grouped' : 'all'}
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
              >
                {selectedTag ? (
                  filteredTagProducts.length > 0 ? (
                    <div className={`products-grid ${!isGridView ? 'list-layout' : ''}`}>
                      {filteredTagProducts.map((p, index) => (
                        <motion.div
                          key={p.id}
                          className="product-grid-item"
                          initial={{ opacity: 0, y: 20 }}
                          animate={{ opacity: 1, y: 0 }}
                          transition={{ delay: index * 0.05 }}
                        >
                          <UserProductCard
                            product={p}
                            isFavourite={favourite.includes(p.id)}
                            handleFavourite={handleFavourite}
                          />
                        </motion.div>
                      ))}
                    </div>
                  ) : (
                    <div className="no-results-container">
                      <div className="no-results-icon">🏷️</div>
                      <h4>No products found</h4>
                      <p>No products match this tag. Try a different filter.</p>
                    </div>
                  )
                ) : groupByCategory ? (
                  <div className="grouped-products-container">
                    {Object.entries(
                      displayProducts.reduce((acc: any, item: ProductDTO) => {
                        if (!acc[item.category]) acc[item.category] = [];
                        acc[item.category].push(item);
                        return acc;
                      }, {})
                    ).map(([cat, items]: any, catIndex) => (
                      <motion.div
                        key={cat}
                        className="category-group"
                        initial={{ opacity: 0, y: 20 }}
                        animate={{ opacity: 1, y: 0 }}
                        transition={{ delay: catIndex * 0.1 }}
                      >
                        <div className="category-group-header">
                          <h4 className="category-title">{cat}</h4>
                          <span className="category-item-count">{items.length} products</span>
                        </div>
                        <div className={`products-grid ${!isGridView ? 'list-layout' : ''}`}>
                          {items.map((p: ProductDTO, index: number) => (
                            <motion.div
                              key={p.id}
                              className="product-grid-item"
                              initial={{ opacity: 0 }}
                              animate={{ opacity: 1 }}
                              transition={{ delay: index * 0.05 }}
                            >
                              <UserProductCard
                                product={p}
                                isFavourite={favourite.includes(p.id)}
                                handleFavourite={handleFavourite}
                              />
                            </motion.div>
                          ))}
                        </div>
                      </motion.div>
                    ))}
                  </div>
                ) : (
                  <div className={`products-grid ${!isGridView ? 'list-layout' : ''}`}>
                    {displayProducts.map((p, index) => (
                      <motion.div
                        key={p.id}
                        className="product-grid-item"
                        initial={{ opacity: 0, y: 20 }}
                        animate={{ opacity: 1, y: 0 }}
                        transition={{ delay: index * 0.03 }}
                      >
                        <UserProductCard
                          product={p}
                          isFavourite={favourite.includes(p.id)}
                          handleFavourite={handleFavourite}
                        />
                      </motion.div>
                    ))}
                  </div>
                )}
              </motion.div>
            )}
          </AnimatePresence>
        </motion.section>
      </div>
    </div>
  );
}