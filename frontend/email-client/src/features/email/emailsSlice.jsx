import { createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import apiClient from "../../utils/API/apiClient";
import {
  getMySignatures,
  getEmailCounts,
  getUnreadEmailCount,
  getUserGroups,
  scheduleEmail,
  sendEmailToGroup,
  getEmailTemplates,
  createEmailTemplate,
  getMyOfficeManager,
} from "../../utils/API/emailApi";

/* ===================== EMAIL LIST ===================== */

export const fetchEmailsByFolder = createAsyncThunk(
  "emails/fetchByFolder",
  async ({ folder, page, size }, { rejectWithValue }) => {
    try {
      const res = await apiClient.get("/emails", {
        params: { folder, page, size },
      });
      return res.data;
    } catch (e) {
      return rejectWithValue(e.response?.data?.message);
    }
  }
);

export const fetchEmailById = createAsyncThunk(
  "emails/fetchById",
  async (emailId, { rejectWithValue }) => {
    try {
      const res = await apiClient.get(`/emails/${emailId}`);
      return res.data;
    } catch (e) {
      return rejectWithValue(e.response?.data?.message);
    }
  }
);

export const createEmailThunk = createAsyncThunk(
  "emails/create",
  async (emailDTO, { rejectWithValue }) => {
    try {
      const res = await apiClient.post("/emails", emailDTO);
      return res.data;
    } catch (e) {
      return rejectWithValue(e.response?.data?.message);
    }
  }
);

export const sendEmailThunk = createAsyncThunk(
  "emails/send",
  async (emailId, { rejectWithValue }) => {
    try {
      const res = await apiClient.post(`/emails/${emailId}/send`);
      return { emailId, ...res.data };
    } catch (e) {
      return rejectWithValue(e.response?.data?.message);
    }
  }
);

export const deleteEmailThunk = createAsyncThunk(
  "emails/delete",
  async (emailId, { rejectWithValue }) => {
    try {
      await apiClient.delete(`/emails/${emailId}`);
      return emailId;
    } catch (e) {
      return rejectWithValue(e.response?.data?.message);
    }
  }
);

/* =====================================================
   CREATE + SEND WITH ATTACHMENTS (Compose.jsx)
===================================================== */

export const createAndSendEmailWithAttachments = createAsyncThunk(
  "emails/createAndSendWithAttachments",
  async ({ emailDTO, attachments }, { rejectWithValue }) => {
    try {
      const formData = new FormData();

      formData.append(
        "email",
        new Blob([JSON.stringify(emailDTO)], {
          type: "application/json",
        })
      );

      if (attachments?.length) {
        attachments.forEach((file) => {
          formData.append("attachments", file);
        });
      }

      const res = await apiClient.post("/emails", formData, {
        headers: { "Content-Type": "multipart/form-data" },
      });

      return res.data;
    } catch (e) {
      return rejectWithValue(e.response?.data?.message);
    }
  }
);

/* =====================================================
   SEND EMAIL VIA MIAB WITH ATTACHMENTS
===================================================== */

export const sendEmailViaMIABThunk = createAsyncThunk(
  "emails/sendViaMIAB",
  async ({ emailDTO, attachments }, { rejectWithValue }) => {
    try {
      const formData = new FormData();

      // Thêm email data dưới dạng JSON blob
      formData.append(
        "email",
        new Blob([JSON.stringify(emailDTO)], {
          type: "application/json",
        })
      );

      // Thêm attachments nếu có
      if (attachments && attachments.length > 0) {
        attachments.forEach((file) => {
          formData.append("attachments", file);
        });
      }

      const res = await apiClient.post("/emails/send/miab", formData, {
        headers: { "Content-Type": "multipart/form-data" },
      });

      return res.data;
    } catch (e) {
      return rejectWithValue(
        e.response?.data?.message || "Send email via MIAB failed"
      );
    }
  }
);

/* =====================================================
   SCHEDULE EMAIL (Compose + Group)
===================================================== */

export const scheduleEmailThunk = createAsyncThunk(
  "emails/schedule",
  async ({ emailDTO, attachments }, { rejectWithValue }) => {
    try {
      const formData = new FormData();

      formData.append(
        "email",
        new Blob([JSON.stringify(emailDTO)], {
          type: "application/json",
        })
      );

      if (attachments?.length) {
        attachments.forEach((file) => formData.append("attachments", file));
      }

      const res = await apiClient.post("/emails/schedule", formData, {
        headers: { "Content-Type": "multipart/form-data" },
      });

      return res.data;
    } catch (e) {
      return rejectWithValue(e.response?.data?.message);
    }
  }
);

/* ===================== COUNTS ===================== */

export const fetchEmailCountsThunk = createAsyncThunk(
  "emails/counts",
  async (_, { rejectWithValue }) => {
    try {
      return await getEmailCounts(); 
    } catch (e) {
      return rejectWithValue(e.response?.data?.message);
    }
  }
);

export const fetchUnreadCountThunk = createAsyncThunk(
  "emails/unreadCount",
  async (folder, { rejectWithValue }) => {
    try {
      return await getUnreadEmailCount(folder);
    } catch (e) {
      return rejectWithValue(e.response?.data?.message);
    }
  }
);

/* ===================== SIGNATURE ===================== */

export const getMySignaturesThunk = createAsyncThunk(
  "emails/getMySignatures",
  async (_, { rejectWithValue }) => {
    try {
      return await getMySignatures();
    } catch (e) {
      return rejectWithValue(e.response?.data?.message);
    }
  }
);

export const createSignatureWithImageThunk = createAsyncThunk(
  'emails/createSignatureWithImage',
  async ({ signatureData }, { rejectWithValue }) => {
    try {
      const formData = new FormData();
      
      // Append signature data as JSON string
      formData.append('signature', JSON.stringify({
        signatureName: signatureData.signatureName,
        signatureContent: signatureData.signatureContent,
      }));
      
      // Append image if exists
      if (signatureData.signatureImage) {
        formData.append('signatureImage', signatureData.signatureImage);
      }

      const response = await apiClient.post(
        '/signatures/create',
        formData,
        {
          headers: {
            'Content-Type': 'multipart/form-data', 
          }
        }
      );

      return response.data;
    } catch (error) {
      const errorMessage = error.response?.data || error.message || 'Unknown error';
      return rejectWithValue(errorMessage);
    }
  }
);

/* ===================== GROUP ===================== */
export const fetchUserGroupsThunk = createAsyncThunk(
  "emails/fetchUserGroups",
  async (_, { rejectWithValue }) => {
    try {
      return await getUserGroups();
    } catch (e) {
      return rejectWithValue(
        e.response?.data?.message || "Fetch user groups failed"
      );
    }
  }
);

export const sendEmailToGroupThunk = createAsyncThunk(
  "emails/sendToGroup",
  async ({ groupId, emailDTO, attachments = [] }, { rejectWithValue }) => {
    try {
      const formData = new FormData();

      formData.append(
        "email",
        new Blob([JSON.stringify(emailDTO)], { type: "application/json" })
      );

      if (attachments && attachments.length > 0) {
        attachments.forEach((file) => {
          formData.append("attachments", file);
        });
      }

      // ✅ Xóa Content-Type để browser tự set boundary đúng
      const response = await apiClient.post(
        `/emails/send-to-group?groupId=${groupId}`,
        formData,
        {
          headers: {
            "Content-Type": undefined, // ← quan trọng
          },
        }
      );

      return response.data;
    } catch (error) {
      return rejectWithValue(
        error.response?.data?.message || "Gửi email đến nhóm thất bại"
      );
    }
  }
);

/* ===================== TEMPLATE =================== */
export const fetchEmailTemplates = createAsyncThunk(
  "emails/fetchTemplates",
  async (_, { rejectWithValue }) => {
    try {
      return await getEmailTemplates();
    } catch (e) {
      return rejectWithValue(e.response?.data?.message);
    }
  }
);

export const createEmailTemplateThunk = createAsyncThunk(
  "emails/createEmailTemplate",
  async (templateData, { rejectWithValue }) => {
    try {
      return await createEmailTemplate(templateData);
    } catch (e) {
      return rejectWithValue(
        e.response?.data?.message || "Create template failed"
      );
    }
  }
);

/* ===================== OFFICE ==================== */

export const fetchMyOfficeManager = createAsyncThunk(
  "emails/fetchMyOfficeManager",
  async (_, { rejectWithValue }) => {
    try {
      return await getMyOfficeManager();
    } catch (e) {
      return rejectWithValue(
        e.response?.data?.message || "Fetch office manager failed"
      );
    }
  }
);

/* ===================== FORWARD EMAIL ===================== */

export const forwardEmailAsync = createAsyncThunk(
  "emails/forward",
  async ({ emailId, forwardData }, { rejectWithValue }) => {
    try {
      const res = await apiClient.post(
        `/emails/${emailId}/forward`,
        forwardData
      );
      return res.data;
    } catch (e) {
      return rejectWithValue(
        e.response?.data?.message || "Forward email failed"
      );
    }
  }
);

/* ===================== SLICE ===================== */

const emailsSlice = createSlice({
  name: "emails",
  initialState: {
    emails: [],
    currentEmail: null,
    signatures: [],
    emailCounts: {},
    unreadCount: 0,
    groups: [],
    groupStatus: "idle",
    groupError: null,
    scheduleStatus: "idle",
    scheduleError: null,
    forwardStatus: "idle",
    forwardError: null,
    status: "idle",
    officeManager: null,
    managerStatus: "idle",
    managerError: null,
    error: null,
    templates: [],
    pagination: {
      totalPages: 0,
      totalItems: 0,
    },
  },
  reducers: {
    clearCurrentEmail: (state) => {
      state.currentEmail = null;
    },
    clearScheduleStatus: (state) => {
      state.scheduleStatus = "idle";
      state.scheduleError = null;
    },
    clearManagerStatus: (state) => {
      state.managerStatus = "idle";
      state.managerError = null;
      state.officeManager = null;
    },
    clearForwardStatus: (state) => {
      state.forwardStatus = "idle";
      state.forwardError = null;
    },
    setSelectedTemplate: (state, action) => {
      state.selectedTemplate = action.payload;
    },
    clearSelectedTemplate: (state) => {
      state.selectedTemplate = '';
    },
  },
  extraReducers: (builder) => {
    builder
      // ===== FORWARD EMAIL =====
      .addCase(forwardEmailAsync.pending, (state) => {
        state.forwardStatus = "loading";
        state.forwardError = null;
      })
      .addCase(forwardEmailAsync.fulfilled, (state, action) => {
        state.forwardStatus = "succeeded";
      })
      .addCase(forwardEmailAsync.rejected, (state, action) => {
        state.forwardStatus = "failed";
        state.forwardError = action.payload;
      })
      // ===== SEND EMAIL VIA MIAB =====
      .addCase(sendEmailViaMIABThunk.pending, (state) => {
        state.status = "loading";
      })
      .addCase(sendEmailViaMIABThunk.fulfilled, (state, action) => {
        state.status = "succeeded";
        state.emails.unshift(action.payload);
      })
      .addCase(sendEmailViaMIABThunk.rejected, (state, action) => {
        state.status = "failed";
        state.error = action.payload;
      })
      .addCase(fetchMyOfficeManager.pending, (state) => {
        state.managerStatus = "loading";
      })
      .addCase(fetchMyOfficeManager.fulfilled, (state, action) => {
        state.managerStatus = "succeeded";
        state.officeManager = action.payload;
      })
      .addCase(fetchMyOfficeManager.rejected, (state, action) => {
        state.managerStatus = "failed";
        state.managerError = action.payload;
      })
      .addCase(fetchEmailTemplates.fulfilled, (state, action) => {
        state.templates = action.payload;
      })
      .addCase(createEmailTemplateThunk.fulfilled, (state, action) => {
        state.templates.unshift(action.payload);
      })
      .addCase(fetchEmailsByFolder.pending, (state) => {
        state.status = "loading";
        state.emails = [];   
      })
      .addCase(fetchEmailsByFolder.fulfilled, (state, action) => {
        state.status = "succeeded";
      
        state.emails = action.payload?.content ?? [];  
      
        state.pagination.totalPages =
          action.payload?.totalPages ?? 0;
      
        state.pagination.totalItems =
          action.payload?.totalElements ?? 0;
      })
      
      .addCase(fetchEmailById.fulfilled, (state, action) => {
        state.currentEmail = action.payload;
      })
      .addCase(createEmailThunk.fulfilled, (state, action) => {
        state.emails.unshift(action.payload);
      })
      .addCase(deleteEmailThunk.fulfilled, (state, action) => {
        state.emails = state.emails.filter((e) => e.emailId !== action.payload);
      })
      .addCase(sendEmailThunk.fulfilled, (state, action) => {
        const email = state.emails.find(
          (e) => e.emailId === action.payload.emailId
        );
        if (email) email.folder = "SENT";
      })
      .addCase(fetchEmailCountsThunk.pending, (state) => {
        state.status = "loading";
      })
      .addCase(fetchEmailCountsThunk.fulfilled, (state, action) => {
        state.status = "succeeded";
        state.emailCounts = action.payload; 
      })
      .addCase(fetchEmailCountsThunk.rejected, (state) => {
        state.status = "failed";
      })
      .addCase(fetchUnreadCountThunk.fulfilled, (state, action) => {
        state.unreadCount = action.payload;
      })
      .addCase(getMySignaturesThunk.fulfilled, (state, action) => {
        state.signatures = action.payload;
      })
      .addCase(createSignatureWithImageThunk.pending, (state) => {
        state.status = "loading";
      })
      .addCase(createSignatureWithImageThunk.fulfilled, (state, action) => {
        state.status = "succeeded";
        state.signatures.unshift(action.payload);
      })
      .addCase(createSignatureWithImageThunk.rejected, (state, action) => {
        state.status = "failed";
        state.error = action.payload;
      })
      .addCase(fetchUserGroupsThunk.pending, (state) => {
        state.groupStatus = "loading";
        state.groupError = null;
      })
      .addCase(fetchUserGroupsThunk.fulfilled, (state, action) => {
        state.groupStatus = "succeeded";
        state.groups = action.payload;
      })
      .addCase(fetchUserGroupsThunk.rejected, (state, action) => {
        state.groupStatus = "failed";
        state.groupError = action.payload;
      })
      .addCase(scheduleEmailThunk.pending, (state) => {
        state.scheduleStatus = "loading";
      })
      .addCase(scheduleEmailThunk.fulfilled, (state) => {
        state.scheduleStatus = "succeeded";
      })
      .addCase(scheduleEmailThunk.rejected, (state, action) => {
        state.scheduleStatus = "failed";
        state.scheduleError = action.payload;
      })
      // ===== SEND EMAIL TO GROUP =====
      .addCase(sendEmailToGroupThunk.pending, (state) => {
        state.sendGroupEmailStatus = "loading";
        state.sendGroupEmailError = null;
      })
      .addCase(sendEmailToGroupThunk.fulfilled, (state) => {
        state.sendGroupEmailStatus = "succeeded";
      })
      .addCase(sendEmailToGroupThunk.rejected, (state, action) => {
        state.sendGroupEmailStatus = "failed";
        state.sendGroupEmailError = action.payload;
      });
  },
});

export const {
  clearCurrentEmail,
  clearScheduleStatus,
  clearManagerStatus,
  clearForwardStatus,
  clearTemplateStatus,
  clearSignatureStatus,
  setSelectedTemplate,
  clearSelectedTemplate,
} = emailsSlice.actions;

// Export alias
export const fetchEmailCounts = fetchEmailCountsThunk;
export const fetchUnreadCount = fetchUnreadCountThunk;

export default emailsSlice.reducer;