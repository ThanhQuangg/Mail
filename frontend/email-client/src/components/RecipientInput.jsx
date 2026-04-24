import React, { useEffect } from "react";
import {
  Box,
  Typography,
  TextField,
  Chip,
  IconButton,
  MenuItem,
} from "@mui/material";
import AddIcon from "@mui/icons-material/Add";
import { toast } from "react-toastify";

const RecipientInput = ({
  formData,
  setFormData,
  newRecipient,
  setNewRecipient,
  selectedTemplate,
}) => {
  const isValidEmail = (email) => {
    // Regex kiểm tra định dạng email hợp lệ
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
  };

  const handleAddRecipient = () => {
    if (selectedTemplate) {
      toast.info("Không thể thêm người nhận khi đã chọn mẫu email.");
      return;
    }

    const email = newRecipient.email.trim();

    if (!email) return; // Không thêm nếu rỗng

    if (!isValidEmail(email)) {
      toast.error("Địa chỉ email không hợp lệ!");
      return;
    }

    if (formData[newRecipient.type].includes(email)) {
      toast.info("Email này đã tồn tại trong danh sách.");
      return;
    }

    setFormData((prev) => ({
      ...prev,
      [newRecipient.type]: [...prev[newRecipient.type], email],
    }));

    setNewRecipient({ email: "", type: "to" });
  };

  const handleRemoveRecipient = (type, email) => {
    if (selectedTemplate) {
      toast.info("Không thể xóa người nhận khi đã chọn mẫu email.");
      return;
    }

    setFormData((prev) => ({
      ...prev,
      [type]: prev[type].filter((e) => e !== email),
    }));
  };

  // 🕒 Tự động thêm sau 1.5 giây nếu người dùng dừng nhập
  useEffect(() => {
    if (!newRecipient.email) return;
    const timeout = setTimeout(() => {
      handleAddRecipient();
    }, 1500);
    return () => clearTimeout(timeout);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [newRecipient.email]);

  return (
    <Box sx={{ mb: 3 }}>
      <Typography variant="subtitle1" gutterBottom>
        Người nhận
      </Typography>

      {!selectedTemplate && (
        <Box sx={{ display: "flex", gap: 2, mb: 2 }}>
          <TextField
            label="Email người nhận"
            value={newRecipient.email}
            onChange={(e) =>
              setNewRecipient({ ...newRecipient, email: e.target.value })
            }
            onKeyDown={(e) => {
              if (e.key === "Enter") {
                e.preventDefault();
                handleAddRecipient();
              }
            }}
            size="small"
            sx={{ flex: 1 }}
          />

          <TextField
            select
            label="Loại"
            value={newRecipient.type}
            onChange={(e) =>
              setNewRecipient({ ...newRecipient, type: e.target.value })
            }
            size="small"
            sx={{ width: 120 }}
          >
            <MenuItem value="to">TO</MenuItem>
            <MenuItem value="cc">CC</MenuItem>
            <MenuItem value="bcc">BCC</MenuItem>
          </TextField>

          <IconButton color="primary" onClick={handleAddRecipient}>
            <AddIcon />
          </IconButton>
        </Box>
      )}

      <Box sx={{ mb: 1 }}>
        <Typography variant="body2" color="text.secondary">
          TO:
        </Typography>
        {formData.to.map((email) => (
          <Chip
            key={email}
            label={email}
            onDelete={
              selectedTemplate
                ? undefined
                : () => handleRemoveRecipient("to", email)
            }
            sx={{ mr: 1, mb: 1 }}
          />
        ))}
      </Box>

      <Box sx={{ mb: 1 }}>
        <Typography variant="body2" color="text.secondary">
          CC:
        </Typography>
        {formData.cc.map((email) => (
          <Chip
            key={email}
            label={email}
            onDelete={
              selectedTemplate
                ? undefined
                : () => handleRemoveRecipient("cc", email)
            }
            sx={{ mr: 1, mb: 1 }}
          />
        ))}
      </Box>

      <Box sx={{ mb: 1 }}>
        <Typography variant="body2" color="text.secondary">
          BCC:
        </Typography>
        {formData.bcc.map((email) => (
          <Chip
            key={email}
            label={email}
            onDelete={
              selectedTemplate
                ? undefined
                : () => handleRemoveRecipient("bcc", email)
            }
            sx={{ mr: 1, mb: 1 }}
          />
        ))}
      </Box>
    </Box>
  );
};

export default RecipientInput;
