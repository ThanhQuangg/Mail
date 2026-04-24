import React, { useState, useEffect, useRef } from "react";
import { useDispatch, useSelector } from "react-redux";
import {
  Box,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Button,
  TextField,
  Typography,
  Alert,
  CircularProgress,
  Paper,
  Divider,
  Chip,
} from "@mui/material";
import { DateTimePicker } from "@mui/x-date-pickers/DateTimePicker";
import { AdapterDateFns } from "@mui/x-date-pickers/AdapterDateFns";
import { LocalizationProvider } from "@mui/x-date-pickers/LocalizationProvider";
import { toast } from "react-toastify";
import {
  sendEmailToGroupThunk,
  scheduleEmailThunk,
  clearScheduleStatus,
} from "../features/email/emailsSlice";
import { fetchMyUserGroups } from "../features/userGroups/userGroupsSlice";
import CreateGroupForm from "./CreateGroupForm";
import EmailEditor from "./EmailEditor";
import { formatInTimeZone } from "date-fns-tz";

const GroupEmailSender = ({ onCancel }) => {
  const dispatch = useDispatch();
  const [showCreateGroup, setShowCreateGroup] = useState(false);

  // Redux state
  const userGroupsState = useSelector((state) => state.userGroups);
  const userGroups = userGroupsState?.userGroups ?? [];
  const userGroupsStatus = userGroupsState?.status;
  const userGroupsError = userGroupsState?.error;

  const emailsState = useSelector((state) => state.emails);
  const sendGroupEmailStatus = emailsState?.sendGroupEmailStatus;
  const sendGroupEmailError = emailsState?.sendGroupEmailError;
  const signatures = emailsState?.signatures ?? [];
  const scheduleStatus = emailsState?.scheduleStatus;
  const scheduleError = emailsState?.scheduleError;

  // Form state
  const [formData, setFormData] = useState({
    groupId: "",
    subject: "",
    body: "",
    signatureId: "",
    scheduledAt: null,
    attachments: [],
  });
  const [originalBody, setOriginalBody] = useState("");
  const [selectedFont, setSelectedFont] = useState("Arial");
  const [selectedFontSize, setSelectedFontSize] = useState("12pt");
  const [selectedColor, setSelectedColor] = useState("#000000");
  const [selectedBgColor, setSelectedBgColor] = useState("#ffffff");

  const editorRef = useRef(null);
  const fileInputRef = useRef(null);

  useEffect(() => {
    dispatch(fetchMyUserGroups());
  }, [dispatch]);

  // Xử lý lỗi và trạng thái hẹn lịch
  useEffect(() => {
    if (scheduleError) {
      toast.error(`Không thể lên lịch gửi email: ${scheduleError}`);
      dispatch(clearScheduleStatus());
    }
    if (scheduleStatus === "succeeded") {
      toast.success("Email đã được lên lịch gửi thành công!");
      dispatch(clearScheduleStatus());
      onCancel();
    }
  }, [scheduleStatus, scheduleError, dispatch, onCancel]);

  // Hàm loại bỏ chữ ký mặc định
  const removeDefaultSignature = (content) => {
    if (!content) return "";
    const regex =
      /(?:<br\s*\/?>\s*|\n|\r\n|\r)*Cheers,\s*(?:<br\s*\/?>\s*|\n|\r\n|\r)*John\s*(?:<br\s*\/?>\s*|\n|\r\n|\r)*$/gi;
    let cleanedContent = content.replace(regex, "").trim();
    const div = document.createElement("div");
    div.innerHTML = cleanedContent;
    if ((div.textContent || div.innerText).includes("Cheers, John")) {
      cleanedContent = cleanedContent.replace(/Cheers,\s*John/gi, "").trim();
    }
    return cleanedContent;
  };

  // Đồng bộ editor với formData.body
  useEffect(() => {
    if (editorRef.current && formData.body !== editorRef.current.innerHTML) {
      const signature = signatures.find((s) => s.id === formData.signatureId);
      const signatureContent = signature
        ? `<br><br>${signature.signatureContent}`
        : "";
      const currentContent = editorRef.current.innerHTML;
      const contentWithoutSignature = signature
        ? currentContent.replace(signatureContent, "")
        : currentContent;
      const cleanedContent = removeDefaultSignature(contentWithoutSignature);

      if (formData.body !== cleanedContent) {
        const updatedContent = signature
          ? `${formData.body}${signatureContent}`
          : formData.body;
        editorRef.current.innerHTML = updatedContent || "";
      }
    }
  }, [formData.body, formData.signatureId, signatures]);

  // Handlers
  const handleGroupChange = (e) =>
    setFormData({ ...formData, groupId: e.target.value });

  const handleSignatureChange = (e) => {
    const signatureId = e.target.value;
    const cleanedBody = removeDefaultSignature(originalBody);
    const signature = signatures.find((s) => s.id === signatureId);
    const updatedBody = signature
      ? `${cleanedBody}<br><br>${signature.signatureContent}`
      : cleanedBody;
    setFormData({ ...formData, signatureId, body: cleanedBody });
    setOriginalBody(cleanedBody);
    if (editorRef.current) editorRef.current.innerHTML = updatedBody;
  };

  const handleFileChange = (e) => {
    const files = Array.from(e.target.files);
    if (!files.length) return;
    setFormData((prev) => ({
      ...prev,
      attachments: [...prev.attachments, ...files],
    }));
    if (fileInputRef.current) fileInputRef.current.value = null;
  };

  const handleRemoveFile = (index) => {
    setFormData((prev) => ({
      ...prev,
      attachments: prev.attachments.filter((_, i) => i !== index),
    }));
  };

  // Editor formatting
  const getCaretPosition = (element) => {
    const selection = window.getSelection();
    if (selection.rangeCount === 0) return null;
    const range = selection.getRangeAt(0);
    const preCaretRange = range.cloneRange();
    preCaretRange.selectNodeContents(element);
    preCaretRange.setEnd(range.endContainer, range.endOffset);
    return {
      container: range.endContainer,
      offset: range.endOffset,
      characterOffset: preCaretRange.toString().length,
    };
  };

  const setCaretPosition = (element, position) => {
    if (!position) return;
    const selection = window.getSelection();
    let charCount = 0;
    let found = false;
    const treeWalker = document.createTreeWalker(
      element,
      NodeFilter.SHOW_TEXT,
      null,
      false
    );
    let node;
    while ((node = treeWalker.nextNode()) && !found) {
      const nodeLength = node.length;
      if (charCount + nodeLength >= position.characterOffset) {
        const offset = position.characterOffset - charCount;
        const range = document.createRange();
        range.setStart(node, Math.min(offset, nodeLength));
        range.setEnd(node, Math.min(offset, nodeLength));
        selection.removeAllRanges();
        selection.addRange(range);
        found = true;
      }
      charCount += nodeLength;
    }
    if (!found) {
      const range = document.createRange();
      range.selectNodeContents(element);
      range.collapse(false);
      selection.removeAllRanges();
      selection.addRange(range);
    }
  };

  const wrapSelectionInSpan = (editor, styles) => {
    const selection = window.getSelection();
    if (selection.rangeCount === 0) return;
    const range = selection.getRangeAt(0);
    const span = document.createElement("span");
    Object.assign(span.style, styles);
    if (range.toString().length > 0) {
      range.surroundContents(span);
    } else {
      range.insertNode(span);
      range.setStart(span, 0);
      range.setEnd(span, 0);
      selection.removeAllRanges();
      selection.addRange(range);
    }
  };

  const applyFormatting = (command, value) => {
    const editor = editorRef.current;
    if (!editor) return;
    editor.focus();
    const position = getCaretPosition(editor);
    if (command === "fontSize") {
      wrapSelectionInSpan(editor, { fontSize: value });
      setSelectedFontSize(value);
      editor.style.fontSize = value;
    } else if (command === "fontName") {
      document.execCommand(command, false, value);
      setSelectedFont(value);
      editor.style.fontFamily = value;
    } else if (command === "foreColor") {
      document.execCommand(command, false, value);
      setSelectedColor(value);
    } else if (command === "hiliteColor") {
      document.execCommand(command, false, value);
      setSelectedBgColor(value);
    } else {
      document.execCommand(command, false, value);
    }
    const updatedContent = editor.innerHTML;
    const signature = signatures.find((s) => s.id === formData.signatureId);
    const signatureContent = signature
      ? `<br><br>${signature.signatureContent}`
      : "";
    let contentWithoutSignature = signature
      ? updatedContent.replace(signatureContent, "")
      : updatedContent;
    contentWithoutSignature = removeDefaultSignature(contentWithoutSignature);
    setOriginalBody(contentWithoutSignature);
    setFormData((prev) => ({ ...prev, body: contentWithoutSignature }));
    setCaretPosition(editor, position);
  };

  const handleEditorChange = () => {
    const editor = editorRef.current;
    if (!editor) return;
    const position = getCaretPosition(editor);
    let updatedContent = editor.innerHTML;
    const signature = signatures.find((s) => s.id === formData.signatureId);
    const signatureContent = signature
      ? `<br><br>${signature.signatureContent}`
      : "";
    updatedContent = signature
      ? updatedContent.replace(signatureContent, "")
      : updatedContent;
    updatedContent = removeDefaultSignature(updatedContent);
    setOriginalBody(updatedContent);
    setFormData((prev) => ({ ...prev, body: updatedContent }));
    setCaretPosition(editor, position);
  };

  // Validate form chung
  const validateForm = () => {
    if (!formData.groupId) {
      toast.error("Vui lòng chọn một nhóm!");
      return false;
    }
    if (!formData.subject) {
      toast.error("Vui lòng nhập tiêu đề email!");
      return false;
    }
    if (!formData.body) {
      toast.error("Vui lòng nhập nội dung email!");
      return false;
    }
    return true;
  };

  // Build final body với signature
  const buildFinalBody = () => {
    let cleanedBody = removeDefaultSignature(formData.body);
    const signature = signatures.find((s) => s.id === formData.signatureId);
    return signature
      ? `${cleanedBody}<br><br>${signature.signatureContent}`
      : cleanedBody;
  };

  // Gửi ngay
  const handleSendGroupEmail = async () => {
    if (!validateForm()) return;
    const emailDTO = {
      senderEmail: localStorage.getItem("email"),
      subject: formData.subject,
      body: buildFinalBody(),
      folder: "SENT",
      signatureId: formData.signatureId ? parseInt(formData.signatureId) : null,
    };
    try {
      await dispatch(
        sendEmailToGroupThunk({ groupId: formData.groupId, emailDTO })
      ).unwrap();
      toast.success("Email đã được gửi đến nhóm thành công!");
      onCancel();
    } catch (error) {
      toast.error(`Không thể gửi email: ${error}`);
    }
  };

  // Hẹn lịch
  const handleScheduleGroupEmail = async () => {
    if (!validateForm()) return;
    if (!formData.scheduledAt) {
      toast.error("Vui lòng chọn thời gian hẹn lịch.");
      return;
    }
    if (formData.scheduledAt <= new Date()) {
      toast.error("Thời gian hẹn lịch phải là tương lai.");
      return;
    }

    const senderEmail = localStorage.getItem("email");
    if (!senderEmail || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(senderEmail)) {
      toast.error("Email người gửi không hợp lệ. Vui lòng đăng nhập lại.");
      onCancel();
      return;
    }

    const scheduledAtFormatted = formatInTimeZone(
      formData.scheduledAt,
      "Asia/Ho_Chi_Minh",
      "yyyy-MM-dd'T'HH:mm:ss.SSSXXX"
    );

    const emailDTO = {
      senderEmail,
      subject: formData.subject,
      body: buildFinalBody(),
      folder: "DRAFTS",
      isStarred: false,
      isDeleted: false,
      isSpam: false,
      signatureId: formData.signatureId ? parseInt(formData.signatureId) : null,
      storageUsage: 500,
      scheduledAt: scheduledAtFormatted,
      groupId: parseInt(formData.groupId),
    };

    try {
      await dispatch(scheduleEmailThunk(emailDTO)).unwrap();
      toast.success("Email đã được lên lịch gửi thành công!");
      onCancel();
    } catch (error) {
      toast.error(`Không thể lên lịch email: ${error}`);
    }
  };

  const handleCreateGroupSuccess = () => {
    setShowCreateGroup(false);
    dispatch(fetchMyUserGroups());
  };

  const isSending =
    sendGroupEmailStatus === "loading" || scheduleStatus === "loading";

  return (
    <LocalizationProvider dateAdapter={AdapterDateFns}>
      <Box sx={{ width: "100%", mx: "auto" }}>
        {showCreateGroup ? (
          <CreateGroupForm
            onSuccess={handleCreateGroupSuccess}
            onCancel={() => setShowCreateGroup(false)}
          />
        ) : (
          <Paper elevation={3} sx={{ p: 3, borderRadius: 2 }}>
            {/* Header */}
            <Box
              sx={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                mb: 2,
              }}
            >
              <Typography variant="h6" sx={{ fontWeight: "bold" }}>
                Gửi Email Đến Nhóm
              </Typography>
              <Button
                variant="outlined"
                color="secondary"
                size="small"
                onClick={() => setShowCreateGroup(true)}
              >
                + Tạo Nhóm Mới
              </Button>
            </Box>

            <Divider sx={{ mb: 2 }} />

            {/* Alerts */}
            {userGroupsStatus === "failed" && (
              <Alert severity="error" sx={{ mb: 2 }}>
                {userGroupsError}
              </Alert>
            )}
            {sendGroupEmailStatus === "failed" && (
              <Alert severity="error" sx={{ mb: 2 }}>
                {sendGroupEmailError}
              </Alert>
            )}
            {scheduleStatus === "failed" && (
              <Alert severity="error" sx={{ mb: 2 }}>
                {scheduleError}
              </Alert>
            )}

            {/* Loading */}
            {userGroupsStatus === "loading" && (
              <Box sx={{ display: "flex", justifyContent: "center", my: 3 }}>
                <CircularProgress />
              </Box>
            )}

            {/* Form - hiện sau khi load xong */}
            {userGroupsStatus !== "loading" && (
              <>
                {/* Chọn nhóm */}
                <FormControl fullWidth sx={{ mb: 2 }}>
                  <InputLabel>Chọn Nhóm *</InputLabel>
                  <Select
                    value={formData.groupId}
                    onChange={handleGroupChange}
                    label="Chọn Nhóm *"
                  >
                    <MenuItem value="">
                      <em>-- Chọn nhóm --</em>
                    </MenuItem>
                    {userGroups.map((group) => (
                      <MenuItem key={group.groupId} value={group.groupId}>
                        {group.groupName}
                      </MenuItem>
                    ))}
                  </Select>
                </FormControl>

                {/* Tiêu đề */}
                <TextField
                  label="Tiêu đề *"
                  value={formData.subject}
                  onChange={(e) =>
                    setFormData({ ...formData, subject: e.target.value })
                  }
                  fullWidth
                  sx={{ mb: 2 }}
                />

                {/* Hẹn lịch */}
                <DateTimePicker
                  label="Hẹn lịch gửi (tùy chọn)"
                  value={formData.scheduledAt}
                  onChange={(val) =>
                    setFormData({ ...formData, scheduledAt: val })
                  }
                  renderInput={(params) => (
                    <TextField {...params} fullWidth sx={{ mb: 2 }} />
                  )}
                  minDateTime={new Date()}
                />

                {/* File đính kèm */}
                <Box sx={{ mb: 2 }}>
                  <Button
                    variant="outlined"
                    component="label"
                    size="small"
                    sx={{ textTransform: "none" }}
                  >
                    Thêm file đính kèm
                    <input
                      type="file"
                      hidden
                      multiple
                      ref={fileInputRef}
                      onChange={handleFileChange}
                      accept="*/*"
                    />
                  </Button>
                  {formData.attachments.length > 0 && (
                    <Box
                      sx={{ mt: 1, display: "flex", flexWrap: "wrap", gap: 1 }}
                    >
                      {formData.attachments.map((file, index) => (
                        <Chip
                          key={index}
                          label={file.name}
                          onDelete={() => handleRemoveFile(index)}
                          size="small"
                          sx={{ maxWidth: 200 }}
                        />
                      ))}
                    </Box>
                  )}
                </Box>

                {/* Editor nội dung */}
                <EmailEditor
                  editorRef={editorRef}
                  handleEditorChange={handleEditorChange}
                  applyFormatting={applyFormatting}
                  handleFontChange={(e) =>
                    applyFormatting("fontName", e.target.value)
                  }
                  handleFontSizeChange={(e) =>
                    applyFormatting("fontSize", e.target.value)
                  }
                  handleColorChange={(e) =>
                    applyFormatting("foreColor", e.target.value)
                  }
                  handleBgColorChange={(e) =>
                    applyFormatting("hiliteColor", e.target.value)
                  }
                  handleInsertLink={() => {
                    const url = prompt("Nhập URL:", "https://");
                    if (url) applyFormatting("createLink", url);
                  }}
                  handleInsertImage={() => {
                    const url = prompt("Nhập URL hình ảnh:", "https://");
                    if (url) applyFormatting("insertImage", url);
                  }}
                  selectedFont={selectedFont}
                  selectedFontSize={selectedFontSize}
                  selectedColor={selectedColor}
                  selectedBgColor={selectedBgColor}
                  signatures={signatures}
                  selectedSignature={formData.signatureId}
                  handleSignatureChange={handleSignatureChange}
                />

                {/* Action buttons */}
                <Box
                  sx={{
                    display: "flex",
                    justifyContent: "flex-end",
                    gap: 2,
                    mt: 3,
                  }}
                >
                  <Button
                    variant="outlined"
                    onClick={onCancel}
                    disabled={isSending}
                    sx={{ textTransform: "none" }}
                  >
                    Hủy
                  </Button>
                  <Button
                    variant="contained"
                    color="secondary"
                    onClick={handleScheduleGroupEmail}
                    disabled={isSending || !formData.scheduledAt}
                    sx={{ textTransform: "none" }}
                  >
                    {scheduleStatus === "loading" ? (
                      <CircularProgress size={20} />
                    ) : (
                      "Lên lịch gửi"
                    )}
                  </Button>
                  <Button
                    variant="contained"
                    color="primary"
                    onClick={handleSendGroupEmail}
                    disabled={isSending}
                    sx={{ textTransform: "none" }}
                  >
                    {sendGroupEmailStatus === "loading" ? (
                      <CircularProgress size={20} />
                    ) : (
                      "Gửi ngay"
                    )}
                  </Button>
                </Box>
              </>
            )}
          </Paper>
        )}
      </Box>
    </LocalizationProvider>
  );
};

export default GroupEmailSender;
