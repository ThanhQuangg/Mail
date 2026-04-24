import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import {
  createEmailAlias,
  addToContacts,
  addToSenders,
  deleteEmailAlias,
  getEmailAliasesByUserId,
  getAllEmailAliases,
  sendTestEmail,
  checkSenderVerification,
} from '../../utils/API/emailAliasesApi';

// Tạo bí danh email mới
export const createEmailAliasAsync = createAsyncThunk('emailAliases/create', async (emailAliasesDTO) => {
  const response = await createEmailAlias(emailAliasesDTO);
  return response;
});

// Thêm bí danh vào danh bạ
export const addToContactsAsync = createAsyncThunk('emailAliases/addToContacts', async (emailAliasesDTO) => {
  const response = await addToContacts(emailAliasesDTO);
  return response;
});

// Thêm bí danh vào danh sách người gửi
export const addToSendersAsync = createAsyncThunk('emailAliases/addToSenders', async (emailAliasesDTO) => {
  const response = await addToSenders(emailAliasesDTO);
  return response;
});

// Xóa bí danh email
export const deleteEmailAliasAsync = createAsyncThunk('emailAliases/delete', async (aliasId) => {
  await deleteEmailAlias(aliasId);
  return aliasId;
});

// Lấy danh sách bí danh của người dùng
export const fetchEmailAliasesByUserId = createAsyncThunk('emailAliases/fetchByUserId', async ({ userId, page, size }) => {
  const response = await getEmailAliasesByUserId(userId, page, size);
  return response;
});

// Lấy tất cả bí danh email (admin)
export const fetchAllEmailAliases = createAsyncThunk('emailAliases/fetchAll', async ({ page, size }) => {
  const response = await getAllEmailAliases(page, size);
  return response;
});

// Gửi email thử nghiệm từ bí danh
export const sendTestEmailAsync = createAsyncThunk('emailAliases/sendTest', async ({ aliasEmail, toEmail, subject, body }) => {
  const response = await sendTestEmail(aliasEmail, toEmail, subject, body);
  return response;
});

// Kiểm tra trạng thái xác minh của bí danh
export const checkSenderVerificationAsync = createAsyncThunk('emailAliases/checkSenderVerification', async (aliasEmail) => {
  const response = await checkSenderVerification(aliasEmail);
  return response;
});

const emailAliasesSlice = createSlice({
  name: 'emailAliases',
  initialState: {
    emailAliases: [],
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
      .addCase(createEmailAliasAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(createEmailAliasAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.emailAliases.push(action.payload);
      })
      .addCase(createEmailAliasAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(addToContactsAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(addToContactsAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.emailAliases.push(action.payload);
      })
      .addCase(addToContactsAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(addToSendersAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(addToSendersAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.emailAliases.push(action.payload);
      })
      .addCase(addToSendersAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(deleteEmailAliasAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(deleteEmailAliasAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.emailAliases = state.emailAliases.filter((alias) => alias.id !== action.payload);
      })
      .addCase(deleteEmailAliasAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchEmailAliasesByUserId.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchEmailAliasesByUserId.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.emailAliases = action.payload.content;
        state.pagination = {
          currentPage: action.payload.number,
          totalPages: action.payload.totalPages,
          totalItems: action.payload.totalElements,
        };
      })
      .addCase(fetchEmailAliasesByUserId.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchAllEmailAliases.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchAllEmailAliases.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.emailAliases = action.payload.content;
        state.pagination = {
          currentPage: action.payload.number,
          totalPages: action.payload.totalPages,
          totalItems: action.payload.totalElements,
        };
      })
      .addCase(fetchAllEmailAliases.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(sendTestEmailAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(sendTestEmailAsync.fulfilled, (state) => {
        state.status = 'succeeded';
      })
      .addCase(sendTestEmailAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(checkSenderVerificationAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(checkSenderVerificationAsync.fulfilled, (state) => {
        state.status = 'succeeded';
      })
      .addCase(checkSenderVerificationAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      });
  },
});

export default emailAliasesSlice.reducer;