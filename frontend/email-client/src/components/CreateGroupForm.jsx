import React, { useState, useEffect } from 'react';
import { useDispatch } from 'react-redux';
import { Box, TextField, Button, Typography, Chip, Autocomplete, CircularProgress, Alert, Input } from '@mui/material';
import { toast } from 'react-toastify';
import axios from 'axios';
import { URL } from '../utils/API/config';
import { createUserGroup } from '../utils/API/userGroupsApi';
import { addGroup } from '../features/groupMembers/groupMembersSlice';
import * as XLSX from 'xlsx'; 
import apiClient from "../utils/API/apiClient";

const CreateGroupForm = ({ onSuccess, onCancel }) => {
  const dispatch = useDispatch();
  const [groupName, setGroupName] = useState('');
  const [memberIds, setMemberIds] = useState([]);
  const [externalEmails, setExternalEmails] = useState([]);
  const [emailInput, setEmailInput] = useState('');
  const [availableUsers, setAvailableUsers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // Lấy danh sách người dùng từ API
  useEffect(() => {
    const fetchUsers = async () => {
      try {
        setLoading(true);
        setError(null);
        const response = await apiClient.get("/users", {
          headers: { Authorization: `Bearer ${localStorage.getItem('token')}` },
        });
        const users = Array.isArray(response.data.content) ? response.data.content : [];
        setAvailableUsers(users);
      } catch (error) {
        const errorMessage = error.response?.data?.message || 'Không thể tải danh sách người dùng!';
        setError(errorMessage);
        toast.error(errorMessage);
        setAvailableUsers([]);
      } finally {
        setLoading(false);
      }
    };
    fetchUsers();
  }, []);

  // Xử lý upload và đọc file Excel
  const handleFileUpload = (event) => {
    const file = event.target.files[0];
    if (!file || !['application/vnd.ms-excel', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'].includes(file.type)) {
      toast.error('Vui lòng chọn file Excel (.xls hoặc .xlsx)!');
      return;
    }

    const reader = new FileReader();
    reader.onload = (e) => {
      try {
        const data = new Uint8Array(e.target.result);
        const workbook = XLSX.read(data, { type: 'array' });
        const sheet = workbook.Sheets[workbook.SheetNames[0]];
        const jsonData = XLSX.utils.sheet_to_json(sheet);

        // Trích xuất email từ file Excel
        const emails = jsonData
          .map(row => row.email?.trim()) // Lấy cột email
          .filter(email => {
            const emailRegex = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/;
            return email && emailRegex.test(email) && !externalEmails.includes(email);
          });

        if (emails.length === 0) {
          toast.error('Không tìm thấy email hợp lệ trong file Excel!');
          return;
        }

        // Cập nhật externalEmails
        setExternalEmails([...new Set([...externalEmails, ...emails])]);
        toast.success(`Đã import ${emails.length} email từ file Excel!`);
      } catch (err) {
        toast.error('Lỗi khi đọc file Excel: ' + err.message);
      }
    };
    reader.onerror = () => {
      toast.error('Lỗi khi đọc file Excel!');
    };
    reader.readAsArrayBuffer(file);
  };

  // Thêm email bên ngoài
  const handleAddEmail = () => {
    const emailRegex = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/;
    if (emailInput && emailRegex.test(emailInput) && !externalEmails.includes(emailInput)) {
      setExternalEmails([...externalEmails, emailInput]);
      setEmailInput('');
    } else {
      toast.error('Email không hợp lệ hoặc đã tồn tại!');
    }
  };

  // Xóa email bên ngoài
  const handleRemoveEmail = (email) => {
    setExternalEmails(externalEmails.filter((e) => e !== email));
  };

  // Tạo nhóm
  const handleCreateGroup = async () => {
    if (!groupName) {
      toast.error('Vui lòng nhập tên nhóm!');
      return;
    }
    try {
      setLoading(true);
      setError(null);
      const userGroupsDTO = {
        groupName,
        memberIds,
        externalEmails,
      };
      const response = await createUserGroup(userGroupsDTO);
      dispatch(addGroup(response));
      toast.success('Tạo nhóm thành công!');
      onSuccess();
    } catch (error) {
      const errorMessage = error.response?.data?.message || 'Không thể tạo nhóm!';
      setError(errorMessage);
      toast.error(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box sx={{ p: 3, maxWidth: 600, mx: 'auto' }}>
      <Typography variant="h5" gutterBottom sx={{ fontWeight: 'bold' }}>
        Tạo Nhóm Mới
      </Typography>
      {loading && (
        <Box sx={{ display: 'flex', justifyContent: 'center', my: 2 }}>
          <CircularProgress />
        </Box>
      )}
      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}
      {!loading && (
        <>
          <TextField
            label="Tên Nhóm"
            value={groupName}
            onChange={(e) => setGroupName(e.target.value)}
            fullWidth
            sx={{ mb: 2 }}
            error={!!error && !groupName}
            helperText={!!error && !groupName ? 'Tên nhóm là bắt buộc' : ''}
          />
          {/* Thêm giao diện upload file Excel */}
          <Box sx={{ mb: 2 }}>
            <Typography variant="subtitle1">Import danh sách email từ Excel</Typography>
            <Input
              type="file"
              accept=".xls,.xlsx"
              onChange={handleFileUpload}
              sx={{ mb: 1 }}
            />
          </Box>
          <Autocomplete
            multiple
            options={availableUsers}
            getOptionLabel={(option) => `${option.username || 'Unknown'} (${option.email || 'No email'})`}
            onChange={(event, newValue) => setMemberIds(newValue.map((user) => user.userId))}
            renderInput={(params) => (
              <TextField {...params} label="Chọn Thành Viên Trong Hệ Thống" />
            )}
            sx={{ mb: 2 }}
            disabled={loading || !!error}
          />
          <Box sx={{ mb: 2 }}>
            <TextField
              label="Thêm Email Bên Ngoài"
              value={emailInput}
              onChange={(e) => setEmailInput(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && handleAddEmail()}
              fullWidth
              sx={{ mb: 1 }}
              disabled={loading}
            />
            <Button variant="outlined" onClick={handleAddEmail} disabled={loading}>
              Thêm Email
            </Button>
            <Box sx={{ mt: 1 }}>
              {externalEmails.map((email) => (
                <Chip
                  key={email}
                  label={email}
                  onDelete={() => handleRemoveEmail(email)}
                  sx={{ mr: 1, mb: 1 }}
                />
              ))}
            </Box>
          </Box>
          <Box sx={{ display: 'flex', justifyContent: 'flex-end', gap: 2 }}>
            <Button variant="outlined" onClick={onCancel} disabled={loading}>
              Hủy
            </Button>
            <Button
              variant="contained"
              color="primary"
              onClick={handleCreateGroup}
              disabled={loading}
            >
              Tạo Nhóm
            </Button>
          </Box>
        </>
      )}
    </Box>
  );
};

export default CreateGroupForm;