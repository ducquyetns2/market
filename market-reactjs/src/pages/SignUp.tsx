import { useLoginWithGoogleMutation } from "@/apis/authApi";
import { useLazyGetMeQuery } from "@/apis/userApi";
import Button from "@/components/common/Button";
import ErrorMessage from "@/components/common/ErrorMessage";
import Input from "@/components/common/Input";
import LinkButton from "@/components/common/LinkButton";
import OauthGoogle from "@/components/OauthGoogle";
import { isEntityError } from "@/helpers/RtkQueryHelper";
import { useAppDispatch } from "@/hooks/reduxHooks";
import { setToken, setUser } from "@/redux/authSlice";
import { GoogleErrorResponse, GoogleSuccessResponse } from "@/types/auth.type";
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";

function SignUp() {
  const dispatch = useAppDispatch();
  const navigation = useNavigate();
  const [getMe] = useLazyGetMeQuery();
  const [loginWithGoogle] = useLoginWithGoogleMutation();
  const [errorMessage, setErrorMessage] = useState<string | undefined>("");
  async function onSuccess(successResponse: GoogleSuccessResponse) {
    try {
      const response = await loginWithGoogle({
        token: successResponse.code,
      }).unwrap();
      console.log(response);
      dispatch(setToken(response.jwt));
      // refetch user info
      const user = await getMe().unwrap();
      console.log(user);
      dispatch(setUser(user));
      navigation("/");
    } catch (error) {
      if (isEntityError(error)) {
        setErrorMessage(error.data.message);
      }
    }
  }
  async function onError(errorResponse: GoogleErrorResponse) {
    setErrorMessage(errorResponse.error_description);
  }
  return (
    <div className="mx-auto mt-7 w-2/3 max-w-screen-sm">
      <div className="flex flex-col gap-4">
        <h3 className="text-center text-2xl font-bold">Sign Up</h3>
        <Input type="text" placeholder="Username" className="border" />
        <Input type="text" placeholder="Email" className="border" />
        <Input type="text" placeholder="Password" className="border" />
        <Button className="bg-blue-700 text-white">SIGN UP</Button>
        <OauthGoogle onSuccess={onSuccess} onError={onError} />
        {errorMessage && <ErrorMessage>{errorMessage}</ErrorMessage>}
        <div className="flex gap-2">
          <span>Have an account ?</span>
          <Link to="/sign-in">
            <LinkButton className="text-green-900">Sign in</LinkButton>
          </Link>
        </div>
      </div>
    </div>
  );
}

export default SignUp;
