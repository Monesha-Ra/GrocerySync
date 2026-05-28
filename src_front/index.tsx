import React from 'react';
import ReactDOM from 'react-dom/client';
// import './index.css';
// import "bootstrap/dist/css/bootstrap.min.css";
// import 'bootstrap-icons/font/bootstrap-icons.css';
import App from './App';
import reportWebVitals from './reportWebVitals';
import { BrowserRouter, Outlet, Route, Routes } from 'react-router-dom';
import LoginPage from './Pages/Auth/LoginPage';
import AuthRoute from './Components/Auth/AuthRoute';
import ProtectedRoute from './Components/Auth/ProtectedRoute';
import InventoryManagementPage from './Pages/Inventory/InventoryManagementPage';
import Navbar from './Components/Global/AdminNavbar';
import { UserRole } from './types/AuthTypes';
import NavbarLayout from './Components/Global/NavbarLayout';
import Home from './Pages/User/Home';
import InventoryChangeLogPage from './Pages/Inventory/InventoryChangeLogPage';
import SchedulingPage from './Pages/Scheduling/SchedulingPage';
import ViewSchedulesPage from './Pages/Scheduling/ViewSchedulesPage';
import ListPage from './Pages/ShoppingList/ListPage';
import MyPurchaseLists from './Pages/PurchaseList/PurchaseListPage';
import MyPurchaseListItems from './Pages/PurchaseList/PurchaseListItemPage';
import PriceComparisonPage from './Pages/ShoppingList/PriceComparisonPage';
import NotificationPage from './Pages/Notification/NotificationsPage';
import BudgetPage from './Pages/Budget/BudgetPage';

import Profile from './Pages/User/Profile';
import ViewProduct from './Pages/User/ViewProduct';
import { PromotionManagementPage } from './Pages/Promotions/PromotionsPage';
import SpendingHistoryPage from './Pages/SpendingHistory/SpendingHistory';
import AnalyticsPage from './Pages/Analytics/AnalyticsPage';
import Favourites from './Pages/User/Favourite';

import AlertContextProvider from './context/AlertContext';

import RecipePage from './Pages/Recipe/RecipePage';
import ManageSchedulesPage from './Pages/Scheduling/ManageSchedulesPage';

import TemplateViewPage from './Pages/ShoppingList/TemplateViewPage';


import ShoppingListLogsPage from './Pages/ShoppingList/ShoppingListLogsPage';
import SharedListViewPage from './Pages/ShoppingList/SharedListViewPage';
import OwnerViewListPage from './Pages/ShoppingList/OwnerViewListPage';

const root = ReactDOM.createRoot(
  document.getElementById('root') as HTMLElement
);
root.render(
  // <React.StrictMode>
  <AlertContextProvider>

    <BrowserRouter>
      <Routes>
        <Route element={<ProtectedRoute />} >
          <Route element={<NavbarLayout />} >

            <Route index element={<App />} />

            <Route element={<ProtectedRoute role={UserRole.ADMIN} />} >
              <Route path='inventory' element={<InventoryManagementPage />} />
              <Route path='inventory/log' element={<InventoryChangeLogPage />} />
              <Route path='promotions' element={<PromotionManagementPage />} />
              <Route path='analytics' element={<AnalyticsPage />} />
              <Route path='delivery' element={<ManageSchedulesPage />} />
            </Route>

            <Route element={<ProtectedRoute role={UserRole.USER} />} >
              <Route path='/myfavourites' element={<Favourites />}></Route>
              <Route path='/schedule/:purchaseListId' element={<SchedulingPage />} />
              <Route path='/schedules' element={<ViewSchedulesPage />} />
              <Route path='/profile' element={<Profile />} />
              <Route path='/products/:id' element={<ViewProduct />}></Route>
              {/* <Route path="/lists" element={<ListPage/>} /> */}
              <Route path='/lists' element={<ListPage/>}></Route>
              <Route path="/lists/:listId/compare" element={<PriceComparisonPage />} />

              <Route path="/purchaselists" element={<MyPurchaseLists />} />
              <Route path="/purchaselists/:id" element={<MyPurchaseListItems />} />

              <Route path="/notifications" element={<NotificationPage />} />
              {/* <Route path="/budget" element={<BudgetPage />} /> */}

              <Route path="/recipes" element={<RecipePage />} />
              <Route path="/spendinghistory" element={<SpendingHistoryPage/>}/>

              <Route path='/lists/:listId/view' element={<OwnerViewListPage/>}></Route>
              <Route path='/lists/:listId/logs' element={<ShoppingListLogsPage/>}></Route>
               <Route path='/lists/:listId/shared-users' element={<SharedListViewPage/>}></Route>

               <Route path="/template-shopping-lists/:templateId"element={<TemplateViewPage />}
/>





            </Route>


          </Route>
        </Route>


        {/* add routes for development below */}
        {/* <Route>...</Route> */}




        <Route path='auth'>
          <Route path='login' element={
            <AuthRoute>
              <LoginPage />
            </AuthRoute>
          } />
        </Route>

      </Routes>
    </BrowserRouter>
  </AlertContextProvider>
  // </React.StrictMode>
);

// If you want to start measuring performance in your app, pass a function
// to log results (for example: reportWebVitals(console.log))
// or send to an analytics endpoint. Learn more: https://bit.ly/CRA-vitals
reportWebVitals();
