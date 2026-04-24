import apiClient from "./apiClient";

// ================= EMAIL TEMPLATE =================
export const getEmailTemplates = async () => {
  const res = await apiClient.get("/email-templates");
  return res.data;
};

export const createEmailTemplate = async (templateData) => {
  const res = await apiClient.post("/email-templates", templateData);
  return res.data;
};

// ================= SCHEDULE EMAIL =================
export const scheduleEmail = async (emailDTO, attachments = []) => {
  const formData = new FormData();

  // emailDTO phải gửi dạng JSON string
  formData.append(
    "email",
    new Blob([JSON.stringify(emailDTO)], {
      type: "application/json",
    })
  );

  // attachments (nếu có)
  if (attachments && attachments.length > 0) {
    attachments.forEach((file) => {
      formData.append("attachments", file);
    });
  }

  const res = await apiClient.post("/emails/schedule", formData, {
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });

  return res.data;
};

// ================= GROUP =================
export const getUserGroups = async () => {
  const res = await apiClient.get("/user-groups/me");
  return res.data;
};

// ================= EMAIL CRUD =================
export const createEmail = async (emailDTO) => {
  const res = await apiClient.post("/emails", emailDTO);
  return res.data;
};

export const sendEmailToGroup = async (groupId, emailDTO) => {
  const res = await apiClient.post("/emails/send-to-group", emailDTO, {
    params: { groupId },
  });
  return res.data;
};

export const updateEmail = async (emailId, emailDTO) => {
  const res = await apiClient.put(`/emails/${emailId}`, emailDTO);
  return res.data;
};

export const patchEmail = async (emailId, data) => {
  const res = await apiClient.patch(`/emails/${emailId}`, data);
  return res.data;
};

export const markEmailAsRead = async (emailId, isRead) => {
  const res = await apiClient.patch(`/emails/${emailId}/read`, null, {
    params: { isRead },
  });
  return res.data;
};

export const deleteEmail = async (emailId) => {
  await apiClient.delete(`/emails/${emailId}`);
};

export const sendEmail = async (emailId) => {
  const res = await apiClient.post(`/emails/${emailId}/send`);
  return res.data;
};

export const forwardEmail = async (emailId, forwardData) => {
  const res = await apiClient.post(`/emails/${emailId}/forward`, forwardData);
  return res.data;
};

// ================= EMAIL COUNT =================
export const getEmailCounts = async () => {
  const res = await apiClient.get("/emails/counts");
  return res.data;
};

export const getUnreadEmailCount = async (folder) => {
  const res = await apiClient.get("/emails/unread-count", {
    params: { folder },
  });
  return res.data;
};

// ================= TAG =================
export const getTagsByUserId = async () => {
  const res = await apiClient.get("/tags/me");
  return res.data;
};

export const createTag = async (tagData) => {
  const res = await apiClient.post("/tags", tagData);
  return res.data;
};

export const updateTag = async (tagId, tagData) => {
  const res = await apiClient.put(`/tags/${tagId}`, tagData);
  return res.data;
};

export const deleteTag = async (tagId) => {
  await apiClient.delete(`/tags/${tagId}`);
};

export const getEmailIdsByTag = async (tagId, page, size) => {
  const res = await apiClient.get(`/tags/${tagId}/emails`, {
    params: { page, size },
  });
  return res.data;
};

// ================= SIGNATURE =================
export const getMySignatures = async () => {
  const res = await apiClient.get("/signatures");
  return res.data;
};

export const createSignature = async (signatureData) => {
  const res = await apiClient.post("/signatures", signatureData);
  return res.data;
};

export const deleteSignature = async (signatureId) => {
  await apiClient.delete(`/signatures/${signatureId}`);
};

// ================= EMAIL LIST =================
export const getEmailsByFolder = async (folder, page, size) => {
  const res = await apiClient.get("/emails", {
    params: { folder, page, size },
  });
  return res.data;
};

export const getEmailById = async (emailId) => {
  const res = await apiClient.get(`/emails/${emailId}`);
  return res.data;
};

// ================= SYNC =================
export const syncEmailsManually = async () => {
  const res = await apiClient.post("/emails/sync1");
  return res.data;
};

// ================= OFFICE MANAGER =================
export const getMyOfficeManager = async () => {
  const res = await apiClient.get("/office-manager/me");
  return res.data;
};