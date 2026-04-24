import React, { useEffect } from "react";
import { useDispatch, useSelector } from "react-redux";
import { useParams, useNavigate } from "react-router-dom";
import {
  Box,
  Typography,
  IconButton,
  AppBar,
  Toolbar,
  Button,
  CircularProgress,
  Link,
  Menu,
  MenuItem,
  Divider,
  ListItemIcon,     
  ListItemText,
} from "@mui/material";
import {
  ArrowBack as ArrowBackIcon,
  Reply as ReplyIcon,
  ReplyAll as ReplyAllIcon,
  Forward as ForwardIcon,
  Delete as DeleteIcon,
  MoreVert as MoreVertIcon,
  Label as LabelIcon,
  Report as ReportIcon,
  MailOutline as MailOutlineIcon,
  MarkEmailRead as MarkEmailReadIcon,
  Download as DownloadIcon,
  Print as PrintIcon,
  FilterList as FilterListIcon,
  HelpOutline as HelpOutlineIcon,
} from "@mui/icons-material";
import DOMPurify from "dompurify";
import { toast } from "react-toastify"; // nếu bạn dùng toast
import {
  fetchEmailById,
  clearCurrentEmail,
} from "../../features/email/emailsSlice";
import {
  patchEmail,
  markEmailAsRead,
} from "../../utils/API/emailApi";

const EmailDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const { currentEmail, status, error } = useSelector((state) => state.emails);

  const [moreAnchorEl, setMoreAnchorEl] = React.useState(null);
  const openMore = Boolean(moreAnchorEl);

  const handleMoreMenu = (event) => {
    setMoreAnchorEl(event.currentTarget);
  };

  const handleMoreClose = () => {
    setMoreAnchorEl(null);
  };

  useEffect(() => {
    // const token = localStorage.getItem("token");
    // if (!token) {
    //   navigate("/login");
    //   return;
    // }

    const emailId = parseInt(id);
    if (isNaN(emailId)) {
      toast.error("ID email không hợp lệ");
      navigate("/inbox");
      return;
    }

    dispatch(fetchEmailById(emailId));

    return () => {
      dispatch(clearCurrentEmail());
    };
  }, [dispatch, id, navigate]);

  const handleReply = () => {
    navigate("/compose", { state: { replyTo: currentEmail } });
  };

  const handleReplyAll = () => {
    navigate("/compose", { state: { replyAllTo: currentEmail } });
  };

  const handleForward = () => {
    navigate("/compose", { state: { forward: currentEmail } });
  };

  const handleBack = () => {
    navigate(-1); // tốt hơn navigate("/inbox")
  };

  const handleDeleteEmail = () => {
    if (!currentEmail?.emailId) return;

    dispatch(patchEmailThunk({
      emailId: currentEmail.emailId,
      data: { isDeleted: true }
    }))
      .unwrap()
      .then(() => {
        toast.success("Email đã được chuyển vào Thùng rác!");
        navigate("/inbox");
      })
      .catch(() => toast.error("Không thể xóa email"));
  };

  const handleReportSpam = () => {
    dispatch(patchEmailThunk({
      emailId: currentEmail.emailId,
      data: { isSpam: true, folder: "spam" }
    }))
      .unwrap()
      .then(() => {
        toast.success("Đã báo cáo là thư rác!");
        navigate("/inbox");
      })
      .catch(() => toast.error("Lỗi khi báo cáo spam"));
    handleMoreClose();
  };

  const handleToggleRead = () => {
    const newStatus = !currentEmail.isRead;
    dispatch(patchEmailThunk({
      emailId: currentEmail.emailId,
      data: { isRead: newStatus }
    }))
      .unwrap()
      .then(() => {
        toast.success(newStatus ? "Đã đánh dấu là đã đọc" : "Đã đánh dấu là chưa đọc");
      });
    handleMoreClose();
  };

  const handleDownloadEmail = () => {
    const subject = currentEmail.subject || "email";
    const cleanSubject = subject.replace(/[<>:"/\\|?*]+/g, ""); // tránh ký tự không hợp lệ

    const emlContent = `From: ${currentEmail.senderEmail || ""}
To: ${currentEmail.toEmails?.join(", ") || ""}
Subject: ${currentEmail.subject || ""}
Date: ${new Date(currentEmail.sentAt || currentEmail.createdAt).toUTCString()}

${currentEmail.bodyPlain || currentEmail.body || "Không có nội dung"}

`.trim();

    const blob = new Blob([emlContent], { type: "message/rfc822" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `${cleanSubject.slice(0, 50)}.eml`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);

    toast.success("Đã tải email (.eml)");
    handleMoreClose();
  };

  const handleOpenLabelsDialog = () => {
    // TODO: mở dialog chọn nhãn
    toast.info("Tính năng gắn nhãn đang phát triển");
    handleMoreClose();
  };

  const formatDate = (dateString) => {
    if (!dateString) return "Không rõ thời gian";
    return new Date(dateString).toLocaleString("vi-VN", {
      day: "2-digit",
      month: "2-digit",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  if (status === "loading") {
    return (
      <Box sx={{ display: "flex", justifyContent: "center", p: 8 }}>
        <CircularProgress />
      </Box>
    );
  }

  if (status === "failed" || !currentEmail) {
    return (
      <Box sx={{ p: 3, textAlign: "center" }}>
        <Typography color="error" gutterBottom>
          {error || "Không thể tải email"}
        </Typography>
        <Button variant="outlined" startIcon={<ArrowBackIcon />} onClick={handleBack}>
          Quay lại
        </Button>
      </Box>
    );
  }

  const bodyContent = currentEmail.body
    ? DOMPurify.sanitize(currentEmail.body, { USE_PROFILES: { html: true } })
    : "<em>(Không có nội dung)</em>";

  const attachments = currentEmail.attachments || [];

  return (
    <Box sx={{ bgcolor: "#f5f5f5", minHeight: "100vh" }}>
      {/* Toolbar cố định */}
      <AppBar position="static" color="default" elevation={0} sx={{ borderBottom: "1px solid #e0e0e0", bgcolor: "#fff" }}>
        <Toolbar sx={{ gap: 2, justifyContent: "space-between" }}>
          {/* Các nút hành động */}
          <Box sx={{ display: "flex", gap: 1 }}>
            <IconButton onClick={handleBack} title="Quay lại">
              <ArrowBackIcon />
            </IconButton>

            <IconButton onClick={handleReply} title="Trả lời">
              <ReplyIcon />
            </IconButton>

            <IconButton onClick={handleReplyAll} title="Trả lời tất cả">
              <ReplyAllIcon />
            </IconButton>

            <IconButton onClick={handleForward} title="Chuyển tiếp">
              <ForwardIcon />
            </IconButton>

            <IconButton onClick={handleDeleteEmail} sx={{ color: "#d32f2f" }} title="Xóa">
              <DeleteIcon />
            </IconButton>
          </Box>

          {/* Nút More (3 chấm) */}
          <IconButton onClick={handleMoreMenu}>
            <MoreVertIcon />
          </IconButton>

          {/* Menu 3 chấm - CHUYÊN BIỆT CHO EMAIL DETAIL */}
          <Menu
            anchorEl={moreAnchorEl}
            open={openMore}
            onClose={handleMoreClose}
            anchorOrigin={{ vertical: "bottom", horizontal: "right" }}
            transformOrigin={{ vertical: "top", horizontal: "right" }}
            PaperProps={{
              sx: { mt: 1, minWidth: 240, borderRadius: 2, boxShadow: 3 },
            }}
          >
            <MenuItem onClick={handleOpenLabelsDialog}>
              <ListItemIcon><LabelIcon fontSize="small" /></ListItemIcon>
              <ListItemText>Gắn nhãn</ListItemText>
            </MenuItem>

            <MenuItem onClick={handleReportSpam}>
              <ListItemIcon><ReportIcon fontSize="small" sx={{ color: "#f57c00" }} /></ListItemIcon>
              <ListItemText>Báo cáo spam</ListItemText>
            </MenuItem>

            <MenuItem onClick={handleToggleRead}>
              <ListItemIcon>
                {currentEmail?.isRead ? <MailOutlineIcon fontSize="small" /> : <MarkEmailReadIcon fontSize="small" />}
              </ListItemIcon>
              <ListItemText>
                {currentEmail?.isRead ? "Đánh dấu chưa đọc" : "Đánh dấu đã đọc"}
              </ListItemText>
            </MenuItem>

            <MenuItem onClick={handleDownloadEmail}>
              <ListItemIcon><DownloadIcon fontSize="small" /></ListItemIcon>
              <ListItemText>Tải email (.eml)</ListItemText>
            </MenuItem>

            <MenuItem onClick={() => { window.print(); handleMoreClose(); }}>
              <ListItemIcon><PrintIcon fontSize="small" /></ListItemIcon>
              <ListItemText>In</ListItemText>
            </MenuItem>

            <Divider />

            <MenuItem onClick={() => { handleMoreClose(); navigate("/filters"); }}>
              <ListItemIcon><FilterListIcon fontSize="small" /></ListItemIcon>
              <ListItemText>Tạo bộ lọc từ email này</ListItemText>
            </MenuItem>

            <MenuItem onClick={() => { handleMoreClose(); window.open("https://help.mailapp.com", "_blank"); }}>
              <ListItemIcon><HelpOutlineIcon fontSize="small" /></ListItemIcon>
              <ListItemText>Trợ giúp</ListItemText>
            </MenuItem>
          </Menu>
        </Toolbar>
      </AppBar>

      {/* Nội dung email */}
      <Box sx={{ maxWidth: 900, mx: "auto", p: 3 }}>
        <Box sx={{ bgcolor: "#fff", borderRadius: 2, boxShadow: 1, overflow: "hidden" }}>
          {/* Tiêu đề */}
          <Box sx={{ p: 3, borderBottom: "1px solid #e0e0e0" }}>
            <Typography variant="h5" gutterBottom>
              {currentEmail.subject || "(Không có tiêu đề)"}
            </Typography>

            <Box sx={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: 2, color: "text.secondary" }}>
              <Box>
                <Typography variant="body2">
                  <strong>Từ:</strong> {currentEmail.senderEmail}
                </Typography>
                <Typography variant="body2">
                  <strong>Đến:</strong> {currentEmail.toEmails?.join(", ") || "Bạn"}
                </Typography>
                <Typography variant="body2">
                  <strong>Ngày:</strong> {formatDate(currentEmail.sentAt || currentEmail.createdAt)}
                </Typography>
              </Box>
            </Box>
          </Box>

          {/* Nội dung */}
          <Box
            sx={{
              p: 3,
              minHeight: 300,
              bgcolor: "#fafafa",
              borderRadius: 1,
              mx: 3,
              my: 3,
              wordBreak: "break-word",
            }}
            dangerouslySetInnerHTML={{ __html: bodyContent }}
          />

          {/* File đính kèm */}
          {attachments.length > 0 && (
            <Box sx={{ p: 3, borderTop: "1px solid #e0e0e0" }}>
              <Typography variant="subtitle1" gutterBottom>
                Đính kèm ({attachments.length})
              </Typography>
              <Box sx={{ display: "flex", flexWrap: "wrap", gap: 2 }}>
                {attachments.map((file, i) => (
                  <Box
                    key={i}
                    sx={{
                      border: "1px solid #ddd",
                      borderRadius: 1,
                      p: 1,
                      width: 180,
                      textAlign: "center",
                    }}
                  >
                    {file.fileType?.startsWith("image/") && file.fileUrl && (
                      <img src={file.fileUrl} alt={file.fileName} style={{ maxWidth: "100%", borderRadius: 4 }} />
                    )}
                    <Link
                      href={file.fileUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      sx={{ display: "block", mt: 1, fontSize: "0.9rem" }}
                    >
                      {file.fileName}
                    </Link>
                  </Box>
                ))}
              </Box>
            </Box>
          )}
        </Box>
      </Box>
    </Box>
  );
};

export default EmailDetail;