import apiClient from "./apiClient";

const BASE_URL = "/email-recipients";

// Tạo người nhận mới
export const createEmailRecipient = async (recipientDTO) => {
  console.log(
    "Creating email recipient with payload:",
    JSON.stringify(recipientDTO)
  );

  try {
    const response = await apiClient.post(BASE_URL, recipientDTO);
    console.log("Recipient created:", response.data);
    return response.data;
  } catch (error) {
    console.error("Error creating recipient:", {
      message: error.message,
      status: error.response?.status,
      data: error.response?.data,
    });
    throw error.response?.data?.message || error.message;
  }
};

// Xóa người nhận
export const deleteEmailRecipient = async (id) => {
  await apiClient.delete(`${BASE_URL}/${id}`);
};

// Lấy người nhận theo ID
export const getEmailRecipientById = async (id) => {
  const response = await apiClient.get(`${BASE_URL}/${id}`);
  return response.data;
};

// Lấy danh sách người nhận của email
export const getEmailRecipientsByEmailId = async (emailId) => {
  const response = await apiClient.get(`${BASE_URL}/email/${emailId}`);
  return response.data;
};

// Lấy tất cả người nhận (phân trang)
export const getAllEmailRecipients = async (page, size) => {
  const response = await apiClient.get(BASE_URL, {
    params: { page, size },
  });
  return response.data;
};
