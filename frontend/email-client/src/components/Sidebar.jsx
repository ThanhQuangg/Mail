import React, { useState, useEffect } from "react";
import { useDispatch, useSelector } from "react-redux";
import {
  Drawer,
  List,
  ListItem,
  ListItemText,
  Collapse,
  ListItemIcon,
  IconButton,
  TextField,
  Button,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
} from "@mui/material";
import { Menu, MenuOpen } from "@mui/icons-material";
import { NavLink, useLocation } from "react-router-dom";
import {
  Inbox as InboxIcon,
  Send as SendIcon,
  Drafts as DraftsIcon,
  Star as StarIcon,
  Report as ReportIcon,
  Delete as DeleteIcon,
  Label as LabelIcon,
  Add as AddIcon,
  ExpandLess,
  ExpandMore,
  ChevronLeft,
  ChevronRight,
  DeleteOutline,
  Description,
} from "@mui/icons-material";
import slugify from "slugify";
import {
  fetchEmailCountsThunk,      // ← Đổi tên
  fetchEmailTemplates,
  setSelectedTemplate,
} from "../features/email/emailsSlice";
import {
  fetchTags,
  createTag,
  deleteTag,
} from "../features/email/tagsSlice";

import { toast } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";

import "./Sidebar.css";

const Sidebar = ({ isCollapsed, setIsCollapsed }) => {
  const [mailOpen, setMailOpen] = useState(true);
  const [tagsOpen, setTagsOpen] = useState(true);
  const [templatesOpen, setTemplatesOpen] = useState(true);
  const [openDialog, setOpenDialog] = useState(false);
  const [newTagName, setNewTagName] = useState("");
  const [newTagKeyword, setNewTagKeyword] = useState("");
  const dispatch = useDispatch();
  const location = useLocation();
  const {
    emailCounts,
    status: emailStatus,
    templates,
    selectedTemplate,
  } = useSelector((state) => state.emails);
  const { tags, status: tagsStatus } = useSelector((state) => state.tags);

  const drawerWidth = isCollapsed ? 70 : 250;

  useEffect(() => {
    // Không cần userId nữa - BE tự lấy từ cookie
    dispatch(fetchEmailCountsThunk());      // ← Bỏ userId
    dispatch(fetchEmailTemplates());
    dispatch(fetchTags()); 
    // Tags vẫn cần userId nếu chưa sửa
    // TODO: Sửa fetchTagsByUserId thành fetchTags (không cần userId)
    // const userId = localStorage.getItem("userId");
    // if (userId) {
    //   dispatch(fetchTagsByUserId(userId));
    // }
  }, [dispatch]);

  const handleCreateTag = () => {
    if (newTagName && newTagKeyword) {
      dispatch(
        createTag({
          tagName: newTagName,
          keyword: newTagKeyword,
        })
      )
        .unwrap()
        .then(() => {
          toast.success("Tag đã được tạo thành công!");
          setOpenDialog(false);
          setNewTagName("");
          setNewTagKeyword("");
        })
        .catch((error) => {
          toast.error(`Không thể tạo tag: ${error}`);
        });
    }
  };

  const handleDeleteTag = (tagId) => {
    if (window.confirm("Bạn có chắc chắn muốn xóa tag này?")) {
      dispatch(deleteTag(tagId))
        .unwrap()
        .then(() => {
          toast.success("Tag đã được xóa thành công!");
        })
        .catch((error) => {
          toast.error(`Không thể xóa tag: ${error}`);
        });
    }
  };

  const getTagSlug = (tagName) =>
    slugify(tagName, {
      lower: true,
      strict: true,
      locale: "vi",
      remove: /[*+~.()'"!:@]/g,
    });

  return (
    <Drawer
      variant="permanent"
      anchor="left"
      className={`sidebar ${!isCollapsed ? "expanded" : ""}`}
      sx={{
        width: drawerWidth,
        flexShrink: 0,
        "& .MuiDrawer-paper": {
          marginTop: "64px",
          height: "calc(100% - 64px)",
          width: drawerWidth,
          boxSizing: "border-box",
          borderRight: "1px solid #ddd",
          backgroundColor: "white",
          overflowY: "auto",
        },
      }}
    >
      <List className="sidebar-list">
        <ListItem>
          <IconButton
            onClick={() => setIsCollapsed(!isCollapsed)}
            className="toggle-btn"
          >
            {isCollapsed ? <Menu /> : <MenuOpen />}
          </IconButton>
        </ListItem>

        {/* Mail Section */}
        <ListItem
          button
          onClick={() => setMailOpen(!mailOpen)}
          className="section-header"
        >
          {isCollapsed ? (
            <InboxIcon />
          ) : (
            <ListItemText primary="THƯ MỤC" className="section-title" />
          )}
          {!isCollapsed && (mailOpen ? <ExpandLess /> : <ExpandMore />)}
        </ListItem>
        <Collapse in={mailOpen && !isCollapsed} timeout="auto" unmountOnExit>
          <List component="div" disablePadding>
            {[
              {
                path: "/inbox",
                icon: (
                  <img
                    src="https://drive.google.com/thumbnail?id=1LaWSW42jyI3Q7vOSxCWkeXbjRji9MS_q"
                    alt="Inbox"
                    width="24"
                    height="24"
                  />
                ),
                text: `Hộp thư đến (${emailCounts?.inbox || 0})`,
              },
              {
                path: "/sent",
                icon: (
                  <img
                    src="https://drive.google.com/thumbnail?id=1T5Cnzwexz0Vu0TGRlqJb6L0bemlkMEKO"
                    alt="SENT"
                    width="24"
                    height="24"
                  />
                ),
                text: `Đã gửi (${emailCounts?.sent || 0})`,
              },
              {
                path: "/drafts",
                icon: (
                  <img
                    src="https://drive.google.com/thumbnail?id=1T5Cnzwexz0Vu0TGRlqJb6L0bemlkMEKO"
                    alt="Draft"
                    width="24"
                    height="24"
                  />
                ),
                text: `Thư nháp (${emailCounts?.drafts || 0})`,
              },
              {
                path: "/important",
                icon: (
                  <img
                    src="https://drive.google.com/thumbnail?id=1439-yGBwOTi55b7uWP8vtF92_5V73bV_"
                    alt="Important"
                    width="24"
                    height="24"
                  />
                ),
                text: `Quan trọng (${emailCounts?.important || 0})`,
              },
              {
                path: "/spam",
                icon: (
                  <img
                    src="https://drive.google.com/thumbnail?id=1d85Fgi123gRXRaRPjbYJJiabUQrf972Z"
                    alt="Spam"
                    width="24"
                    height="24"
                  />
                ),
                text: `Spam (${emailCounts?.spam || 0})`,
              },
              {
                path: "/trash",
                icon: (
                  <img
                    src="https://drive.google.com/thumbnail?id=1ykc3aIw8FMaPX5vI5x4XHJhU64g-ol8Z"
                    alt="Trash"
                    width="24"
                    height="24"
                  />
                ),
                text: `Thùng rác (${emailCounts?.trash || 0})`,
              },
            ].map((item) => (
              <NavLink
                key={item.path}
                to={item.path}
                className={({ isActive }) =>
                  `nav-item ${isActive ? "active" : ""}`
                }
              >
                <ListItem button>
                  <ListItemIcon>{item.icon}</ListItemIcon>
                  {!isCollapsed && <ListItemText primary={item.text} />}
                </ListItem>
              </NavLink>
            ))}
          </List>
        </Collapse>

        {/* Tags Section */}
        <ListItem
          button
          onClick={() => setTagsOpen(!tagsOpen)}
          className="section-header"
        >
          {isCollapsed ? (
            <LabelIcon />
          ) : (
            <>
              <ListItemText primary="TAG" className="section-title" />
              <IconButton
                onClick={(e) => {
                  e.stopPropagation();
                  setOpenDialog(true);
                }}
                className="add-btn"
              >
                <AddIcon />
              </IconButton>
            </>
          )}
          {!isCollapsed && (tagsOpen ? <ExpandLess /> : <ExpandMore />)}
        </ListItem>
        <Collapse in={tagsOpen && !isCollapsed} timeout="auto" unmountOnExit>
          <List component="div" disablePadding>
            {tags.map((tag) => (
              <div key={tag.tagId} className="tag-item">
                <NavLink
                  to={`/tags/${getTagSlug(tag.tagName)}`}
                  className={({ isActive }) =>
                    `nav-item ${isActive ? "active" : ""}`
                  }
                >
                  <ListItem button>
                    <ListItemIcon>
                      <LabelIcon />
                    </ListItemIcon>
                    {!isCollapsed && <ListItemText primary={tag.tagName} />}
                  </ListItem>
                </NavLink>
                {!isCollapsed && (
                  <IconButton
                    onClick={() => handleDeleteTag(tag.tagId)}
                    className="delete-btn"
                  >
                    <DeleteOutline fontSize="small" />
                  </IconButton>
                )}
              </div>
            ))}
          </List>
        </Collapse>

        {/* Templates Section */}
        <ListItem
          button
          onClick={() => setTemplatesOpen(!templatesOpen)}
          className="section-header"
        >
          {isCollapsed ? (
            <Description />
          ) : (
            <ListItemText primary="MẪU EMAIL" className="section-title" />
          )}
          {!isCollapsed && (templatesOpen ? <ExpandLess /> : <ExpandMore />)}
        </ListItem>
        <Collapse
          in={templatesOpen && !isCollapsed}
          timeout="auto"
          unmountOnExit
        >
          <List component="div" disablePadding>
            {templates.map((template) => (
              <ListItem
                key={template.templateId}
                button
                className={`nav-item ${
                  selectedTemplate === template.templateId ? "active" : ""
                }`}
              >
                <ListItemIcon>
                  <Description />
                </ListItemIcon>
                {!isCollapsed && (
                  <ListItemText primary={template.templateName} />
                )}
              </ListItem>
            ))}
          </List>
        </Collapse>
      </List>

      {/* Dialog Tạo Tag */}
      <Dialog open={openDialog} onClose={() => setOpenDialog(false)}>
        <DialogTitle>Tạo Tag Mới</DialogTitle>
        <DialogContent>
          <TextField
            autoFocus
            margin="dense"
            label="Tên Tag"
            fullWidth
            value={newTagName}
            onChange={(e) => setNewTagName(e.target.value)}
          />
          <TextField
            margin="dense"
            label="Từ khóa"
            fullWidth
            value={newTagKeyword}
            onChange={(e) => setNewTagKeyword(e.target.value)}
            helperText="Email chứa từ khóa này sẽ được gom vào tag"
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenDialog(false)}>Hủy</Button>
          <Button
            onClick={handleCreateTag}
            disabled={!newTagName || !newTagKeyword}
          >
            Tạo
          </Button>
        </DialogActions>
      </Dialog>
    </Drawer>
  );
};

export default Sidebar;