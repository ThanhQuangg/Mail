import React, { useState } from "react";
import {
  Box,
  TextField,
  Button,
  Typography,
  Divider,
  IconButton,
  Alert,
} from "@mui/material";
import { useNavigate } from "react-router-dom";
import { loginApi } from "../../utils/API/authApi";
import GoogleIcon from "@mui/icons-material/Google";
import FacebookIcon from "@mui/icons-material/Facebook";
import TwitterIcon from "@mui/icons-material/Twitter";
import AppleIcon from "@mui/icons-material/Apple";

const Login = () => {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    identifier: "",
    password: "",
  });
  const [error, setError] = useState(null);
  const [showPasswordField, setShowPasswordField] = useState(false);

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleIdentifierSubmit = (e) => {
    e.preventDefault();
    if (formData.identifier) {
      setShowPasswordField(true);
    }
  };

  const handleLogin = async (e) => {
    e.preventDefault();
    setError(null);

    try {
      await loginApi(formData); // ⭐ cookie sẽ được set
      navigate("/inbox");
    } catch (err) {
      setError("Đăng nhập thất bại");
    }
  };

  return (
    <Box
      sx={{
        display: "flex",
        justifyContent: "center",
        alignItems: "center",
        minHeight: "100vh",
        bgcolor: "#f5f5f5",
        p: 2,
      }}
    >
      <Box
        sx={{
          width: "100%",
          maxWidth: 400,
          p: 3,
          bgcolor: "white",
          borderRadius: 2,
          boxShadow: 3,
        }}
      >
        <Typography variant="h5" gutterBottom>
          Đăng nhập
        </Typography>

        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        {!showPasswordField ? (
          <form onSubmit={handleIdentifierSubmit}>
            <TextField
              label="Địa chỉ email hoặc số điện thoại"
              name="identifier"
              value={formData.identifier}
              onChange={handleChange}
              fullWidth
              sx={{ mb: 2 }}
              required
            />
            <Button type="submit" variant="contained" fullWidth>
              Tiếp theo
            </Button>
          </form>
        ) : (
          <form onSubmit={handleLogin}>
            <TextField
              label="Mật khẩu"
              name="password"
              type="password"
              value={formData.password}
              onChange={handleChange}
              fullWidth
              sx={{ mb: 2 }}
              required
            />
            <Button type="submit" variant="contained" fullWidth>
              Đăng nhập
            </Button>
          </form>
        )}

        <Divider sx={{ my: 2 }}>Đăng nhập bằng</Divider>

        <Box sx={{ display: "flex", justifyContent: "space-around" }}>
          <IconButton><AppleIcon /></IconButton>
          <IconButton><GoogleIcon /></IconButton>
          <IconButton><FacebookIcon /></IconButton>
          <IconButton><TwitterIcon /></IconButton>
        </Box>
      </Box>
    </Box>
  );
};

export default Login;
