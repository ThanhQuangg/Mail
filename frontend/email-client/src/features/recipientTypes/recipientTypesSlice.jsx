import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { createRecipientType, deleteRecipientType, getRecipientTypeById, getAllRecipientTypes } from '../../utils/API/recipientTypesApi';

// Tạo loại người nhận mới
export const createRecipientTypeAsync = createAsyncThunk('recipientTypes/create', async (recipientTypesDTO) => {
  const response = await createRecipientType(recipientTypesDTO);
  return response;
});

// Xóa loại người nhận
export const deleteRecipientTypeAsync = createAsyncThunk('recipientTypes/delete', async (id) => {
  await deleteRecipientType(id);
  return id;
});

// Lấy loại người nhận theo ID
export const fetchRecipientTypeById = createAsyncThunk('recipientTypes/fetchById', async (id) => {
  const response = await getRecipientTypeById(id);
  return response;
});

// Lấy tất cả loại người nhận (phân trang)
export const fetchAllRecipientTypes = createAsyncThunk('recipientTypes/fetchAll', async ({ page, size }) => {
  const response = await getAllRecipientTypes(page, size);
  return response;
});

const recipientTypesSlice = createSlice({
  name: 'recipientTypes',
  initialState: {
    recipientTypes: [],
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
      .addCase(createRecipientTypeAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(createRecipientTypeAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.recipientTypes.push(action.payload);
      })
      .addCase(createRecipientTypeAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(deleteRecipientTypeAsync.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(deleteRecipientTypeAsync.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.recipientTypes = state.recipientTypes.filter((type) => type.id !== action.payload);
      })
      .addCase(deleteRecipientTypeAsync.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchRecipientTypeById.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchRecipientTypeById.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.recipientTypes = [action.payload];
      })
      .addCase(fetchRecipientTypeById.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      })
      .addCase(fetchAllRecipientTypes.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(fetchAllRecipientTypes.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.recipientTypes = action.payload.content;
        state.pagination = {
          currentPage: action.payload.number,
          totalPages: action.payload.totalPages,
          totalItems: action.payload.totalElements,
        };
      })
      .addCase(fetchAllRecipientTypes.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      });
  },
});

export default recipientTypesSlice.reducer;