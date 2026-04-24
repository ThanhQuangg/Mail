import React from "react";
import { Outlet } from "react-router-dom";
import { Box } from "@mui/material";
import EmailList from "./EmailList";

const MailLayout = () => {
  return (
    <Box sx={{ display: "flex", height: "calc(100vh - 64px)" }}>
      {/* Cột trái: Danh sách mail */}
      <Box sx={{ width: 400, borderRight: "1px solid #ddd", overflowY: "auto" }}>
        <EmailList />
      </Box>

      {/* Cột phải: Chi tiết mail */}
      <Box sx={{ flex: 1, overflowY: "auto" }}>
        <Outlet /> {/* Nơi render EmailDetail hoặc nội dung trống */}
      </Box>
    </Box>
  );
};

export default MailLayout;