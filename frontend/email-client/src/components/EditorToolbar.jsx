import React from "react";
import {
  Box,
  IconButton,
  TextField,
  Select,
  MenuItem,
} from "@mui/material";
import FormatBoldIcon from "@mui/icons-material/FormatBold";
import FormatItalicIcon from "@mui/icons-material/FormatItalic";
import FormatUnderlinedIcon from "@mui/icons-material/FormatUnderlined";
import FormatAlignLeftIcon from "@mui/icons-material/FormatAlignLeft";
import FormatAlignCenterIcon from "@mui/icons-material/FormatAlignCenter";
import FormatAlignRightIcon from "@mui/icons-material/FormatAlignRight";
import FormatAlignJustifyIcon from "@mui/icons-material/FormatAlignJustify";
import FormatListBulletedIcon from "@mui/icons-material/FormatListBulleted";
import FormatListNumberedIcon from "@mui/icons-material/FormatListNumbered";
import LinkIcon from "@mui/icons-material/Link";
import ImageIcon from "@mui/icons-material/Image";
import FormatClearIcon from "@mui/icons-material/FormatClear";

const EditorToolbar = ({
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
  isDialog = false,
  isSignature = false,
}) => {
  return (
    <Box sx={{ display: "flex", gap: 1, mb: 1, alignItems: "center", flexWrap: "wrap" }}>
      <IconButton onClick={() => applyFormatting("bold", null, isDialog, isSignature)}>
        <FormatBoldIcon />
      </IconButton>
      <IconButton onClick={() => applyFormatting("italic", null, isDialog, isSignature)}>
        <FormatItalicIcon />
      </IconButton>
      <IconButton onClick={() => applyFormatting("underline", null, isDialog, isSignature)}>
        <FormatUnderlinedIcon />
      </IconButton>
      <IconButton onClick={() => applyFormatting("justifyLeft", null, isDialog, isSignature)}>
        <FormatAlignLeftIcon />
      </IconButton>
      <IconButton onClick={() => applyFormatting("justifyCenter", null, isDialog, isSignature)}>
        <FormatAlignCenterIcon />
      </IconButton>
      <IconButton onClick={() => applyFormatting("justifyRight", null, isDialog, isSignature)}>
        <FormatAlignRightIcon />
      </IconButton>
      <IconButton onClick={() => applyFormatting("justifyFull", null, isDialog, isSignature)}>
        <FormatAlignJustifyIcon />
      </IconButton>
      <IconButton onClick={() => applyFormatting("insertUnorderedList", null, isDialog, isSignature)}>
        <FormatListBulletedIcon />
      </IconButton>
      <IconButton onClick={() => applyFormatting("insertOrderedList", null, isDialog, isSignature)}>
        <FormatListNumberedIcon />
      </IconButton>
      <IconButton onClick={() => handleInsertLink(isDialog, isSignature)}>
        <LinkIcon />
      </IconButton>
      <IconButton onClick={() => handleInsertImage(isDialog, isSignature)}>
        <ImageIcon />
      </IconButton>
      <TextField
        type="color"
        value={selectedColor}
        onChange={(e) => handleColorChange(e, isDialog, isSignature)}
        size="small"
        sx={{ width: 60 }}
        InputProps={{ style: { padding: 0, height: 36 } }}
        label="Màu chữ"
      />
      <TextField
        type="color"
        value={selectedBgColor}
        onChange={(e) => handleBgColorChange(e, isDialog, isSignature)}
        size="small"
        sx={{ width: 60 }}
        InputProps={{ style: { padding: 0, height: 36 } }}
        label="Màu nền"
      />
      <Select
        value={selectedFont}
        onChange={(e) => handleFontChange(e, isDialog, isSignature)}
        size="small"
        sx={{ width: 150 }}
      >
        <MenuItem value="Arial">Arial</MenuItem>
        <MenuItem value="Times New Roman">Times New Roman</MenuItem>
        <MenuItem value="Courier New">Courier New</MenuItem>
        <MenuItem value="Georgia">Georgia</MenuItem>
        <MenuItem value="Verdana">Verdana</MenuItem>
      </Select>
      <Select
        value={selectedFontSize}
        onChange={(e) => handleFontSizeChange(e, isDialog, isSignature)}
        size="small"
        sx={{ width: 100 }}
      >
        <MenuItem value="8pt">8pt</MenuItem>
        <MenuItem value="10pt">10pt</MenuItem>
        <MenuItem value="12pt">12pt</MenuItem>
        <MenuItem value="14pt">14pt</MenuItem>
        <MenuItem value="16pt">16pt</MenuItem>
        <MenuItem value="18pt">18pt</MenuItem>
        <MenuItem value="24pt">24pt</MenuItem>
        <MenuItem value="36pt">36pt</MenuItem>
      </Select>
      <IconButton onClick={() => applyFormatting("removeFormat", null, isDialog, isSignature)}>
        <FormatClearIcon />
      </IconButton>
    </Box>
  );
};

export default EditorToolbar;