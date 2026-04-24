import apiClient from "./apiClient";

// base path của API
const BASE_URL = "/email-aliases";

// Tạo bí danh email mới
export const createEmailAlias = async (emailAliasesDTO) => {
  const response = await apiClient.post(BASE_URL, emailAliasesDTO);
  return response.data;
};

// Thêm bí danh vào danh bạ
export const addToContacts = async (emailAliasesDTO) => {
  const response = await apiClient.post(
    `${BASE_URL}/add-to-contacts`,
    emailAliasesDTO
  );
  return response.data;
};

// Thêm bí danh vào danh sách người gửi
export const addToSenders = async (emailAliasesDTO) => {
  const response = await apiClient.post(
    `${BASE_URL}/add-to-senders`,
    emailAliasesDTO
  );
  return response.data;
};

// Xóa bí danh email
export const deleteEmailAlias = async (aliasId) => {
  await apiClient.delete(`${BASE_URL}/${aliasId}`);
};

// Lấy danh sách bí danh của người dùng
export const getEmailAliasesByUserId = async (userId, page, size) => {
  const response = await apiClient.get(`${BASE_URL}/user/${userId}`, {
    params: { page, size },
  });
  return response.data;
};

// Lấy tất cả bí danh email (admin)
export const getAllEmailAliases = async (page, size) => {
  const response = await apiClient.get(BASE_URL, {
    params: { page, size },
  });
  return response.data;
};

// Gửi email thử nghiệm từ bí danh
export const sendTestEmail = async (aliasEmail, toEmail, subject, body) => {
  const response = await apiClient.post(`${BASE_URL}/send-test`, null, {
    params: { aliasEmail, toEmail, subject, body },
  });
  return response.data;
};

// Kiểm tra trạng thái xác minh của bí danh
export const checkSenderVerification = async (aliasEmail) => {
  const response = await apiClient.get(
    `${BASE_URL}/sender-verification/${aliasEmail}`
  );
  return response.data;
};
