import { Outlet, useLocation } from "react-router-dom";
import EmailList from "./EmailList";
import { Box } from "@mui/material";

const MailLayout = () => {
  const location = useLocation();
  const isDetailPage = location.pathname.includes("/email/");

  return (
    <Box
      sx={{
        display: "flex",
        height: "100%",
        overflow: "hidden",
      }}
    >
      {/* LEFT: EMAIL LIST */}
      <Box
        sx={{
          width: 420,
          borderRight: "1px solid #e0e0e0",
          overflowY: "auto",
          backgroundColor: "#fff",
        }}
      >
        <EmailList />
      </Box>

      {/* RIGHT: EMAIL DETAIL */}
      <Box
        sx={{
          flex: 1,
          overflowY: "auto",
          backgroundColor: "#f5f6fa",
        }}
      >
        {isDetailPage ? (
          <Outlet />
        ) : (
          <Box
            sx={{
              height: "100%",
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              color: "#888",
              fontSize: 14,
            }}
          >
            Chọn một email để xem nội dung
          </Box>
        )}
      </Box>
    </Box>
  );
};

export default MailLayout;
