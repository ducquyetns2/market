import { useGoogleLogin } from "@react-oauth/google";
import Button from "./common/Button";
import { GoogleErrorResponse, GoogleSuccessResponse } from "@/types/auth.type";

type Props = {
  onSuccess: (successResponse: GoogleSuccessResponse) => void;
  onError: (errorResponse: GoogleErrorResponse) => void;
};

function OauthGoogle({ onSuccess, onError }: Props) {
  const login = useGoogleLogin({
    flow: "auth-code",
    onSuccess: onSuccess,
    onError: onError,
  });
  return (
    <Button
      className="bg-red-500 text-white"
      onClick={() => {
        login();
      }}
    >
      CONTINUE WITH GOOGLE
    </Button>
  );
}

export default OauthGoogle;
