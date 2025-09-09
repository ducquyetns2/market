import { createSlice, PayloadAction } from "@reduxjs/toolkit";
import { User } from "@/types/user.type";

type AuthState = {
  user: User | null;
  token: string | null;
};

const initialState: AuthState = {
  user: null,
  token: localStorage.getItem("token"),
};

const authSlice = createSlice({
  name: "auth",
  initialState: initialState,
  reducers: {
    setToken(state, action: PayloadAction<string>) {
      state.token = action.payload;
      console.log("actupn", action);
      localStorage.setItem("token", action.payload);
    },
    setUser(state, action: PayloadAction<User>) {
      state.user = action.payload;
      console.log("User", JSON.stringify(state.user));
    },
  },
});
export const { setToken, setUser } = authSlice.actions;
export default authSlice.reducer;
