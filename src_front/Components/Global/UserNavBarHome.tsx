
import { Link, useNavigate } from "react-router-dom";

import { AuthAPI } from "../../api/authApi";
import React, { useState } from "react";
import "../../styles/NavBarHome.css"
type Props = {
  groupByCategory: boolean;
  setGroupByCategory: React.Dispatch<React.SetStateAction<boolean>>;
  setSearchText: React.Dispatch<React.SetStateAction<string>>;

}
export default function UserNavBarHome({ setGroupByCategory, setSearchText, groupByCategory }: Props) {

  //const[searchtText,setSearchText]=useState("");
  //const[text,setText]=useState("");
  //  const handleKeyDown=(e:React.KeyboardEvent<HTMLInputElement>)=>{
  //   if (e.key=="Enter"){
  //     e.preventDefault();

  //    const value=(e.target as HTMLInputElement).value;
  //    console.log(value)
  //    setSearchText(value);
  //   }
  //  }
  const nav = useNavigate();
  
  return (
    <div className="navbar-top">
      <nav className="navbar navbar-expand-lg navbar-light bg-white shadow-sm px-4 py-2">

        <form className="d-flex w-25" >
          <input
            className="form-control rounded-pill px-4 shadow-sm"
            type="search"
            placeholder="Search"
            // value={searchText}
            onChange={(e) => setSearchText(e.target.value)}

          />
        </form>

        <div className="mx-auto">
          <Link
            className="navbar-brand fw-bold text-success fs-4 m-0"
            to="/" 
          >
            GrocerySync
          </Link>
          


        </div>

        <ul className="navbar-nav ms-auto align-items-center gap-3">

          <li className="nav-item">
            <Link className="nav-link fw-semibold nav-hover" to="/lists">
              MyLists
            </Link>
          </li>
          <li className="nav-item">
            <Link className="nav-link fw-semibold nav-hover" to="/purchaselists">
              MyPurchaseLists
            </Link>
          </li>
          <li className="nav-item">
            <Link className="nav-link fw-semibold nav-hover" to="/myfavourites">
            MyFavourites
            </Link>
          </li>

          <li className="nav-item">
            <Link className="nav-link fw-semibold nav-hover" to="/recipes">
              Recipes
            </Link>
          </li>

          <li className="nav-item">
            <Link className="nav-link fw-semibold nav-hover" to="/schedules">
              MySchedules
            </Link>
          </li>

          <li className="nav-item">
            <Link className="nav-link fw-semibold icon-hover" to="/notifications">
              🔔
            </Link>
          </li>

          <li className="nav-item">
            <div className="nav-link icon-hover" >
               <Link className="nav-link icon-hover" to="/profile">
               <i className="bi bi-person-fill"></i>
            </Link>
            
            </div>
          </li>
          <li className="nav-item">
            <div className="nav-link icon-hover" onClick={() => {
              AuthAPI.logout();
              nav("/auth/login")
            }}>
              <i className="bi bi-box-arrow-left" ></i>
            </div>
          </li>


        </ul>

      </nav>
    </div>
  );
}