import { useEffect, useState } from "react";
import { Outlet, useNavigate } from "react-router-dom";
import { ApiError } from "../api/apiClient";
import { setLoginRedirectPath } from "../page/Auth/hooks/useSocialLogin";
import { getMemberProfile } from "../page/MyPage/api/memberProfileApi";
import { useAuthStore } from "../store/authStore";
import { useLoginModalStore } from "../store/loginModalStore";
import { useSseStore } from "../store/sseStore";

export default function PrivateLayout() {
  const navigate = useNavigate();
  const memberId = useAuthStore((state) => state.memberId);
  const logout = useAuthStore((state) => state.logout);
  const openLoginModal = useLoginModalStore((state) => state.openLoginModal);
  const connect = useSseStore((state) => state.connect);
  const disconnect = useSseStore((state) => state.disconnect);
  const [isSessionChecked, setIsSessionChecked] = useState(false);

  useEffect(() => {
    let isActive = true;

    const redirectToLogin = () => {
      setLoginRedirectPath(
        `${window.location.pathname}${window.location.search}`,
      );
      logout();
      openLoginModal();
      navigate("/", { replace: true });
    };

    const validateSession = async () => {
      if (memberId === null) {
        redirectToLogin();
        return;
      }

      try {
        await getMemberProfile();

        if (isActive) {
          setIsSessionChecked(true);
        }
      } catch (caughtError) {
        if (!isActive) {
          return;
        }

        if (caughtError instanceof ApiError && caughtError.status === 401) {
          redirectToLogin();
          return;
        }

        setIsSessionChecked(true);
      }
    };

    void validateSession();

    return () => {
      isActive = false;
    };
  }, [logout, memberId, navigate, openLoginModal]);

  useEffect(() => {
    if (!isSessionChecked) {
      return;
    }

    connect();

    return () => disconnect();
  }, [connect, disconnect, isSessionChecked]);

  if (!isSessionChecked) {
    return null;
  }

  return <Outlet />;
}
