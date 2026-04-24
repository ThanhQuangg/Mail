import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { createEmailLabel, deleteEmailLabel, getEmailLabelById, getAllEmailLabels } from '../../utils/API/emailLabelsApi';

// Tạo nhãn mới
export const createEmailLabelAsync = createAsyncThunk('emailLabels/create', async (emailLabelsDTO) => {
  const response = await createEmailLabel(emailLabelsDTO);
  return response;
});

// Xóa nhãn
export const deleteEmailLabelAsync = createAsyncThunk('emailLabels/delete', async (labelId) => {
  await deleteEmailLabel(labelId);
  return labelId;
});

// Lấy nhãn theo ID
export const fetchEmailLabelById = createAsyncThunk('emailLabels/fetchById', async (labelId) => {
  const response = await getEmailLabelById(labelId);
  return response;
});

// Lấy tất cả nhãn (phân trang)
export const fetchAllEmailLabels = createAsyncThunk('emailLabels/fetchAll', async ({ page, size }) => {
  const response = await getAllEmailLabels(page, size);
  return response;
});

const emailLabelsSlice = createSlice({
  name: 'emailLabels',
  initialState: {
    labels: [],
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
      .addCase(createEmailLabelAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(createEmailLabelAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.labels.push(action.payload);
      })
      .addCase(createEmailLabelAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(deleteEmailLabelAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(deleteEmailLabelAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.labels = state.labels.filter((label) => label.labelId !== action.payload);
      })
      .addCase(deleteEmailLabelAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchEmailLabelById.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchEmailLabelById.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.labels = [action.payload];
      })
      .addCase(fetchEmailLabelById.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchAllEmailLabels.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchAllEmailLabels.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.labels = action.payload.content;
        state.pagination = {
          currentPage: action.payload.number,
          totalPages: action.payload.totalPages,
          totalItems: action.payload.totalElements,
        };
      })
      .addCase(fetchAllEmailLabels.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      });
  },
});

export default emailLabelsSlice.reducer;