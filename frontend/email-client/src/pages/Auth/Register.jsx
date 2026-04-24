// pages/Register.jsx
import React, { useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { Box, TextField, Button, Typography, CircularProgress, Alert } from '@mui/material';
import { createUserAsync } from '../../features/users/usersSlice'; 

const Register = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { status, error } = useSelector((state) => state.users); // Lấy từ users slice

  const [formData, setFormData] = useState({
    username: '',
    email: '',
    password: '',
    alternateEmail: '',
    smtpPassword: '',
  });

  const [formErrors, setFormErrors] = useState({});

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
    setFormErrors((prev) => ({
      ...prev,
      [name]: '',
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const errors = {};
    if (!formData.username) errors.username = 'Username là bắt buộc';
    if (!formData.email) errors.email = 'Email là bắt buộc';
    else if (!/\S+@\S+\.\S+/.test(formData.email)) errors.email = 'Email không hợp lệ';
    if (!formData.password) errors.password = 'Mật khẩu là bắt buộc';
    else if (formData.password.length < 3) errors.password = 'Mật khẩu phải dài ít nhất 3 ký tự';

    if (Object.keys(errors).length > 0) {
      setFormErrors(errors);
      return;
    }

    const usersDTO = {
      username: formData.username,
      email: formData.email,
      password: formData.password,
      alternateEmail: formData.alternateEmail || null,
      smtpPassword: formData.password,
      role: 'USER',
      active: true,
      emailVerified: false,
    };

    try {
      const resultAction = await dispatch(createUserAsync(usersDTO)).unwrap();
      console.log('User created successfully:', resultAction);
      navigate('/login');
    } catch (err) {
      console.error('Failed to create user:', err);
    }
  };

  return (
    <Box
      sx={{
        maxWidth: 400,
        mx: 'auto',
        mt: 8,
        p: 3,
        boxShadow: 3,
        borderRadius: 2,
        bgcolor: 'background.paper',
      }}
    >
      <Typography variant="h4" align="center" gutterBottom>
        Đăng ký tài khoản
      </Typography>

      {status === 'failed' && error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

      <form onSubmit={handleSubmit}>
        <TextField
          fullWidth
          label="Username"
          name="username"
          value={formData.username}
          onChange={handleChange}
          error={!!formErrors.username}
          helperText={formErrors.username}
          margin="normal"
        />
        <TextField
          fullWidth
          label="Email"
          name="email"
          type="email"
          value={formData.email}
          onChange={handleChange}
          error={!!formErrors.email}
          helperText={formErrors.email}
          margin="normal"
        />
        <TextField
          fullWidth
          label="Mật khẩu"
          name="password"
          type="password"
          value={formData.password}
          onChange={handleChange}
          error={!!formErrors.password}
          helperText={formErrors.password}
          margin="normal"
        />
        <TextField
          fullWidth
          label="Email thay thế (tùy chọn)"
          name="alternateEmail"
          type="email"
          value={formData.alternateEmail}
          onChange={handleChange}
          margin="normal"
        />

        <Button
          type="submit"
          variant="contained"
          color="primary"
          fullWidth
          sx={{ mt: 2 }}
          disabled={status === 'loading'}
        >
          {status === 'loading' ? <CircularProgress size={24} /> : 'Đăng ký'}
        </Button>
      </form>

      <Typography align="center" sx={{ mt: 2 }}>
        Đã có tài khoản?{' '}
        <Button color="primary" onClick={() => navigate('/login')}>
          Đăng nhập
        </Button>
      </Typography>
    </Box>
  );
};

export default Register;