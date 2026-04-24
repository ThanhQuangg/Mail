import React, { useRef } from "react";
import { useDispatch, useSelector } from "react-redux";
import { createSignatureWithImageThunk } from "../features/email/emailsSlice";
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Button,
  Box,
} from "@mui/material";
import EditorToolbar from "./EditorToolbar";
import { toast } from "react-toastify";

const SignatureDialog = ({
  open,
  onClose,
  signatureData,
  setSignatureData,
  handleSignatureInputChange,
  handleEditorChange,
  signatureEditorRef,
  applyFormatting,
  handleFontChange,
  handleFontSizeChange,
  handleColorChange,
  handleBgColorChange,
  handleInsertLink,
  handleInsertImage,
  selectedFont,
  selectedFontSize,
  selectedColor,
  selectedBgColor,
}) => {
  const dispatch = useDispatch();
  const fileInputRef = useRef(null);

  const signatureStatus = useSelector((state) => state.emails.status);

  /* ================= IMAGE ================= */

  const handleImageChange = (event) => {
    const file = event.target.files[0];
    if (!file) return;

    setSignatureData((prev) => ({
      ...prev,
      signatureImage: file,
    }));
  };

  /* ================= SUBMIT ================= */

  const handleCreateSignature = async () => {
    const content = signatureEditorRef.current?.innerHTML;

    if (!signatureData.signatureName || !content) {
      toast.error("Vui lòng nhập tên và nội dung chữ ký");
      return;
    }

    try {
      await dispatch(
        createSignatureWithImageThunk({
          signatureData: {
            signatureName: signatureData.signatureName,
            signatureContent: content,
            signatureImage: signatureData.signatureImage,
          },
        })
      ).unwrap();

      toast.success("Tạo chữ ký thành công 🎉");
      onClose();

      // reset form (optional)
      setSignatureData({
        signatureName: "",
        signatureImage: null,
      });
    } catch (err) {
      console.error("Create signature error:", err);
      // Xử lý error message từ backend
      let errorMsg = "Không thể tạo chữ ký";

      if (typeof err === "string") {
        errorMsg = err;
      } else if (err?.message) {
        errorMsg = err.message;
      } else if (err?.response?.data?.message) {
        errorMsg = err.response.data.message;
      }

      toast.error(errorMsg);
    }
  };

  /* ================= RENDER ================= */

  return (
    <Dialog open={open} onClose={onClose} maxWidth="md" fullWidth>
      <DialogTitle>Tạo chữ ký mới</DialogTitle>

      <DialogContent>
        <TextField
          fullWidth
          label="Tên chữ ký"
          name="signatureName"
          value={signatureData.signatureName}
          onChange={handleSignatureInputChange}
          sx={{ mb: 2, mt: 1 }}
        />

        <input
          ref={fileInputRef}
          type="file"
          accept="image/*"
          onChange={handleImageChange}
          style={{ marginBottom: 16 }}
        />

        <EditorToolbar
          applyFormatting={applyFormatting}
          handleFontChange={handleFontChange}
          handleFontSizeChange={handleFontSizeChange}
          handleColorChange={handleColorChange}
          handleBgColorChange={handleBgColorChange}
          handleInsertLink={handleInsertLink}
          handleInsertImage={handleInsertImage}
          selectedFont={selectedFont}
          selectedFontSize={selectedFontSize}
          selectedColor={selectedColor}
          selectedBgColor={selectedBgColor}
          isSignature
        />

        <Box
          ref={signatureEditorRef}
          contentEditable
          onInput={(e) => handleEditorChange(e, false, true)}
          sx={{
            border: "1px solid #ccc",
            minHeight: 160,
            padding: 1,
            mt: 1,
            fontFamily: selectedFont,
            fontSize: selectedFontSize,
            color: selectedColor,
            backgroundColor: selectedBgColor,
            borderRadius: 1,
            overflowY: "auto",
            "&:focus": {
              outline: "none",
              borderColor: "#1976d2",
            },
          }}
        />
      </DialogContent>

      <DialogActions>
        <Button onClick={onClose}>Hủy</Button>
        <Button
          onClick={handleCreateSignature}
          variant="contained"
          disabled={signatureStatus === "loading"}
        >
          {signatureStatus === "loading" ? "Đang tạo..." : "Tạo chữ ký"}
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default SignatureDialog;
