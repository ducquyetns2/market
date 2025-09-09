import userApi from "@/apis/userApi";
import { configureStore } from "@reduxjs/toolkit";
import authReducder from "@/redux/authSlice";
import authApi from "@/apis/authApi";

const store = configureStore({
  reducer: {
    auth: authReducder,
    [authApi.reducerPath]: authApi.reducer,
    [userApi.reducerPath]: userApi.reducer,
  },
  // add middleware
  middleware: (getDefaultMiddleware) => {
    return getDefaultMiddleware()
      .concat(userApi.middleware)
      .concat(authApi.middleware);
  },
});
export type RootState = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;
export default store;
