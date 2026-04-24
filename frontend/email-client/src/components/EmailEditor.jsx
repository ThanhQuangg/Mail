import React from "react";
import {
  Box,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Button,
} from "@mui/material";
import EditorToolbar from "./EditorToolbar";

const EmailEditor = ({
  editorRef,
  handleEditorChange,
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
  signatures,
  selectedSignature,
  handleSignatureChange,
  handleOpenSignatureDialog,
}) => {
  return (
    <>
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
      />
      <Box
        ref={editorRef}
        contentEditable
        onInput={(e) => handleEditorChange(e, false)}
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
          "& img": {
            display: "block",
            maxWidth: "40%",
            height: "50px",
            verticalAlign: "middle",
          },
        }}
      />
      <Box sx={{ display: "flex", alignItems: "center", gap: 2, mt: 2, mb: 2 }}>
        <FormControl fullWidth>
          <InputLabel>Chọn chữ ký</InputLabel>
          <Select
            value={selectedSignature}
            onChange={handleSignatureChange}
            label="Chọn chữ ký"
          >
            <MenuItem value="">
              <em>Không chọn chữ ký</em>
            </MenuItem>
            {signatures.map((signature) => (
              <MenuItem key={signature.id} value={signature.id}>
                {signature.signatureName}
              </MenuItem>
            ))}
          </Select>
        </FormControl>
        <Button
          variant="outlined"
          onClick={handleOpenSignatureDialog}
          sx={{ whiteSpace: "nowrap" }}
        >
          Tạo chữ ký mới
        </Button>
      </Box>
    </>
  );
};

export default EmailEditor;