import { useEffect, useMemo, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate, useParams, useLocation } from "react-router-dom";
import { toast } from "react-toastify";
import { fetchEmailsByFolder } from "../../features/email/emailsSlice";
import {
  patchEmail,
  markEmailAsRead,
  syncEmailsManually,
} from "../../utils/API/emailApi";
import { 
  FiStar, 
  FiMail, 
  FiCornerUpRight, 
  FiRefreshCw,
  FiCheck,
  FiTrash2,
  FiArchive,
  FiChevronDown 
} from "react-icons/fi";
import { MdOutlineInbox, MdCheckBoxOutlineBlank, MdCheckBox } from "react-icons/md";
import "./EmailList.css";

const FOLDER_MAP = {
  inbox: "INBOX",
  sent: "SENT",
  trash: "TRASH",
  important: "IMPORTANT",
  drafts: "DRAFTS",
  spam: "SPAM",
};

const FOLDER_ICONS = {
  INBOX: <MdOutlineInbox />,
  SENT: <FiCornerUpRight />,
  TRASH: <FiTrash2 />,
  IMPORTANT: <FiStar />,
  DRAFT: <FiMail />,
  SPAM: <FiArchive />,
};

// PAGE SIZE OPTIONS
const PAGE_SIZE_OPTIONS = [10, 20, 50, 100];

const EmailList = ({ isTagView = false }) => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const location = useLocation();
  const { folder: folderParam } = useParams();

  const { emails, status, pagination } = useSelector((state) => state.emails);

  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [syncing, setSyncing] = useState(false);
  const [selectedEmails, setSelectedEmails] = useState([]);
  const [hoveredEmail, setHoveredEmail] = useState(null);
  const [showSizeDropdown, setShowSizeDropdown] = useState(false);

  const folder = useMemo(
    () => FOLDER_MAP[folderParam?.toLowerCase()] || "INBOX",
    [folderParam]
  );

  useEffect(() => setPage(0), [folder]);

  useEffect(() => {
    if (!isTagView) {
      dispatch(fetchEmailsByFolder({ folder, page, size }));
    }
  }, [dispatch, folder, page, size, isTagView, location.key]);

  // THÊM: Xử lý F5 và reload trang
  useEffect(() => {
    const handleKeyDown = (e) => {
      // Bắt phím F5 hoặc Ctrl+R / Cmd+R
      if (e.key === 'F5' || (e.ctrlKey && e.key === 'r') || (e.metaKey && e.key === 'r')) {
        e.preventDefault(); // Ngăn reload mặc định
        handleSync(); // Gọi hàm đồng bộ
      }
    };

    // Đăng ký event listener
    window.addEventListener('keydown', handleKeyDown);

    // Cleanup khi component unmount
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, [folder, page, size]); // Dependencies để handleSync hoạt động đúng

  const handlePageSizeChange = (newSize) => {
    setSize(newSize);
    setPage(0); // Reset về trang đầu khi đổi size
    setShowSizeDropdown(false);
  };

  const formatDate = (dateString) => {
    if (!dateString) return "";
    const date = new Date(dateString);
    const now = new Date();
    const diffTime = Math.abs(now - date);
    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));

    if (diffDays === 0) {
      return date.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
    } else if (diffDays === 1) {
      return 'Hôm qua';
    } else if (diffDays < 7) {
      return date.toLocaleDateString('vi-VN', { weekday: 'short' });
    } else {
      return date.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit' });
    }
  };

  const stripHTML = (html) => {
    if (!html) return "";
    const tmp = document.createElement("DIV");
    tmp.innerHTML = html;
    const text = tmp.textContent || tmp.innerText || "";
    return text.substring(0, 150);
  };

  const handleEmailClick = async (id, isRead) => {
    if (selectedEmails.length > 0) return;
    if (!isRead) await markEmailAsRead(id, true);
    navigate(`/email/${id}`);
  };

  const toggleStarred = async (id, current) => {
    try {
      await patchEmail(id, { isStarred: !current });
      dispatch(fetchEmailsByFolder({ folder, page, size }));
    } catch (error) {
      toast.error("Không thể cập nhật");
    }
  };

  const toggleRead = async (id, isRead) => {
    try {
      await markEmailAsRead(id, !isRead);
      dispatch(fetchEmailsByFolder({ folder, page, size }));
    } catch (error) {
      toast.error("Không thể cập nhật");
    }
  };

  const handleForward = (emailId) => {
    navigate(`/email/${emailId}/forward`);
  };

  const handleSync = async () => {
    try {
      setSyncing(true);
      await syncEmailsManually();
      dispatch(fetchEmailsByFolder({ folder, page, size }));
      toast.success("Đồng bộ thành công");
    } catch {
      toast.error("Đồng bộ thất bại");
    } finally {
      setSyncing(false);
    }
  };

  const toggleSelectEmail = (emailId, e) => {
    e.stopPropagation();
    setSelectedEmails(prev =>
      prev.includes(emailId)
        ? prev.filter(id => id !== emailId)
        : [...prev, emailId]
    );
  };

  const selectAllEmails = () => {
    if (selectedEmails.length === emails.length) {
      setSelectedEmails([]);
    } else {
      setSelectedEmails(emails.map(email => email.emailId));
    }
  };

  const handleBulkMarkAsRead = async () => {
    try {
      await Promise.all(
        selectedEmails.map(id => markEmailAsRead(id, true))
      );
      dispatch(fetchEmailsByFolder({ folder, page, size }));
      setSelectedEmails([]);
      toast.success(`Đã đánh dấu ${selectedEmails.length} email là đã đọc`);
    } catch {
      toast.error("Có lỗi xảy ra");
    }
  };

  if (status === "loading") {
    return (
      <div className="email-list-modern">
        <div className="email-list-header-modern">
          <div className="skeleton skeleton-title"></div>
        </div>
        <div className="email-list-body">
          {[...Array(8)].map((_, i) => (
            <div key={i} className="email-skeleton-modern" />
          ))}
        </div>
      </div>
    );
  }

  if (emails.length === 0) {
    return (
      <div className="email-list-modern">
        <div className="email-list-header-modern">
          <div className="header-left">
            <div className="folder-icon">{FOLDER_ICONS[folder]}</div>
            <h2 className="folder-title">{folder}</h2>
          </div>
          <button 
            className="sync-button" 
            onClick={handleSync} 
            disabled={syncing}
          >
            <FiRefreshCw className={syncing ? "spinning" : ""} />
          </button>
        </div>
        <div className="email-empty-modern">
          <div className="empty-icon">{FOLDER_ICONS[folder]}</div>
          <h3>Không có email</h3>
          <p>Hộp thư {folder.toLowerCase()} hiện đang trống</p>
        </div>
      </div>
    );
  }

  return (
    <div className="email-list-modern">
      <div className="email-list-header-modern">
        <div className="header-left">
          <div className="folder-icon">{FOLDER_ICONS[folder]}</div>
          <h2 className="folder-title">{folder}</h2>
          
          <div className="page-size-selector">
            <button 
              className="page-size-btn"
              onClick={() => setShowSizeDropdown(!showSizeDropdown)}
            >
              {size} <FiChevronDown />
            </button>
            {showSizeDropdown && (
              <div className="page-size-dropdown">
                {PAGE_SIZE_OPTIONS.map(option => (
                  <button
                    key={option}
                    className={`page-size-option ${size === option ? 'active' : ''}`}
                    onClick={() => handlePageSizeChange(option)}
                  >
                    {option} mỗi trang
                  </button>
                ))}
              </div>
            )}
          </div>
        </div>
        <button 
          className="sync-button" 
          onClick={handleSync} 
          disabled={syncing}
          title="Đồng bộ (hoặc nhấn F5)"
        >
          <FiRefreshCw className={syncing ? "spinning" : ""} />
        </button>
      </div>

      {selectedEmails.length > 0 && (
        <div className="email-toolbar">
          <div className="toolbar-left">
            <button 
              className="toolbar-btn"
              onClick={selectAllEmails}
              title="Chọn tất cả"
            >
              {selectedEmails.length === emails.length ? <MdCheckBox /> : <MdCheckBoxOutlineBlank />}
            </button>
            <span className="selected-count">{selectedEmails.length} đã chọn</span>
          </div>
          <div className="toolbar-actions">
            <button 
              className="toolbar-action-btn"
              onClick={handleBulkMarkAsRead}
              title="Đánh dấu đã đọc"
            >
              <FiCheck /> Đã đọc
            </button>
            <button 
              className="toolbar-action-btn"
              onClick={() => setSelectedEmails([])}
              title="Hủy chọn"
            >
              Hủy
            </button>
          </div>
        </div>
      )}

      <div className="email-list-body">
        {emails.map((email) => (
          <div
            key={email.emailId}
            className={`email-row-modern ${email.isRead ? "read" : "unread"} ${
              selectedEmails.includes(email.emailId) ? "selected" : ""
            }`}
            onClick={() => handleEmailClick(email.emailId, email.isRead)}
            onMouseEnter={() => setHoveredEmail(email.emailId)}
            onMouseLeave={() => setHoveredEmail(null)}
          >
            <div className="email-row-left">
              <button
                className="checkbox-btn"
                onClick={(e) => toggleSelectEmail(email.emailId, e)}
              >
                {selectedEmails.includes(email.emailId) ? (
                  <MdCheckBox />
                ) : (
                  <MdCheckBoxOutlineBlank />
                )}
              </button>

              <button
                className="star-btn"
                onClick={(e) => {
                  e.stopPropagation();
                  toggleStarred(email.emailId, email.isStarred);
                }}
              >
                <FiStar className={email.isStarred ? "starred" : ""} />
              </button>
            </div>

            <div className="email-row-content">
              <div className="email-info-row">
                <span className="email-sender">
                  {email.senderEmail || 'Unknown'}
                </span>
                <span className="email-date">
                  {formatDate(email.createdAt || email.sentAt)}
                </span>
              </div>
              
              <div className="email-subject">
                {email.subject || '(Không có tiêu đề)'}
              </div>
              
              <div className="email-preview">
                {stripHTML(email.body)}
              </div>
            </div>

            <div className="email-row-actions">
              <button
                className="action-btn"
                onClick={(e) => {
                  e.stopPropagation();
                  toggleRead(email.emailId, email.isRead);
                }}
                title={email.isRead ? "Đánh dấu chưa đọc" : "Đánh dấu đã đọc"}
              >
                <FiMail />
              </button>
              <button
                className="action-btn"
                onClick={(e) => {
                  e.stopPropagation();
                  handleForward(email.emailId);
                }}
                title="Chuyển tiếp"
              >
                <FiCornerUpRight />
              </button>
            </div>
          </div>
        ))}
      </div>

      <div className="pagination-modern">
        <div className="pagination-info">
          {page * size + 1}-{Math.min((page + 1) * size, pagination.totalElements || emails.length)} của {pagination.totalElements || emails.length}
        </div>
        <div className="pagination-controls">
          <button 
            className="pagination-btn" 
            disabled={page === 0} 
            onClick={() => setPage(p => p - 1)}
            title="Trang trước"
          >
            ◀
          </button>
          <button
            className="pagination-btn"
            disabled={page + 1 >= pagination.totalPages}
            onClick={() => setPage(p => p + 1)}
            title="Trang sau"
          >
            ▶
          </button>
        </div>
      </div>
    </div>
  );
};

export default EmailList;