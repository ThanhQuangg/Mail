import React from "react";
import {
  AppBar,
  Toolbar as MuiToolbar,
  Button,
  TextField,
  IconButton,
  Avatar,
  Menu,
  MenuItem,
  Badge,
  Box,
} from "@mui/material";
import { useNavigate } from "react-router-dom";
import NotificationsIcon from "@mui/icons-material/Notifications";
import MoreVertIcon from "@mui/icons-material/MoreVert";
import EditIcon from "@mui/icons-material/Edit"; // icon bút chì cho nút soạn thư
import Logo from "/avatar.png";
import "./Toolbar.css";
import SyncIcon from "@mui/icons-material/Sync";
import SettingsIcon from "@mui/icons-material/Settings";
import LabelIcon from "@mui/icons-material/Label";
import FilterListIcon from "@mui/icons-material/FilterList";
import HelpOutlineIcon from "@mui/icons-material/HelpOutline";
import FeedbackIcon from "@mui/icons-material/Feedback";
import InfoIcon from "@mui/icons-material/Info";
import LogoutIcon from "@mui/icons-material/Logout";
import Divider from "@mui/material/Divider";
import ListItemIcon from "@mui/material/ListItemIcon";
import ListItemText from "@mui/material/ListItemText";

const Toolbar = () => {
  const navigate = useNavigate();
  const [anchorEl, setAnchorEl] = React.useState(null);
  const open = Boolean(anchorEl);

  const username = localStorage.getItem("username");

  const handleCompose = () => {
    navigate("/compose");
  };

  const handleMenu = (event) => {
    setAnchorEl(event.currentTarget);
  };

  const handleClose = () => {
    setAnchorEl(null);
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("userId");
    localStorage.removeItem("username");
    navigate("/login");
    handleClose();
  };

  const [moreAnchorEl, setMoreAnchorEl] = React.useState(null);

  const handleMoreMenu = (event) => {
    setMoreAnchorEl(event.currentTarget);
  };

  const handleMoreClose = () => {
    setMoreAnchorEl(null);
  };

  return (
    <AppBar position="fixed" className="toolbar-appbar">
      <MuiToolbar
        className="toolbar-container"
        sx={{
          backgroundColor: "white",
          color: "black",
        }}
      >
        {/* Logo */}
        <Box className="toolbar-logo">
          <img src={Logo} alt="logo" />
        </Box>

        {/* Nút soạn thư */}
        <Button
          variant="contained"
          // color="primary"
          onClick={handleCompose}
          startIcon={<EditIcon />}
          className="toolbar-compose-btn"
        >
          Soạn thư
        </Button>

        {/* Ô tìm kiếm */}
        <TextField
          variant="outlined"
          placeholder="Tìm kiếm"
          size="small"
          className="toolbar-search"
        />

        {/* Bên phải: Thông báo, menu, avatar */}
        <Box className="toolbar-actions">
          <IconButton color="inherit">
            <Badge badgeContent={3} color="error">
              <NotificationsIcon />
            </Badge>
          </IconButton>
          <IconButton color="inherit" onClick={handleMoreMenu} sx={{ ml: 1 }}>
            <MoreVertIcon />
          </IconButton>
          {/* Menu khi nhấn nút 3 chấm */}
          <Menu
            anchorEl={moreAnchorEl}
            open={Boolean(moreAnchorEl)}
            onClose={handleMoreClose}
            anchorOrigin={{ vertical: "bottom", horizontal: "right" }}
            transformOrigin={{ vertical: "top", horizontal: "right" }}
            PaperProps={{
              sx: {
                mt: 1,
                minWidth: 220,
                borderRadius: 2,
                boxShadow: "0 4px 20px rgba(0,0,0,0.1)",
              },
            }}
          >
            <MenuItem
              onClick={() => {
                handleMoreClose();
                handleSyncEmails();
              }}
            >
              <ListItemIcon>
                <SyncIcon fontSize="small" />
              </ListItemIcon>
              <ListItemText>Đồng bộ email ngay</ListItemText>
            </MenuItem>

            <MenuItem
              onClick={() => {
                handleMoreClose();
                navigate("/settings");
              }}
            >
              <ListItemIcon>
                <SettingsIcon fontSize="small" />
              </ListItemIcon>
              <ListItemText>Cài đặt</ListItemText>
            </MenuItem>

            <MenuItem
              onClick={() => {
                handleMoreClose();
                navigate("/labels");
              }}
            >
              <ListItemIcon>
                <LabelIcon fontSize="small" />
              </ListItemIcon>
              <ListItemText>Quản lý nhãn (Tags)</ListItemText>
            </MenuItem>

            <MenuItem
              onClick={() => {
                handleMoreClose();
                navigate("/filters");
              }}
            >
              <ListItemIcon>
                <FilterListIcon fontSize="small" />
              </ListItemIcon>
              <ListItemText>Bộ lọc & Chặn</ListItemText>
            </MenuItem>

            <Divider />

            <MenuItem
              onClick={() => {
                handleMoreClose();
                window.open("https://help.mailapp.com", "_blank");
              }}
            >
              <ListItemIcon>
                <HelpOutlineIcon fontSize="small" />
              </ListItemIcon>
              <ListItemText>Trợ giúp</ListItemText>
            </MenuItem>

            <MenuItem
              onClick={() => {
                handleMoreClose();
                window.open("https://forms.gle/your-feedback-form", "_blank");
              }}
            >
              <ListItemIcon>
                <FeedbackIcon fontSize="small" />
              </ListItemIcon>
              <ListItemText>Gửi phản hồi</ListItemText>
            </MenuItem>

            <MenuItem
              onClick={() => {
                handleMoreClose();
                navigate("/about");
              }}
            >
              <ListItemIcon>
                <InfoIcon fontSize="small" />
              </ListItemIcon>
              <ListItemText>Giới thiệu</ListItemText>
            </MenuItem>

            <Divider />

            <MenuItem onClick={handleLogout} sx={{ color: "#dc2626" }}>
              <ListItemIcon>
                <LogoutIcon fontSize="small" sx={{ color: "#dc2626" }} />
              </ListItemIcon>
              <ListItemText>Đăng xuất</ListItemText>
            </MenuItem>
          </Menu>
          <IconButton onClick={handleMenu} sx={{ p: 0 }}>
          </IconButton>
        </Box>

        {/* Menu người dùng */}
        <Menu
          anchorEl={anchorEl}
          open={open}
          onClose={handleClose}
          anchorOrigin={{ vertical: "top", horizontal: "right" }}
          transformOrigin={{ vertical: "top", horizontal: "right" }}
        >
          <MenuItem onClick={handleClose}>
            Profile: {username || "User"}
          </MenuItem>
          <MenuItem onClick={handleClose}>My account</MenuItem>
          <MenuItem onClick={handleLogout}>Logout</MenuItem>
        </Menu>
      </MuiToolbar>
    </AppBar>
  );
};

export default Toolbar;
