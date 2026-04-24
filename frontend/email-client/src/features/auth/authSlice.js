import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import { loginApi, registerApi } from "../../utils/API/authApi";

/**
 * LOGIN
 * BE sẽ set cookie access_token
 * FE chỉ cần biết login thành công hay không
 */
export const loginAsync = createAsyncThunk(
  "auth/login",
  async (loginData, { rejectWithValue }) => {
    try {
      await loginApi(loginData); // ⭐ không cần response token
      return true;
    } catch (error) {
      return rejectWithValue(
        error?.message || "Đăng nhập thất bại"
      );
    }
  }
);

/**
 * REGISTER
 */
export const registerAsync = createAsyncThunk(
  "auth/register",
  async (userData, { rejectWithValue }) => {
    try {
      await registerApi(userData);
      return true;
    } catch (error) {
      return rejectWithValue(
        error?.message || "Đăng ký thất bại"
      );
    }
  }
);

const authSlice = createSlice({
  name: "auth",
  initialState: {
    isAuthenticated: false,
    status: "idle",
    error: null,
    registerSuccess: false,
  },
  reducers: {
    logout: (state) => {
      state.isAuthenticated = false;
      state.error = null;
    },
    clearRegisterSuccess: (state) => {
      state.registerSuccess = false;
    },
  },
  extraReducers: (builder) => {
    builder
      // ===== LOGIN =====
      .addCase(loginAsync.pending, (state) => {
        state.status = "loading";
        state.error = null;
      })
      .addCase(loginAsync.fulfilled, (state) => {
        state.status = "succeeded";
        state.isAuthenticated = true;
      })
      .addCase(loginAsync.rejected, (state, action) => {
        state.status = "failed";
        state.error = action.payload;
        state.isAuthenticated = false;
      })

      // ===== REGISTER =====
      .addCase(registerAsync.pending, (state) => {
        state.status = "loading";
        state.error = null;
        state.registerSuccess = false;
      })
      .addCase(registerAsync.fulfilled, (state) => {
        state.status = "succeeded";
        state.registerSuccess = true;
      })
      .addCase(registerAsync.rejected, (state, action) => {
        state.status = "failed";
        state.error = action.payload;
        state.registerSuccess = false;
      });
  },
});

export const { logout, clearRegisterSuccess } = authSlice.actions;
export default authSlice.reducer;
