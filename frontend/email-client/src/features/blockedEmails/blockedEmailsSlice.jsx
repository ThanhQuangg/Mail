import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import {
  blockEmail,
  unblockEmail,
  getBlockedEmailsByUserId,
} from "../../utils/API/blockedEmailsApi";

/**
 * Chặn email
 */
export const blockEmailAsync = createAsyncThunk(
  "blockedEmails/block",
  async (blockedEmailsDTO, { rejectWithValue }) => {
    try {
      const response = await blockEmail(blockedEmailsDTO);
      return response;
    } catch (error) {
      return rejectWithValue(
        error?.response?.data?.message || "Chặn email thất bại"
      );
    }
  }
);

/**
 * Bỏ chặn email
 */
export const unblockEmailAsync = createAsyncThunk(
  "blockedEmails/unblock",
  async (blockedEmailId, { rejectWithValue }) => {
    try {
      await unblockEmail(blockedEmailId);
      return blockedEmailId;
    } catch (error) {
      return rejectWithValue(
        error?.response?.data?.message || "Bỏ chặn email thất bại"
      );
    }
  }
);

/**
 * Lấy danh sách email bị chặn
 * ❗ userId KHÔNG CẦN nữa – BE lấy từ cookie
 */
export const fetchBlockedEmails = createAsyncThunk(
  "blockedEmails/fetch",
  async (_, { rejectWithValue }) => {
    try {
      const response = await getBlockedEmailsByUserId();
      return response;
    } catch (error) {
      return rejectWithValue(
        error?.response?.data?.message || "Không lấy được danh sách email bị chặn"
      );
    }
  }
);

const blockedEmailsSlice = createSlice({
  name: "blockedEmails",
  initialState: {
    blockedEmails: [],
    status: "idle",
    error: null,
  },
  reducers: {
    clearBlockedEmails: (state) => {
      state.blockedEmails = [];
      state.status = "idle";
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      // ===== BLOCK =====
      .addCase(blockEmailAsync.pending, (state) => {
        state.status = "loading";
        state.error = null;
      })
      .addCase(blockEmailAsync.fulfilled, (state, action) => {
        state.status = "succeeded";
        state.blockedEmails.push(action.payload);
      })
      .addCase(blockEmailAsync.rejected, (state, action) => {
        state.status = "failed";
        state.error = action.payload;
      })

      // ===== UNBLOCK =====
      .addCase(unblockEmailAsync.pending, (state) => {
        state.status = "loading";
        state.error = null;
      })
      .addCase(unblockEmailAsync.fulfilled, (state, action) => {
        state.status = "succeeded";
        state.blockedEmails = state.blockedEmails.filter(
          (email) => email.id !== action.payload
        );
      })
      .addCase(unblockEmailAsync.rejected, (state, action) => {
        state.status = "failed";
        state.error = action.payload;
      })

      // ===== FETCH =====
      .addCase(fetchBlockedEmails.pending, (state) => {
        state.status = "loading";
        state.error = null;
      })
      .addCase(fetchBlockedEmails.fulfilled, (state, action) => {
        state.status = "succeeded";
        state.blockedEmails = action.payload;
      })
      .addCase(fetchBlockedEmails.rejected, (state, action) => {
        state.status = "failed";
        state.error = action.payload;
      });
  },
});

export const { clearBlockedEmails } = blockedEmailsSlice.actions;
export default blockedEmailsSlice.reducer;
