import React, { useState, useEffect, useRef } from "react";
import { useDispatch, useSelector } from "react-redux";
import {
  fetchEmailTemplates,
  createEmailTemplateThunk,
  clearTemplateStatus,
  fetchMyOfficeManager,
  clearManagerStatus,
  getMySignaturesThunk,
  createSignatureWithImageThunk,
  clearSignatureStatus,
  scheduleEmailThunk,
  clearScheduleStatus,
  sendEmailViaMIABThunk,
  setSelectedTemplate,
  clearSelectedTemplate,
} from "../features/email/emailsSlice";
import { createEmailRecipientAsync } from "../features/emailRecipients/emailRecipientsSlice";
import { useNavigate } from "react-router-dom";
import {
  Box,
  Typography,
  TextField,
  Button,
  Paper,
  Alert,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Tabs,
  Tab,
  Chip,
} from "@mui/material";
import { DateTimePicker } from "@mui/x-date-pickers/DateTimePicker";
import { AdapterDateFns } from "@mui/x-date-pickers/AdapterDateFns";
import { LocalizationProvider } from "@mui/x-date-pickers/LocalizationProvider";
import { toast } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";
import RecipientInput from "./RecipientInput";
import EmailEditor from "./EmailEditor";
import TemplateDialog from "./TemplateDialog";
import SignatureDialog from "./SignatureDialog";
import GroupEmailSender from "./GroupEmailSender";
import { formatInTimeZone } from "date-fns-tz";

const Compose = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();

  // const userId = localStorage.getItem("userId");
  // const token = localStorage.getItem("token");
  // const userRole = localStorage.getItem("role");
  // const isAdmin = userRole === "ADMIN";

  const {
    status: emailStatus,
    error: emailError,
    templates,
    signatures,
    signatureStatus,
    signatureError,
    officeManager,
    managerStatus,
    managerError,
    templateStatus,
    templateError,
    scheduleStatus,
    scheduleError,
    selectedTemplate,
  } = useSelector((state) => state.emails) || {
    status: "idle",
    error: null,
    templates: [],
    signatures: [],
    signatureStatus: "idle",
    signatureError: null,
    officeManager: null,
    managerStatus: "idle",
    managerError: null,
    templateStatus: "idle",
    templateError: null,
    scheduleStatus: "idle",
    scheduleError: null,
    selectedTemplate: "",
  };

  const { status: recipientStatus, error: recipientError } = useSelector(
    (state) => state.emailRecipients
  ) || {
    status: "idle",
    error: null,
  };

  const [formData, setFormData] = useState({
    to: [],
    cc: [],
    bcc: [],
    subject: "",
    body: "",
    scheduledAt: null,
    attachments: [],
  });
  const [originalBody, setOriginalBody] = useState("");
  const [newRecipient, setNewRecipient] = useState({ email: "", type: "to" });
  const [selectedTemplateData, setSelectedTemplateData] = useState(null);
  const [selectedSignature, setSelectedSignature] = useState("");
  const [openTemplateDialog, setOpenTemplateDialog] = useState(false);
  const [openSignatureDialog, setOpenSignatureDialog] = useState(false);
  const [templateData, setTemplateData] = useState({
    templateName: "",
    subject: "",
    body: "",
  });
  const [signatureData, setSignatureData] = useState({
    signatureName: "",
    signatureContent: "",
    signatureImage: null,
  });
  const [tabValue, setTabValue] = useState(0);
  const [selectedFont, setSelectedFont] = useState("Arial");
  const [selectedFontSize, setSelectedFontSize] = useState("12pt");
  const [selectedColor, setSelectedColor] = useState("#000000");
  const [selectedBgColor, setSelectedBgColor] = useState("#ffffff");

  const editorRef = useRef(null);
  const dialogEditorRef = useRef(null);
  const signatureEditorRef = useRef(null);
  const caretPositionRef = useRef(null);
  const fileInputRef = useRef(null);

  // Kiểm tra đăng nhập
  // useEffect(() => {
  //   if (!token || !userId) {
  //     toast.error("Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại.");
  //     navigate("/login");
  //   }
  // }, [userId, token, navigate]);

  // Lấy danh sách mẫu email và chữ ký
  useEffect(() => {
    dispatch(fetchEmailTemplates());

    dispatch(getMySignaturesThunk())
      .unwrap()
      .then((data) => {
        console.log("Fetched signatures:", data);
      })
      .catch((err) => {
        console.error("Get signatures failed:", err);
      });
  }, [dispatch]);

  // Xử lý khi chọn template từ Redux (Sidebar hoặc dropdown)
  useEffect(() => {
    console.log("Selected template changed:", selectedTemplate);

    const template = templates.find((t) => t.templateId === selectedTemplate);

    if (template) {
      setSelectedTemplateData(template);

      const cleanedBody = removeDefaultSignature(template.body);
      console.log("Template body cleaned:", cleanedBody);

      if (
        template.templateName === "Xin nghỉ" ||
        template.templateName === "Mẫu đơn xin tăng lương"
      ) {
        dispatch(fetchMyOfficeManager())
          .unwrap()
          .then((data) => {
            console.log("Office manager:", data);
          })
          .catch((err) => {
            console.error("Fetch office manager failed:", err);
          });
      } else {
        setFormData((prev) => ({
          ...prev,
          subject: template.subject,
          body: cleanedBody,
          to: [],
          cc: [],
          bcc: [],
        }));

        setOriginalBody(cleanedBody);

        if (editorRef.current) {
          editorRef.current.innerHTML = cleanedBody;
          console.log("Editor updated with template content:", cleanedBody);
        }
      }
    } else if (selectedTemplate === "") {
      setFormData((prev) => ({
        ...prev,
        to: [],
        cc: [],
        bcc: [],
        subject: "",
        body: "",
        scheduledAt: null,
      }));

      setOriginalBody("");
      setSelectedTemplateData(null);

      if (editorRef.current) {
        editorRef.current.innerHTML = "";
      }
    }
  }, [selectedTemplate, templates, dispatch]);

  // Điền email trưởng phòng khi chọn mẫu đặc biệt
  useEffect(() => {
    if (officeManager && officeManager.email && selectedTemplateData) {
      if (
        selectedTemplateData.templateName === "Xin nghỉ" ||
        selectedTemplateData.templateName === "Mẫu đơn xin tăng lương"
      ) {
        setFormData((prev) => {
          if (!prev.to.includes(officeManager.email)) {
            const cleanedBody = removeDefaultSignature(
              selectedTemplateData.body
            );
            return {
              ...prev,
              to: [officeManager.email],
              cc: [],
              bcc: [],
              subject: selectedTemplateData.subject,
              body: cleanedBody,
            };
          }
          return prev;
        });
        setOriginalBody(removeDefaultSignature(selectedTemplateData.body));
        if (editorRef.current) {
          editorRef.current.innerHTML = removeDefaultSignature(
            selectedTemplateData.body
          );
        }
      }
    }
  }, [officeManager, selectedTemplateData]);

  // Đồng bộ nội dung editor với formData.body
  useEffect(() => {
    if (editorRef.current && formData.body !== editorRef.current.innerHTML) {
      const signature = signatures.find((s) => s.id === selectedSignature);
      let signatureContent = signature
        ? `<br><br>${signature.signatureContent}`
        : "";
      let signatureImageTag = signature?.signatureImageUrl
        ? `<br><img src="${signature.signatureImageUrl}" alt="Signature Image" style="max-width: 100%; height: auto;">`
        : "";

      const currentContent = editorRef.current.innerHTML;
      const contentWithoutSignature = signature
        ? currentContent
            .replace(signatureContent, "")
            .replace(signatureImageTag, "")
        : currentContent;

      const cleanedContent = removeDefaultSignature(contentWithoutSignature);

      if (formData.body !== cleanedContent) {
        const updatedContent = signature
          ? `${formData.body}${signatureContent}${signatureImageTag}`
          : formData.body;
        editorRef.current.innerHTML = updatedContent || "";
        console.log("Editor content synced:", updatedContent);
      }
    }
  }, [formData.body, selectedSignature, signatures]);

  // Xử lý lỗi hẹn lịch
  useEffect(() => {
    if (scheduleError) {
      console.error("Schedule email error:", scheduleError);
      toast.error(
        `Lỗi lên lịch email: ${scheduleError.message || scheduleError}`
      );
      dispatch(clearScheduleStatus());
    }
    if (scheduleStatus === "succeeded") {
      toast.success("Email đã được lên lịch thành công!");
      dispatch(clearScheduleStatus());
      navigate("/drafts");
    }
  }, [scheduleStatus, scheduleError, dispatch, navigate]);

  // Hàm loại bỏ chữ ký mặc định "Cheers, John"
  const removeDefaultSignature = (content) => {
    if (!content) return "";
    const regex =
      /(?:<br\s*\/?>\s*|\n|\r\n|\r)*Cheers,\s*(?:<br\s*\/?>\s*|\n|\r\n|\r)*John\s*(?:<br\s*\/?>\s*|\n|\r\n|\r)*$/i;
    let cleanedContent = content.replace(regex, "").trim();
    const div = document.createElement("div");
    div.innerHTML = cleanedContent;
    if ((div.textContent || div.innerText).includes("Cheers, John")) {
      cleanedContent = cleanedContent.replace(/Cheers,\s*John/i, "").trim();
    }
    return cleanedContent;
  };

  const handleTemplateChange = (event) => {
    const templateId = event.target.value;
    console.log("Template selected from dropdown:", templateId);
    dispatch(setSelectedTemplate(templateId));
  };

  const handleSignatureChange = (event) => {
    const signatureId = event.target.value;
    setSelectedSignature(signatureId);

    const cleanedBody = removeDefaultSignature(originalBody);
    const signature = signatures.find((s) => s.id === signatureId);
    let updatedBody = cleanedBody;

    if (signature) {
      if (signature.signatureContent) {
        updatedBody = `${cleanedBody}<br><br>${signature.signatureContent}`;
      }
      if (signature.signatureImageUrl) {
        updatedBody = `${updatedBody}<br><img src="${signature.signatureImageUrl}" alt="Signature Image" style="max-width: 100%; height: auto;">`;
      }
    }

    console.log("Updated body with signature:", updatedBody);

    if (editorRef.current) {
      editorRef.current.innerHTML = updatedBody;
    }
  };

  const handleFileChange = (event) => {
    const files = Array.from(event.target.files);
    console.log("Raw event.target.files:", event.target.files);
    if (!files.length) {
      console.warn("No files selected");
      toast.warn("Vui lòng chọn ít nhất một file đính kèm.");
      return;
    }
    console.log(
      "Selected files:",
      files.map((f) => ({ name: f.name, size: f.size, type: f.type }))
    );
    setFormData((prev) => {
      const newAttachments = [...prev.attachments, ...files];
      console.log(
        "Updated attachments:",
        newAttachments.map((f) => f.name)
      );
      return {
        ...prev,
        attachments: newAttachments,
      };
    });
    if (fileInputRef.current) {
      fileInputRef.current.value = null;
    }
  };

  const handleRemoveFile = (indexToRemove) => {
    setFormData((prev) => ({
      ...prev,
      attachments: prev.attachments.filter(
        (_, index) => index !== indexToRemove
      ),
    }));
  };

  const handleSendEmail = async () => {
    // Validate recipients
    if (formData.to.length === 0) {
      toast.error("Vui lòng thêm ít nhất một người nhận.");
      return;
    }

    // Clean email body - remove default signature
    let cleanedBody = removeDefaultSignature(originalBody);
    if (cleanedBody.includes("Cheers, John")) {
      console.warn("Cheers, John still present, removing again");
      cleanedBody = cleanedBody.replace(/Cheers,\s*John/i, "").trim();
    }

    // Add custom signature if selected
    const signature = signatures.find((s) => s.id === selectedSignature);
    let finalBody = cleanedBody;
    if (signature) {
      finalBody = `${cleanedBody}<br><br>${signature.signatureContent}`;
      if (signature.signatureImageUrl) {
        finalBody += `<br><img src="${signature.signatureImageUrl}" alt="Signature Image" style="max-width: 100%; height: auto;">`;
      }
    }

    // Prepare email DTO (backend will extract senderEmail from token)
    const emailsDTO = {
      subject: formData.subject,
      body: finalBody,
      toEmails: formData.to,
      ccEmails: formData.cc,
      bccEmails: formData.bcc,
      folder: "SENT",
      isStarred: false,
      isDeleted: false,
      isSpam: false,
      signatureId: selectedSignature ? parseInt(selectedSignature) : null,
    };

    // Debug logging
    console.group("📧 SENDING EMAIL");
    console.log("Email DTO:", emailsDTO);
    console.log(
      "Attachments:",
      formData.attachments.map((f) => ({
        name: f.name,
        size: f.size,
        type: f.type,
      }))
    );
    console.log("Note: senderEmail will be extracted from token by backend");
    console.groupEnd();

    try {
      const response = await dispatch(
        sendEmailViaMIABThunk({
          emailDTO: emailsDTO,
          attachments: formData.attachments,
        })
      ).unwrap();

      console.log("✅ Email sent successfully:", response);
      toast.success("Email đã được gửi thành công!");

      // Reset form
      setFormData({
        to: [],
        cc: [],
        bcc: [],
        subject: "",
        body: "",
        scheduledAt: null,
        attachments: [],
      });
      setOriginalBody("");
      setSelectedSignature("");

      if (editorRef.current) {
        editorRef.current.innerHTML = "";
      }

      // Clear selected template
      dispatch(clearSelectedTemplate());

      navigate("/sent");
    } catch (error) {
      console.group("❌ SEND EMAIL ERROR");
      console.error("Error object:", error);

      if (error.response) {
        // Server responded with error
        console.error("Server response:", error.response.data);
        const errorMessage =
          error.response.data?.message || "Không rõ nguyên nhân";
        toast.error(`Server báo lỗi: ${errorMessage}`);

        // If 401 Unauthorized, redirect to login
        if (error.response.status === 401) {
          toast.error("Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại.");
          navigate("/login");
        }
      } else if (error.request) {
        // Request sent but no response
        console.error("No response received:", error.request);
        toast.error(
          "Không nhận được phản hồi từ server. Vui lòng kiểm tra kết nối."
        );
      } else {
        // Error in request configuration
        console.error("Request config error:", error.message);
        toast.error("Lỗi khi cấu hình gửi email. Vui lòng thử lại.");
      }

      console.groupEnd();
    }
  };

  const handleScheduleEmail = async () => {
    if (formData.to.length === 0) {
      toast.error("Vui lòng thêm ít nhất một người nhận (TO).");
      return;
    }

    if (!formData.scheduledAt) {
      toast.error("Vui lòng chọn thời gian hẹn lịch gửi.");
      return;
    }

    const now = new Date();
    if (formData.scheduledAt <= now) {
      toast.error("Thời gian hẹn lịch phải là thời điểm trong tương lai.");
      return;
    }

    // const senderEmail = localStorage.getItem("email");
    // if (!senderEmail || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(senderEmail)) {
    //   console.error("Invalid sender email:", senderEmail);
    //   toast.error("Email người gửi không hợp lệ. Vui lòng đăng nhập lại.");
    //   navigate("/login");
    //   return;
    // }

    let cleanedBody = removeDefaultSignature(originalBody);
    if (cleanedBody.includes("Cheers, John")) {
      console.warn("Cheers, John still present, removing again");
      cleanedBody = cleanedBody.replace(/Cheers,\s*John/i, "").trim();
    }

    const signature = signatures.find((s) => s.id === selectedSignature);
    let finalBody = cleanedBody;
    if (signature) {
      finalBody = `${cleanedBody}<br><br>${signature.signatureContent}`;
      if (signature.signatureImageUrl) {
        finalBody += `<br><img src="${signature.signatureImageUrl}" alt="Signature Image" style="max-width: 100%; height: auto;">`;
      }
    }

    const timeZone = "Asia/Ho_Chi_Minh";
    const scheduledAtFormatted = formatInTimeZone(
      formData.scheduledAt,
      timeZone,
      "yyyy-MM-dd'T'HH:mm:ss.SSSXXX"
    );

    const emailsDTO = {
      // senderId: parseInt(userId),
      // senderEmail,
      subject: formData.subject,
      body: finalBody,
      toEmails: formData.to,
      ccEmails: formData.cc,
      bccEmails: formData.bcc,
      folder: "DRAFTS",
      isStarred: false,
      isDeleted: false,
      isSpam: false,
      scheduledAt: scheduledAtFormatted,
      signatureId: selectedSignature ? parseInt(selectedSignature) : null,
      attachments: formData.attachments,
    };

    try {
      await dispatch(scheduleEmailThunk(emailsDTO)).unwrap();
      toast.success("Email đã được lên lịch thành công!");
      navigate("/drafts");
    } catch (error) {
      console.error("Schedule email error:", error);
      const errorMessage =
        error.response?.data?.message ||
        error.message ||
        "Không thể lên lịch email";
      toast.error(errorMessage);
    }
  };

  const handleOpenTemplateDialog = () => {
    setOpenTemplateDialog(true);
  };

  const handleCloseTemplateDialog = () => {
    setOpenTemplateDialog(false);
    setTemplateData({ templateName: "", subject: "", body: "" });
    dispatch(clearTemplateStatus());
  };

  const handleOpenSignatureDialog = () => {
    setOpenSignatureDialog(true);
  };

  const handleCloseSignatureDialog = () => {
    setOpenSignatureDialog(false);
    setSignatureData({
      signatureName: "",
      signatureContent: "",
      signatureImage: null,
    });
    dispatch(clearSignatureStatus());
  };

  const handleTemplateInputChange = (e) => {
    const { name, value } = e.target;
    setTemplateData({ ...templateData, [name]: value });
  };

  const handleSignatureInputChange = (e) => {
    const { name, value } = e.target;
    if (name === "signatureImage") {
      const file = e.target.files[0];
      setSignatureData((prev) => ({ ...prev, signatureImage: file }));
    } else {
      setSignatureData({ ...signatureData, [name]: value });
    }
  };

  const handleCreateTemplate = () => {
    if (
      !templateData.templateName ||
      !templateData.subject ||
      !templateData.body
    ) {
      toast.error("Vui lòng điền đầy đủ thông tin mẫu!");
      return;
    }
    dispatch(createEmailTemplateThunk(templateData))
      .unwrap()
      .then(() => {
        toast.success("Mẫu email đã được tạo thành công!");
        handleCloseTemplateDialog();
      })
      .catch((error) => {
        toast.error(`Lỗi tạo mẫu: ${error.message || error}`);
      });
  };

  const handleCreateSignature = async () => {
    if (!signatureData.signatureName || !signatureData.signatureContent) {
      toast.error("Vui lòng điền đầy đủ thông tin chữ ký!");
      return;
    }
    try {
      await dispatch(
        createSignatureWithImageThunk({
          userId,
          signatureData: {
            signatureName: signatureData.signatureName,
            signatureContent: signatureEditorRef.current.innerHTML,
            signatureImage: signatureData.signatureImage,
          },
        })
      ).unwrap();
      toast.success("Chữ ký đã được tạo thành công!");
      handleCloseSignatureDialog();
      dispatch(getMySignaturesThunk(userId));
    } catch (error) {
      toast.error(`Lỗi tạo chữ ký: ${error.message || error}`);
    }
  };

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

  const applyFormatting = (
    command,
    value,
    isDialog = false,
    isSignature = false
  ) => {
    const editor = isSignature
      ? signatureEditorRef.current
      : isDialog
      ? dialogEditorRef.current
      : editorRef.current;
    if (editor) {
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
        editor.style.color = value;
      } else if (command === "hiliteColor") {
        document.execCommand(command, false, value);
        setSelectedBgColor(value);
        editor.style.backgroundColor = value;
      } else {
        document.execCommand(command, false, value);
      }

      const updatedContent = editor.innerHTML;
      if (isSignature) {
        setSignatureData((prev) => ({
          ...prev,
          signatureContent: updatedContent,
        }));
      } else if (isDialog) {
        setTemplateData((prev) => ({ ...prev, body: updatedContent }));
      } else {
        const signature = signatures.find((s) => s.id === selectedSignature);
        let contentWithoutSignature = signature
          ? updatedContent
              .replace(`<br><br>${signature.signatureContent}`, "")
              .replace(
                signature.signatureImageUrl
                  ? `<br><img src="${signature.signatureImageUrl}" alt="Signature Image" style="max-width: 100%; height: auto;">`
                  : "",
                ""
              )
          : updatedContent;
        contentWithoutSignature = removeDefaultSignature(
          contentWithoutSignature
        );
        setOriginalBody(contentWithoutSignature);
        setFormData((prev) => ({ ...prev, body: contentWithoutSignature }));
      }
      caretPositionRef.current = getCaretPosition(editor);
    }
  };

  const handleFontChange = (event, isDialog = false, isSignature = false) => {
    applyFormatting("fontName", event.target.value, isDialog, isSignature);
  };

  const handleFontSizeChange = (
    event,
    isDialog = false,
    isSignature = false
  ) => {
    applyFormatting("fontSize", event.target.value, isDialog, isSignature);
  };

  const handleColorChange = (event, isDialog = false, isSignature = false) => {
    applyFormatting("foreColor", event.target.value, isDialog, isSignature);
  };

  const handleBgColorChange = (
    event,
    isDialog = false,
    isSignature = false
  ) => {
    applyFormatting("hiliteColor", event.target.value, isDialog, isSignature);
  };

  const handleInsertLink = (isDialog = false, isSignature = false) => {
    const url = prompt("Nhập URL:", "https://");
    if (url) {
      applyFormatting("createLink", url, isDialog, isSignature);
    }
  };

  const handleInsertImage = (isDialog = false, isSignature = false) => {
    const url = prompt("Nhập URL hình ảnh:", "https://");
    if (url) {
      applyFormatting("insertImage", url, isDialog, isSignature);
    }
  };

  const handleEditorChange = (e, isDialog = false, isSignature = false) => {
    const editor = isSignature
      ? signatureEditorRef.current
      : isDialog
      ? dialogEditorRef.current
      : editorRef.current;
    if (editor) {
      const position = getCaretPosition(editor);
      let updatedContent = editor.innerHTML;

      if (!isDialog && !isSignature) {
        const signature = signatures.find((s) => s.id === selectedSignature);
        const signatureContent = signature
          ? `<br><br>${signature.signatureContent}`
          : "";
        const signatureImageTag = signature?.signatureImageUrl
          ? `<br><img src="${signature.signatureImageUrl}" alt="Signature Image" style="max-width: 100%; height: auto;">`
          : "";

        updatedContent = signature
          ? updatedContent
              .replace(signatureContent, "")
              .replace(signatureImageTag, "")
          : updatedContent;
        updatedContent = removeDefaultSignature(updatedContent);

        if (signature) {
          updatedContent = `${updatedContent}${signatureContent}${signatureImageTag}`;
        }
      }

      if (isSignature) {
        setSignatureData((prev) => ({
          ...prev,
          signatureContent: updatedContent,
        }));
      } else if (isDialog) {
        setTemplateData((prev) => ({ ...prev, body: updatedContent }));
      } else {
        setOriginalBody(updatedContent);
        setFormData((prev) => ({ ...prev, body: updatedContent }));
      }
      caretPositionRef.current = position;
    }
  };

  // Xử lý trạng thái loading và error
  if (
    emailStatus === "loading" ||
    recipientStatus === "loading" ||
    signatureStatus === "loading" ||
    scheduleStatus === "loading"
  ) {
    return <Typography>Loading...</Typography>;
  }
  if (emailStatus === "failed") {
    return <Alert severity="error">{emailError}</Alert>;
  }
  if (recipientStatus === "failed") {
    return <Alert severity="error">{recipientError}</Alert>;
  }
  if (managerError) {
    return <Alert severity="error">{managerError}</Alert>;
  }
  if (signatureError) {
    return <Alert severity="error">{signatureError}</Alert>;
  }

  return (
    <LocalizationProvider dateAdapter={AdapterDateFns}>
      <Box sx={{ p: 3, width: "90%", mx: "auto" }}>
        <Typography
          variant="h5"
          gutterBottom
          sx={{ fontWeight: "bold", color: "#2a2e34", fontSize: "20px" }}
        >
          Soạn Email
        </Typography>
        <Tabs
          value={tabValue}
          onChange={(e, newValue) => setTabValue(newValue)}
          sx={{ mb: 2 }}
        >
          <Tab label="Email Thông Thường" />
          <Tab label="Gửi Đến Nhóm" />
        </Tabs>
        {tabValue === 0 ? (
          <Paper elevation={3} sx={{ p: 3, borderRadius: 2 }}>
            <FormControl fullWidth sx={{ mb: 2 }}>
              <InputLabel>Chọn mẫu email</InputLabel>
              <Select
                value={selectedTemplate || ""}
                onChange={handleTemplateChange}
                label="Chọn mẫu email"
              >
                <MenuItem value="">
                  <em>Không chọn mẫu</em>
                </MenuItem>
                {templates.map((template) => (
                  <MenuItem
                    key={template.templateId}
                    value={template.templateId}
                  >
                    {template.templateName}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
            {/* {isAdmin && (
              <Button
                variant="outlined"
                onClick={handleOpenTemplateDialog}
                sx={{ mb: 2 }}
              >
                Tạo mẫu email mới
              </Button>
            )} */}
            <RecipientInput
              formData={formData}
              setFormData={setFormData}
              newRecipient={newRecipient}
              setNewRecipient={setNewRecipient}
              selectedTemplate={selectedTemplate}
            />
            <TextField
              label="Chủ đề"
              value={formData.subject}
              onChange={(e) =>
                setFormData({ ...formData, subject: e.target.value })
              }
              fullWidth
              sx={{ mb: 2 }}
            />
            <DateTimePicker
              label="Hẹn lịch gửi (tùy chọn)"
              value={formData.scheduledAt}
              onChange={(newValue) =>
                setFormData({ ...formData, scheduledAt: newValue })
              }
              renderInput={(params) => (
                <TextField {...params} fullWidth sx={{ mb: 2 }} />
              )}
              minDateTime={new Date()}
            />
            <Box sx={{ mb: 2 }}>
              <Button
                variant="outlined"
                component="label"
                sx={{ textTransform: "none", marginTop: "20px" }}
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
                <Box sx={{ mt: 1, display: "flex", flexWrap: "wrap", gap: 1 }}>
                  {formData.attachments.map((file, index) => (
                    <Chip
                      key={index}
                      label={file.name}
                      onDelete={() => handleRemoveFile(index)}
                      sx={{ maxWidth: 200 }}
                    />
                  ))}
                </Box>
              )}
            </Box>
            <EmailEditor
              editorRef={editorRef}
              handleEditorChange={handleEditorChange}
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
              signatures={signatures}
              selectedSignature={selectedSignature}
              handleSignatureChange={handleSignatureChange}
              handleOpenSignatureDialog={handleOpenSignatureDialog}
            />
            <Box
              sx={{
                display: "flex",
                justifyContent: "flex-end",
                gap: 2,
                mt: 2,
              }}
            >
              <Button
                variant="outlined"
                onClick={() => navigate("/inbox")}
                sx={{ textTransform: "none" }}
              >
                Hủy
              </Button>
              <Button
                variant="contained"
                color="primary"
                onClick={handleScheduleEmail}
                disabled={
                  emailStatus === "loading" ||
                  recipientStatus === "loading" ||
                  signatureStatus === "loading" ||
                  scheduleStatus === "loading" ||
                  !formData.scheduledAt
                }
                sx={{ textTransform: "none" }}
              >
                Lên lịch gửi
              </Button>
              <Button
                variant="contained"
                color="primary"
                onClick={handleSendEmail}
                disabled={
                  emailStatus === "loading" ||
                  recipientStatus === "loading" ||
                  signatureStatus === "loading" ||
                  scheduleStatus === "loading"
                }
                sx={{ textTransform: "none" }}
              >
                Gửi
              </Button>
            </Box>
          </Paper>
        ) : (
          <GroupEmailSender onCancel={() => navigate("/inbox")} />
        )}

        <TemplateDialog
          open={openTemplateDialog}
          onClose={handleCloseTemplateDialog}
          templateData={templateData}
          setTemplateData={setTemplateData}
          handleTemplateInputChange={handleTemplateInputChange}
          handleEditorChange={handleEditorChange}
          dialogEditorRef={dialogEditorRef}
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
          handleCreateTemplate={handleCreateTemplate}
          templateStatus={templateStatus}
        />

        <SignatureDialog
          open={openSignatureDialog}
          onClose={handleCloseSignatureDialog}
          signatureData={signatureData}
          setSignatureData={setSignatureData}
          handleSignatureInputChange={handleSignatureInputChange}
          handleEditorChange={handleEditorChange}
          signatureEditorRef={signatureEditorRef}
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
          handleCreateSignature={handleCreateSignature}
          signatureStatus={signatureStatus}
        />
      </Box>
    </LocalizationProvider>
  );
};

export default Compose;
