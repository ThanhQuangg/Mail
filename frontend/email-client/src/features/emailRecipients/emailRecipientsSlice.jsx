import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import {
  createEmailRecipient,
  deleteEmailRecipient,
  getEmailRecipientById,
  getEmailRecipientsByEmailId,
  getAllEmailRecipients,
} from '../../utils/API/emailRecipientsApi';

// Tạo người nhận mới
export const createEmailRecipientAsync = createAsyncThunk('emailRecipients/create', async (emailRecipientsDTO) => {
  const response = await createEmailRecipient(emailRecipientsDTO);
  return response;
});

// Xóa người nhận
export const deleteEmailRecipientAsync = createAsyncThunk('emailRecipients/delete', async (id) => {
  await deleteEmailRecipient(id);
  return id;
});

// Lấy người nhận theo ID
export const fetchEmailRecipientById = createAsyncThunk('emailRecipients/fetchById', async (id) => {
  const response = await getEmailRecipientById(id);
  return response;
});

// Lấy danh sách người nhận của email
export const fetchEmailRecipientsByEmailId = createAsyncThunk('emailRecipients/fetchByEmailId', async (emailId) => {
  const response = await getEmailRecipientsByEmailId(emailId);
  return response;
});

// Lấy tất cả người nhận (phân trang)
export const fetchAllEmailRecipients = createAsyncThunk('emailRecipients/fetchAll', async ({ page, size }) => {
  const response = await getAllEmailRecipients(page, size);
  return response;
});

const emailRecipientsSlice = createSlice({
  name: 'emailRecipients',
  initialState: {
    recipients: [],
    status: 'idle',
    error: null,
    pagination: {
      currentPage: 0,
      totalPages: 0,
      totalItems: 0,
    },
  },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(createEmailRecipientAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(createEmailRecipientAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.recipients.push(action.payload);
      })
      .addCase(createEmailRecipientAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(deleteEmailRecipientAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(deleteEmailRecipientAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.recipients = state.recipients.filter((recipient) => recipient.id !== action.payload);
      })
      .addCase(deleteEmailRecipientAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchEmailRecipientById.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchEmailRecipientById.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.recipients = [action.payload];
      })
      .addCase(fetchEmailRecipientById.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchEmailRecipientsByEmailId.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchEmailRecipientsByEmailId.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.recipients = action.payload;
      })
      .addCase(fetchEmailRecipientsByEmailId.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchAllEmailRecipients.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchAllEmailRecipients.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.recipients = action.payload.content;
        state.pagination = {
          currentPage: action.payload.number,
          totalPages: action.payload.totalPages,
          totalItems: action.payload.totalElements,
        };
      })
      .addCase(fetchAllEmailRecipients.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      });
  },
});

export default emailRecipientsSlice.reducer;