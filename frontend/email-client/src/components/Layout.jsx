import React, { useState } from "react";
import { Outlet } from "react-router-dom";
import { Box, IconButton } from "@mui/material";
import Sidebar from "./Sidebar";
import Toolbar from "./Toolbar";
import "./Layout.css";

const Layout = ({ mode, setMode }) => {
  const [isCollapsed, setIsCollapsed] = useState(false);
  const drawerWidth = isCollapsed ? 60 : 240;

  return (
    <Box className="layout-root">
      {/* Toolbar */}
      <Toolbar />
      {/* Sidebar + Main */}
      <Box className="layout-content">
        <Box className="layout-sidebar" sx={{ width: drawerWidth }}>
          <Sidebar isCollapsed={isCollapsed} setIsCollapsed={setIsCollapsed} />
        </Box>

        <Box className="layout-main">
          <Box className="layout-main-inner">
            <Outlet />
          </Box>
        </Box>
      </Box>
    </Box>
  );
};

export default Layout;
