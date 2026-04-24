import React from "react";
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

const TemplateDialog = ({
  open,
  onClose,
  templateData,
  setTemplateData,
  handleTemplateInputChange,
  handleEditorChange,
  dialogEditorRef,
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
  handleCreateTemplate,
  templateStatus,
}) => {
  return (
    <Dialog open={open} onClose={onClose}>
      <DialogTitle>Tạo mẫu email mới</DialogTitle>
      <DialogContent>
        <TextField
          fullWidth
          label="Tên mẫu"
          name="templateName"
          value={templateData.templateName}
          onChange={handleTemplateInputChange}
          sx={{ mb: 2, mt: 1 }}
        />
        <TextField
          fullWidth
          label="Chủ đề"
          name="subject"
          value={templateData.subject}
          onChange={handleTemplateInputChange}
          sx={{ mb: 2 }}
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
          isDialog={true}
        />
        <Box
          ref={dialogEditorRef}
          contentEditable
          onInput={(e) => handleEditorChange(e, true)}
          sx={{
            border: "1px solid #ccc",
            minHeight: "300px",
            padding: "8px",
            fontFamily: selectedFont,
            fontSize: selectedFontSize,
            color: selectedColor,
            backgroundColor: selectedBgColor,
            overflowY: "auto",
            borderRadius: "4px",
            "&:focus": {
              outline: "none",
              borderColor: "#1976d2",
              boxShadow: "0 0 5px rgba(25, 118, 210, 0.3)",
            },
          }}
        />
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Hủy</Button>
        <Button
          onClick={handleCreateTemplate}
          variant="contained"
          disabled={templateStatus === "loading"}
        >
          {templateStatus === "loading" ? "Đang tạo..." : "Tạo mẫu"}
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default TemplateDialog;