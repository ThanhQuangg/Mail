import React from "react";
import { Routes, Route } from "react-router-dom";
import {EmailList} from "../pages/Email/EmailList"

const AppRoutes = () => {
  return (
    <Routes>
      <Route path="/" element={<EmailList />} />
     
     
    </Routes>
  );
};

export default AppRoutes;
